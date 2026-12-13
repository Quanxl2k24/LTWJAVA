package org.example.feature.appointment;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.common.api.PageResponse;
import org.example.common.exception.AppException;
import org.example.common.exception.ErrorCode;
import org.example.common.security.RoleConstant;
import org.example.common.security.UserPrincipal;
import org.example.feature.appointment.dto.AppointmentResponse;
import org.example.feature.appointment.dto.CreateAppointmentRequest;
import org.example.feature.appointment.dto.UpdateAppointmentStatusRequest;
import org.example.feature.appointment.model.Appointment;
import org.example.feature.appointment.model.AppointmentLog;
import org.example.feature.appointment.repository.AppointmentLogRepository;
import org.example.feature.appointment.repository.AppointmentRepository;
import org.example.feature.auth.model.User;
import org.example.feature.auth.repository.UserRepository;
import org.example.feature.doctorschedule.model.DoctorSchedule;
import org.example.feature.doctorschedule.repository.DoctorScheduleRepository;
import org.example.feature.medicalservice.model.MedicalService;
import org.example.feature.medicalservice.repository.MedicalServiceRepository;
import org.example.feature.patientProfiles.model.PatientProfile;
import org.example.feature.patientProfiles.repository.PatientProfileRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final AppointmentLogRepository appointmentLogRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final DoctorScheduleRepository doctorScheduleRepository;
    private final MedicalServiceRepository medicalServiceRepository;
    private final UserRepository userRepository;

    @Transactional
    public AppointmentResponse create(CreateAppointmentRequest request, UserPrincipal currentUser) {
        PatientProfile patientProfile = patientProfileRepository.findById(request.getPatientProfileId())
                .orElseThrow(() -> new AppException(ErrorCode.PATIENT_PROFILE_NOT_FOUND));

        if (RoleConstant.PATIENT.equalsIgnoreCase(currentUser.getRole())) {
            if (patientProfile.getUser() == null || !patientProfile.getUser().getId().equals(currentUser.getId())) {
                throw new AppException(ErrorCode.FORBIDDEN, "Bạn chỉ được đặt lịch cho hồ sơ bệnh nhân của chính mình");
            }
        }

        // Khóa bi quan ca trực để chống race condition khi 2 người đặt cùng lúc
        DoctorSchedule schedule = doctorScheduleRepository.findByIdForUpdate(request.getScheduleId())
                .orElseThrow(() -> new AppException(ErrorCode.SCHEDULE_NOT_FOUND));

        if (!"available".equalsIgnoreCase(schedule.getStatus())) {
            throw new AppException(ErrorCode.SCHEDULE_NOT_AVAILABLE);
        }

        long currentBooked = appointmentRepository.countActiveByScheduleId(schedule.getId());
        int maxPatients = schedule.getMaxPatients() != null ? schedule.getMaxPatients() : 1;
        if (currentBooked >= maxPatients) {
            throw new AppException(ErrorCode.SCHEDULE_FULL);
        }

        MedicalService service = null;
        if (request.getServiceId() != null) {
            service = medicalServiceRepository.findById(request.getServiceId())
                    .orElseThrow(() -> new AppException(ErrorCode.MEDICAL_SERVICE_NOT_FOUND));
        }

        Integer maxQueue = appointmentRepository.findMaxQueueNumberByDoctorAndDate(
                schedule.getDoctor().getId(), schedule.getWorkDate());
        int nextQueue = (maxQueue != null ? maxQueue : 0) + 1;

        String code = "APT-" + schedule.getWorkDate().format(DateTimeFormatter.BASIC_ISO_DATE)
                + "-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();

        Appointment appointment = Appointment.builder()
                .appointmentCode(code)
                .patientProfile(patientProfile)
                .doctor(schedule.getDoctor())
                .schedule(schedule)
                .service(service)
                .appointmentDate(schedule.getWorkDate())
                .queueNumber(nextQueue)
                .symptoms(request.getSymptoms())
                .status("pending")
                .build();

        Appointment saved = appointmentRepository.save(appointment);

        if (currentBooked + 1 >= maxPatients) {
            schedule.setStatus("booked");
            doctorScheduleRepository.save(schedule);
        }

        User actor = userRepository.findById(currentUser.getId()).orElse(null);
        appointmentLogRepository.save(AppointmentLog.builder()
                .appointment(saved)
                .oldStatus(null)
                .newStatus("pending")
                .changedBy(actor)
                .note("Đặt lịch hẹn mới")
                .build());

        log.info("Đã tạo lịch hẹn mới: code={}, scheduleId={}, queue={}", code, schedule.getId(), nextQueue);
        return getById(saved.getId(), currentUser);
    }

    public PageResponse<AppointmentResponse> getMyAppointments(Long userId, Pageable pageable) {
        return toPageResponse(appointmentRepository.findByPatientUserId(userId, pageable));
    }

    public PageResponse<AppointmentResponse> getDoctorAppointments(Long doctorUserId, LocalDate date, String status, Pageable pageable) {
        return toPageResponse(appointmentRepository.findByDoctorUserId(doctorUserId, date, status, pageable));
    }

    public PageResponse<AppointmentResponse> searchAppointments(String keyword, Long doctorId, LocalDate date, String status, Pageable pageable) {
        return toPageResponse(appointmentRepository.searchAppointments(
                keyword != null && !keyword.isBlank() ? keyword.trim() : null,
                doctorId, date, status, pageable));
    }

    public AppointmentResponse getById(Long id, UserPrincipal currentUser) {
        Appointment appointment = appointmentRepository.findWithDetailsById(id)
                .orElseThrow(() -> new AppException(ErrorCode.APPOINTMENT_NOT_FOUND));

        validateViewAccess(appointment, currentUser);

        List<AppointmentResponse.AppointmentLogItem> logs = appointmentLogRepository
                .findByAppointmentIdOrderByCreatedAtAsc(id).stream()
                .map(l -> AppointmentResponse.AppointmentLogItem.builder()
                        .id(l.getId())
                        .oldStatus(l.getOldStatus())
                        .newStatus(l.getNewStatus())
                        .changedByName(l.getChangedBy() != null ? l.getChangedBy().getFullName() : "Hệ thống")
                        .note(l.getNote())
                        .createdAt(l.getCreatedAt())
                        .build())
                .toList();

        AppointmentResponse res = mapToResponse(appointment);
        res.setLogs(logs);
        return res;
    }

    @Transactional
    public AppointmentResponse updateStatus(Long id, UpdateAppointmentStatusRequest request, UserPrincipal currentUser) {
        Appointment appointment = appointmentRepository.findWithDetailsById(id)
                .orElseThrow(() -> new AppException(ErrorCode.APPOINTMENT_NOT_FOUND));

        String newStatus = request.getStatus();
        String oldStatus = appointment.getStatus();

        if (RoleConstant.PATIENT.equalsIgnoreCase(currentUser.getRole())) {
            if (appointment.getPatientProfile().getUser() == null
                    || !appointment.getPatientProfile().getUser().getId().equals(currentUser.getId())) {
                throw new AppException(ErrorCode.FORBIDDEN, "Bạn không có quyền thao tác trên lịch hẹn này");
            }
            if (!"cancelled".equalsIgnoreCase(newStatus)) {
                throw new AppException(ErrorCode.FORBIDDEN, "Bệnh nhân chỉ được phép hủy lịch hẹn");
            }
        }

        if ("completed".equalsIgnoreCase(oldStatus) || "cancelled".equalsIgnoreCase(oldStatus)) {
            throw new AppException(ErrorCode.INVALID_APPOINTMENT_STATUS_TRANSITION,
                    "Không thể thay đổi trạng thái của lịch hẹn đã hoàn thành hoặc đã hủy");
        }

        appointment.setStatus(newStatus);
        appointment.setUpdatedAt(Instant.now());
        if ("cancelled".equalsIgnoreCase(newStatus)) {
            appointment.setCancellationReason(request.getNote());
            // Mở lại slot nếu đang bị đánh dấu booked
            DoctorSchedule schedule = appointment.getSchedule();
            if ("booked".equalsIgnoreCase(schedule.getStatus())) {
                schedule.setStatus("available");
                doctorScheduleRepository.save(schedule);
            }
        }

        appointmentRepository.save(appointment);

        User actor = userRepository.findById(currentUser.getId()).orElse(null);
        appointmentLogRepository.save(AppointmentLog.builder()
                .appointment(appointment)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .changedBy(actor)
                .note(request.getNote())
                .build());

        return getById(id, currentUser);
    }

    private void validateViewAccess(Appointment a, UserPrincipal currentUser) {
        String role = currentUser.getRole();
        if (RoleConstant.ADMIN.equalsIgnoreCase(role) || RoleConstant.STAFF.equalsIgnoreCase(role)) {
            return;
        }
        if (RoleConstant.DOCTOR.equalsIgnoreCase(role)
                && a.getDoctor().getUser().getId().equals(currentUser.getId())) {
            return;
        }
        if (RoleConstant.PATIENT.equalsIgnoreCase(role)
                && a.getPatientProfile().getUser() != null
                && a.getPatientProfile().getUser().getId().equals(currentUser.getId())) {
            return;
        }
        throw new AppException(ErrorCode.FORBIDDEN, "Bạn không có quyền xem lịch hẹn này");
    }

    private PageResponse<AppointmentResponse> toPageResponse(Page<Appointment> page) {
        List<AppointmentResponse> items = page.getContent().stream().map(this::mapToResponse).toList();
        return PageResponse.<AppointmentResponse>builder()
                .items(items)
                .pageNumber(page.getNumber() + 1)
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .isLast(page.isLast())
                .build();
    }

    private AppointmentResponse mapToResponse(Appointment a) {
        return AppointmentResponse.builder()
                .id(a.getId())
                .appointmentCode(a.getAppointmentCode())
                .patientProfileId(a.getPatientProfile().getId())
                .patientName(a.getPatientProfile().getFullName())
                .patientPhone(a.getPatientProfile().getPhone())
                .doctorId(a.getDoctor().getId())
                .doctorName(a.getDoctor().getUser() != null ? a.getDoctor().getUser().getFullName() : null)
                .scheduleId(a.getSchedule().getId())
                .appointmentDate(a.getAppointmentDate())
                .startTime(a.getSchedule().getSlot() != null ? a.getSchedule().getSlot().getStartTime() : null)
                .endTime(a.getSchedule().getSlot() != null ? a.getSchedule().getSlot().getEndTime() : null)
                .roomNumber(a.getSchedule().getRoom() != null ? a.getSchedule().getRoom().getRoomNumber() : null)
                .serviceId(a.getService() != null ? a.getService().getId() : null)
                .serviceName(a.getService() != null ? a.getService().getName() : null)
                .queueNumber(a.getQueueNumber())
                .symptoms(a.getSymptoms())
                .status(a.getStatus())
                .cancellationReason(a.getCancellationReason())
                .createdAt(a.getCreatedAt())
                .build();
    }
}
