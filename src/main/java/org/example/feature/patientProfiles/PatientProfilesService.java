package org.example.feature.patientProfiles;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.common.api.PageResponse;
import org.example.common.exception.AppException;
import org.example.common.exception.ErrorCode;
import org.example.common.security.RoleConstant;
import org.example.common.security.UserPrincipal;
import org.example.feature.auth.model.User;
import org.example.feature.auth.repository.UserRepository;
import org.example.feature.patientProfiles.dto.CreatePatientProfileRequest;
import org.example.feature.patientProfiles.dto.PatientProfileResponse;
import org.example.feature.patientProfiles.dto.UpdatePatientProfileRequest;
import org.example.feature.patientProfiles.model.PatientProfile;
import org.example.feature.patientProfiles.repository.PatientProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PatientProfilesService {

    private final PatientProfileRepository patientProfileRepository;
    private final UserRepository userRepository;
    private final JdbcTemplate jdbcTemplate;

    public List<PatientProfileResponse> getMyPatientProfiles(Long userId) {
        return patientProfileRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    public PageResponse<PatientProfileResponse> searchProfiles(String keyword, Pageable pageable) {
        Page<PatientProfile> pageResult = patientProfileRepository.searchProfiles(
                keyword != null && !keyword.isBlank() ? keyword.trim() : null,
                pageable
        );

        List<PatientProfileResponse> items = pageResult.getContent().stream()
                .map(this::mapToResponse)
                .toList();

        return PageResponse.<PatientProfileResponse>builder()
                .items(items)
                .pageNumber(pageResult.getNumber() + 1)
                .pageSize(pageResult.getSize())
                .totalElements(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .isLast(pageResult.isLast())
                .build();
    }

    public PatientProfileResponse getById(Long id, UserPrincipal currentUser) {
        PatientProfile profile = findByIdOrThrow(id);
        validateReadAccess(profile, currentUser);
        return mapToResponse(profile);
    }

    @Transactional
    public PatientProfileResponse create(CreatePatientProfileRequest request, UserPrincipal currentUser) {
        User owner = null;
        if (isAdminOrStaff(currentUser)) {
            if (request.getUserId() != null) {
                owner = userRepository.findById(request.getUserId())
                        .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND, "Không tìm thấy người dùng với ID: " + request.getUserId()));
            }
        } else {
            owner = userRepository.findById(currentUser.getId())
                    .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        }

        PatientProfile profile = PatientProfile.builder()
                .user(owner)
                .fullName(request.getFullName().trim())
                .phone(request.getPhone().trim())
                .identityCard(request.getIdentityCard() != null ? request.getIdentityCard().trim() : null)
                .dateOfBirth(request.getDateOfBirth())
                .gender(request.getGender())
                .address(request.getAddress())
                .medicalHistory(request.getMedicalHistory())
                .build();

        PatientProfile saved = patientProfileRepository.save(profile);
        log.info("Đã tạo mới hồ sơ bệnh nhân ID={}, fullName={}", saved.getId(), saved.getFullName());
        return mapToResponse(saved);
    }

    @Transactional
    public PatientProfileResponse update(Long id, UpdatePatientProfileRequest request, UserPrincipal currentUser) {
        PatientProfile profile = findByIdOrThrow(id);
        validateWriteAccess(profile, currentUser);

        profile.setFullName(request.getFullName().trim());
        profile.setPhone(request.getPhone().trim());
        profile.setIdentityCard(request.getIdentityCard() != null ? request.getIdentityCard().trim() : null);
        profile.setDateOfBirth(request.getDateOfBirth());
        profile.setGender(request.getGender());
        profile.setAddress(request.getAddress());
        profile.setMedicalHistory(request.getMedicalHistory());

        PatientProfile updated = patientProfileRepository.save(profile);
        log.info("Đã cập nhật hồ sơ bệnh nhân ID={}", id);
        return mapToResponse(updated);
    }

    @Transactional
    public void delete(Long id, UserPrincipal currentUser) {
        PatientProfile profile = findByIdOrThrow(id);
        validateWriteAccess(profile, currentUser);

        try {
            Integer tableExists = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM information_schema.tables WHERE LOWER(table_name) = 'appointments'",
                    Integer.class
            );
            if (tableExists != null && tableExists > 0) {
                Long appointmentCount = jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM appointments WHERE patient_profile_id = ?",
                        Long.class,
                        id
                );
                if (appointmentCount != null && appointmentCount > 0) {
                    throw new AppException(ErrorCode.CANNOT_DELETE_PATIENT_PROFILE_WITH_APPOINTMENTS);
                }
            }

            patientProfileRepository.delete(profile);
            patientProfileRepository.flush();
            log.info("Đã xóa hồ sơ bệnh nhân ID={}", id);
        } catch (DataIntegrityViolationException e) {
            throw new AppException(ErrorCode.CANNOT_DELETE_PATIENT_PROFILE_WITH_APPOINTMENTS);
        }
    }

    private PatientProfile findByIdOrThrow(Long id) {
        return patientProfileRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PATIENT_PROFILE_NOT_FOUND, "Không tìm thấy hồ sơ bệnh nhân với ID: " + id));
    }

    private void validateReadAccess(PatientProfile profile, UserPrincipal currentUser) {
        if (isAdminOrStaff(currentUser) || RoleConstant.DOCTOR.equalsIgnoreCase(currentUser.getRole())) {
            return;
        }
        if (profile.getUser() == null || !profile.getUser().getId().equals(currentUser.getId())) {
            throw new AppException(ErrorCode.FORBIDDEN, "Bạn không có quyền xem hồ sơ bệnh nhân này");
        }
    }

    private void validateWriteAccess(PatientProfile profile, UserPrincipal currentUser) {
        if (isAdminOrStaff(currentUser)) {
            return;
        }
        if (profile.getUser() == null || !profile.getUser().getId().equals(currentUser.getId())) {
            throw new AppException(ErrorCode.FORBIDDEN, "Bạn không có quyền chỉnh sửa hoặc xóa hồ sơ bệnh nhân này");
        }
    }

    private boolean isAdminOrStaff(UserPrincipal currentUser) {
        if (currentUser == null || currentUser.getRole() == null) {
            return false;
        }
        return RoleConstant.ADMIN.equalsIgnoreCase(currentUser.getRole())
                || RoleConstant.STAFF.equalsIgnoreCase(currentUser.getRole());
    }

    private PatientProfileResponse mapToResponse(PatientProfile profile) {
        return PatientProfileResponse.builder()
                .id(profile.getId())
                .userId(profile.getUser() != null ? profile.getUser().getId() : null)
                .fullName(profile.getFullName())
                .phone(profile.getPhone())
                .identityCard(profile.getIdentityCard())
                .dateOfBirth(profile.getDateOfBirth())
                .gender(profile.getGender())
                .address(profile.getAddress())
                .medicalHistory(profile.getMedicalHistory())
                .createdAt(profile.getCreatedAt())
                .build();
    }
}
