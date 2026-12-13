package org.example.feature.patientProfiles;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.common.api.ApiResponse;
import org.example.common.api.PageResponse;
import org.example.common.security.CurrentUser;
import org.example.common.security.RequireRole;
import org.example.common.security.RoleConstant;
import org.example.common.security.UserPrincipal;
import org.example.feature.patientProfiles.dto.CreatePatientProfileRequest;
import org.example.feature.patientProfiles.dto.PatientProfileResponse;
import org.example.feature.patientProfiles.dto.UpdatePatientProfileRequest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/v1/patient-profiles", "/api/v1/patient-profile"})
@RequiredArgsConstructor
@Tag(name = "Patient Profile Feature", description = "Các API quản lý hồ sơ bệnh nhân (bản thân & người nhà)")
@SecurityRequirement(name = "BearerAuth")
public class PatientProfilesController {

    private final PatientProfilesService patientProfilesService;

    @GetMapping("/me")
    @RequireRole
    @Operation(
            summary = "Lấy danh sách hồ sơ bệnh nhân của người dùng hiện tại",
            description = "Trả về tất cả các hồ sơ bệnh nhân (bản thân, người thân) được liên kết với tài khoản đang đăng nhập"
    )
    public ApiResponse<List<PatientProfileResponse>> getMyProfiles(@Parameter(hidden = true) @CurrentUser UserPrincipal currentUser) {
        List<PatientProfileResponse> profiles = patientProfilesService.getMyPatientProfiles(currentUser.getId());
        return ApiResponse.success("Lấy danh sách hồ sơ bệnh nhân thành công", profiles);
    }

    @GetMapping
    @RequireRole({RoleConstant.ADMIN, RoleConstant.STAFF, RoleConstant.DOCTOR})
    @Operation(
            summary = "Tìm kiếm danh sách hồ sơ bệnh nhân (Admin / Staff / Doctor)",
            description = "Hỗ trợ tìm kiếm theo họ tên, số điện thoại hoặc số CCCD/BHYT kèm phân trang."
    )
    public ApiResponse<PageResponse<PatientProfileResponse>> searchProfiles(
            @Parameter(description = "Từ khóa tìm kiếm (tên, SĐT, CCCD)", example = "Nguyễn")
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page > 0 ? page - 1 : 0, size, Sort.by("createdAt").descending());
        return ApiResponse.success("Tìm kiếm hồ sơ bệnh nhân thành công", patientProfilesService.searchProfiles(keyword, pageable));
    }

    @GetMapping("/{id:\\d+}")
    @RequireRole
    @Operation(
            summary = "Xem chi tiết hồ sơ bệnh nhân theo ID",
            description = "Bệnh nhân chỉ xem được hồ sơ của mình; Admin/Staff/Doctor xem được mọi hồ sơ."
    )
    public ApiResponse<PatientProfileResponse> getById(
            @PathVariable Long id,
            @Parameter(hidden = true) @CurrentUser UserPrincipal currentUser
    ) {
        return ApiResponse.success("Lấy thông tin hồ sơ bệnh nhân thành công", patientProfilesService.getById(id, currentUser));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @RequireRole
    @Operation(
            summary = "Tạo mới hồ sơ bệnh nhân",
            description = "Bệnh nhân tạo hồ sơ cho bản thân/người nhà; Admin/Staff có thể tạo hộ và chỉ định userId."
    )
    public ApiResponse<PatientProfileResponse> create(
            @Valid @RequestBody CreatePatientProfileRequest request,
            @Parameter(hidden = true) @CurrentUser UserPrincipal currentUser
    ) {
        return ApiResponse.success("Tạo hồ sơ bệnh nhân thành công", patientProfilesService.create(request, currentUser));
    }

    @PutMapping("/{id:\\d+}")
    @RequireRole
    @Operation(
            summary = "Cập nhật hồ sơ bệnh nhân",
            description = "Bệnh nhân chỉ sửa được hồ sơ của mình; Admin/Staff sửa được mọi hồ sơ."
    )
    public ApiResponse<PatientProfileResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdatePatientProfileRequest request,
            @Parameter(hidden = true) @CurrentUser UserPrincipal currentUser
    ) {
        return ApiResponse.success("Cập nhật hồ sơ bệnh nhân thành công", patientProfilesService.update(id, request, currentUser));
    }

    @DeleteMapping("/{id:\\d+}")
    @RequireRole
    @Operation(
            summary = "Xóa hồ sơ bệnh nhân",
            description = "Chỉ xóa được nếu hồ sơ chưa phát sinh lịch hẹn khám."
    )
    public ApiResponse<Void> delete(
            @PathVariable Long id,
            @Parameter(hidden = true) @CurrentUser UserPrincipal currentUser
    ) {
        patientProfilesService.delete(id, currentUser);
        return ApiResponse.success("Xóa hồ sơ bệnh nhân thành công", null);
    }
}
