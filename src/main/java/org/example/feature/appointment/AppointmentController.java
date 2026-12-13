package org.example.feature.appointment;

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
import org.example.feature.appointment.dto.AppointmentResponse;
import org.example.feature.appointment.dto.CreateAppointmentRequest;
import org.example.feature.appointment.dto.UpdateAppointmentStatusRequest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/appointments")
@RequiredArgsConstructor
@Tag(name = "Appointment Feature", description = "Các API đặt lịch khám bệnh, theo dõi số thứ tự và lịch sử trạng thái")
@SecurityRequirement(name = "BearerAuth")
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @RequireRole({RoleConstant.PATIENT, RoleConstant.STAFF, RoleConstant.ADMIN})
    @Operation(summary = "Đặt lịch hẹn khám mới", description = "Sinh mã lịch hẹn, cấp số thứ tự và tự động khóa slot nếu đạt giới hạn.")
    public ApiResponse<AppointmentResponse> create(
            @Valid @RequestBody CreateAppointmentRequest request,
            @Parameter(hidden = true) @CurrentUser UserPrincipal currentUser
    ) {
        return ApiResponse.success("Đặt lịch hẹn thành công", appointmentService.create(request, currentUser));
    }

    @GetMapping("/my")
    @RequireRole({RoleConstant.PATIENT})
    @Operation(summary = "Lịch hẹn của tôi (Bệnh nhân)")
    public ApiResponse<PageResponse<AppointmentResponse>> getMyAppointments(
            @Parameter(hidden = true) @CurrentUser UserPrincipal currentUser,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page > 0 ? page - 1 : 0, size);
        return ApiResponse.success("Lấy danh sách lịch hẹn thành công",
                appointmentService.getMyAppointments(currentUser.getId(), pageable));
    }

    @GetMapping("/doctor/my")
    @RequireRole({RoleConstant.DOCTOR})
    @Operation(summary = "Danh sách lịch khám của bác sĩ đang đăng nhập")
    public ApiResponse<PageResponse<AppointmentResponse>> getDoctorAppointments(
            @Parameter(hidden = true) @CurrentUser UserPrincipal currentUser,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page > 0 ? page - 1 : 0, size);
        return ApiResponse.success("Lấy danh sách lịch khám bác sĩ thành công",
                appointmentService.getDoctorAppointments(currentUser.getId(), date, status, pageable));
    }

    @GetMapping
    @RequireRole({RoleConstant.ADMIN, RoleConstant.STAFF})
    @Operation(summary = "Quản lý toàn bộ lịch hẹn (Admin / Staff)")
    public ApiResponse<PageResponse<AppointmentResponse>> searchAppointments(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page > 0 ? page - 1 : 0, size);
        return ApiResponse.success("Lấy danh sách lịch hẹn thành công",
                appointmentService.searchAppointments(keyword, doctorId, date, status, pageable));
    }

    @GetMapping("/{id:\\d+}")
    @RequireRole
    @Operation(summary = "Xem chi tiết lịch hẹn kèm lịch sử thay đổi trạng thái (logs)")
    public ApiResponse<AppointmentResponse> getById(
            @PathVariable Long id,
            @Parameter(hidden = true) @CurrentUser UserPrincipal currentUser
    ) {
        return ApiResponse.success("Lấy chi tiết lịch hẹn thành công", appointmentService.getById(id, currentUser));
    }

    @RequestMapping(value = "/{id:\\d+}/status", method = {RequestMethod.PATCH, RequestMethod.PUT})
    @RequireRole({RoleConstant.ADMIN, RoleConstant.STAFF, RoleConstant.DOCTOR, RoleConstant.PATIENT})
    @Operation(summary = "Cập nhật trạng thái lịch hẹn (confirmed / completed / cancelled / no_show)")
    public ApiResponse<AppointmentResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateAppointmentStatusRequest request,
            @Parameter(hidden = true) @CurrentUser UserPrincipal currentUser
    ) {
        return ApiResponse.success("Cập nhật trạng thái lịch hẹn thành công",
                appointmentService.updateStatus(id, request, currentUser));
    }
}
