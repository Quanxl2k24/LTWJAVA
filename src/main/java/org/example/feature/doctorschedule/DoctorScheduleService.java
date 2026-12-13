package org.example.feature.doctorschedule;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.common.api.PageResponse;
import org.example.common.exception.AppException;
import org.example.common.exception.ErrorCode;
import org.example.common.security.RoleConstant;
import org.example.common.security.UserPrincipal;
import org.example.feature.doctorprofile.model.DoctorProfile;
import org.example.feature.doctorprofile.repository.DoctorProfileRepository;
import org.example.feature.doctorschedule.dto.CreateDoctorScheduleRequest;
import org.example.feature.doctorschedule.dto.DoctorScheduleResponse;
import org.example.feature.doctorschedule.dto.UpdateScheduleStatusRequest;
import org.example.feature.doctorschedule.model.DoctorSchedule;
import org.example.feature.doctorschedule.repository.DoctorScheduleRepository;
import org.example.feature.room.model.ExaminationRoom;
import org.example.feature.room.repository.ExaminationRoomRepository;
import org.example.feature.timeslot.model.TimeSlot;
import org.example.feature.timeslot.repository.TimeSlotRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DoctorScheduleService {

    private final DoctorScheduleRepository scheduleRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final ExaminationRoomRepository roomRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final JdbcTemplate jdbcTemplate;

    public PageResponse<DoctorScheduleResponse> getSchedules(
            Long doctorId,
            Integer specialtyId,
            LocalDate workDate,
            String status,
            Pageable pageable
    ) {
        Page<DoctorSchedule> page = scheduleRepository.searchSchedules(doctorId, specialtyId, workDate, status, pageable);
        List<DoctorScheduleResponse> items = page.getContent().stream()
                .map(this::mapToResponse)
                .toList();

        return PageResponse.<DoctorScheduleResponse>builder()
                .items(items)
                .pageNumber(page.getNumber() + 1)
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .isLast(page.isLast())
                .build();
    }

    public DoctorScheduleResponse getById(Long id) {
        DoctorSchedule schedule = scheduleRepository.findWithDetailsById(id)
                .orElseThrow(() -> new AppException(ErrorCode.SCHEDULE_NOT_FOUND));
        return mapToResponse(schedule);
    }

    @Transactional
    public List<DoctorScheduleResponse> createSchedules(CreateDoctorScheduleRequest request) {
        DoctorProfile doctor = doctorProfileRepository.findWithDetailsById(request.getDoctorId())
                .orElseThrow(() -> new AppException(ErrorCode.DOCTOR_PROFILE_NOT_FOUND));

        ExaminationRoom room = null;
        if (request.getRoomId() != null) {
            room = roomRepository.findById(request.getRoomId())
                    .orElseThrow(() -> new AppException(ErrorCode.ROOM_NOT_FOUND));
            if (!Boolean.TRUE.equals(room.getIsActive())) {
                throw new AppException(ErrorCode.ROOM_INACTIVE);
            }
        }

        List<DoctorScheduleResponse> results = new ArrayList<>();
        int maxPatients = request.getMaxPatients() != null ? request.getMaxPatients() : 1;

        for (Integer slotId : request.getSlotIds()) {
            TimeSlot slot = timeSlotRepository.findById(slotId)
                    .orElseThrow(() -> new AppException(ErrorCode.SLOT_NOT_FOUND, "Không tìm thấy khung giờ ID: " + slotId));

            if (scheduleRepository.existsByDoctorIdAndWorkDateAndSlotId(doctor.getId(), request.getWorkDate(), slotId)) {
                throw new AppException(ErrorCode.SCHEDULE_ALREADY_EXISTS,
                        "Bác sĩ đã có lịch làm việc ngày " + request.getWorkDate() + " tại khung giờ " + slot.getStartTime() + "-" + slot.getEndTime());
            }

            DoctorSchedule schedule = DoctorSchedule.builder()
                    .doctor(doctor)
                    .room(room)
                    .workDate(request.getWorkDate())
                    .slot(slot)
                    .maxPatients(maxPatients)
                    .status("available")
                    .build();

            DoctorSchedule saved = scheduleRepository.save(schedule);
            results.add(mapToResponse(saved));
        }

        log.info("Đã tạo {} ca trực cho bác sĩ ID={} ngày {}", results.size(), doctor.getId(), request.getWorkDate());
        return results;
    }

    @Transactional
    public DoctorScheduleResponse updateStatus(Long id, UpdateScheduleStatusRequest request, UserPrincipal currentUser) {
        DoctorSchedule schedule = scheduleRepository.findWithDetailsById(id)
                .orElseThrow(() -> new AppException(ErrorCode.SCHEDULE_NOT_FOUND));

        if (currentUser != null && RoleConstant.DOCTOR.equalsIgnoreCase(currentUser.getRole())) {
            if (!schedule.getDoctor().getUser().getId().equals(currentUser.getId())) {
                throw new AppException(ErrorCode.FORBIDDEN, "Bạn chỉ được phép thay đổi trạng thái ca trực của chính mình");
            }
        }

        schedule.setStatus(request.getStatus());
        return mapToResponse(scheduleRepository.save(schedule));
    }

    @Transactional
    public void deleteSchedule(Long id) {
        DoctorSchedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.SCHEDULE_NOT_FOUND));

        try {
            Integer tableExists = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM information_schema.tables WHERE LOWER(table_name) = 'appointments'",
                    Integer.class
            );
            if (tableExists != null && tableExists > 0) {
                Long appointmentCount = jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM appointments WHERE schedule_id = ?",
                        Long.class,
                        id
                );
                if (appointmentCount != null && appointmentCount > 0) {
                    throw new AppException(ErrorCode.CANNOT_DELETE_SCHEDULE_WITH_APPOINTMENTS);
                }
            }
            scheduleRepository.delete(schedule);
            scheduleRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new AppException(ErrorCode.CANNOT_DELETE_SCHEDULE_WITH_APPOINTMENTS);
        }
    }

    private DoctorScheduleResponse mapToResponse(DoctorSchedule ds) {
        DoctorProfile doc = ds.getDoctor();
        ExaminationRoom room = ds.getRoom();
        TimeSlot slot = ds.getSlot();

        return DoctorScheduleResponse.builder()
                .id(ds.getId())
                .doctorId(doc.getId())
                .doctorName(doc.getUser() != null ? doc.getUser().getFullName() : null)
                .doctorTitle(doc.getTitle())
                .specialtyId(doc.getSpecialty() != null ? doc.getSpecialty().getId() : null)
                .specialtyName(doc.getSpecialty() != null ? doc.getSpecialty().getName() : null)
                .roomId(room != null ? room.getId() : null)
                .roomNumber(room != null ? room.getRoomNumber() : null)
                .building(room != null ? room.getBuilding() : null)
                .workDate(ds.getWorkDate())
                .slotId(slot.getId())
                .startTime(slot.getStartTime())
                .endTime(slot.getEndTime())
                .session(slot.getSession())
                .maxPatients(ds.getMaxPatients())
                .status(ds.getStatus())
                .build();
    }
}
