package org.example.feature.doctorschedule;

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
import org.example.feature.doctorschedule.dto.CreateDoctorScheduleRequest;
import org.example.feature.doctorschedule.dto.DoctorScheduleResponse;
import org.example.feature.doctorschedule.dto.UpdateScheduleStatusRequest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/doctor-schedules")
@RequiredArgsConstructor
@Tag(name = "Doctor Schedule Feature", description = "Các API quản lý ca trực & lịch làm việc của bác sĩ")
public class DoctorScheduleController {

    private final DoctorScheduleService doctorScheduleService;

    @GetMapping
    @Operation(summary = "Tra cứu lịch làm việc của bác sĩ (Public / Authenticated)", description = "Lọc theo bác sĩ, chuyên khoa, ngày làm việc và trạng thái.")
    public ApiResponse<PageResponse<DoctorScheduleResponse>> getSchedules(
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) Integer specialtyId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate workDate,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page > 0 ? page - 1 : 0, size, Sort.by("workDate").ascending());
        return ApiResponse.success("Lấy lịch làm việc thành công",
                doctorScheduleService.getSchedules(doctorId, specialtyId, workDate, status, pageable));
    }

    @GetMapping("/{id:\\d+}")
    @Operation(summary = "Xem chi tiết ca trực theo ID")
    public ApiResponse<DoctorScheduleResponse> getById(@PathVariable Long id) {
        return ApiResponse.success("Lấy chi tiết ca trực thành công", doctorScheduleService.getById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @RequireRole({RoleConstant.ADMIN, RoleConstant.STAFF})
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Xếp ca trực cho bác sĩ (Admin / Staff)", description = "Hỗ trợ xếp nhiều khung giờ trong cùng 1 ngày cho bác sĩ.")
    public ApiResponse<List<DoctorScheduleResponse>> createSchedules(@Valid @RequestBody CreateDoctorScheduleRequest request) {
        return ApiResponse.success("Tạo lịch làm việc thành công", doctorScheduleService.createSchedules(request));
    }

    @RequestMapping(value = "/{id:\\d+}/status", method = {RequestMethod.PATCH, RequestMethod.PUT})
    @RequireRole({RoleConstant.ADMIN, RoleConstant.STAFF, RoleConstant.DOCTOR})
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Đổi trạng thái ca trực (available / booked / off)")
    public ApiResponse<DoctorScheduleResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateScheduleStatusRequest request,
            @Parameter(hidden = true) @CurrentUser UserPrincipal currentUser
    ) {
        return ApiResponse.success("Cập nhật trạng thái ca trực thành công",
                doctorScheduleService.updateStatus(id, request, currentUser));
    }

    @DeleteMapping("/{id:\\d+}")
    @RequireRole({RoleConstant.ADMIN, RoleConstant.STAFF})
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Xóa ca trực bác sĩ", description = "Chỉ xóa được nếu ca trực chưa có lịch hẹn của bệnh nhân.")
    public ApiResponse<Void> deleteSchedule(@PathVariable Long id) {
        doctorScheduleService.deleteSchedule(id);
        return ApiResponse.success("Xóa ca trực thành công", null);
    }
}
