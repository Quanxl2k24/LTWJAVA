package org.example.feature.payment;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.common.api.ApiResponse;
import org.example.common.security.RequireRole;
import org.example.common.security.RoleConstant;
import org.example.feature.payment.dto.ConfirmPaymentRequest;
import org.example.feature.payment.dto.CreatePaymentRequest;
import org.example.feature.payment.dto.PaymentResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payment Feature", description = "Các API quản lý thanh toán và hoàn tiền lịch hẹn khám")
@SecurityRequirement(name = "BearerAuth")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @RequireRole({RoleConstant.PATIENT, RoleConstant.STAFF, RoleConstant.ADMIN})
    @Operation(summary = "Khởi tạo giao dịch thanh toán cho lịch hẹn")
    public ApiResponse<PaymentResponse> createPayment(@Valid @RequestBody CreatePaymentRequest request) {
        return ApiResponse.success("Khởi tạo thanh toán thành công", paymentService.createPayment(request));
    }

    @RequestMapping(value = "/{id:\\d+}/confirm", method = {RequestMethod.PATCH, RequestMethod.PUT})
    @RequireRole({RoleConstant.STAFF, RoleConstant.ADMIN})
    @Operation(summary = "Xác nhận đã thanh toán (Admin / Staff)", description = "Chuyển trạng thái sang paid và tự động xác nhận lịch hẹn (confirmed).")
    public ApiResponse<PaymentResponse> confirmPayment(
            @PathVariable Long id,
            @RequestBody(required = false) ConfirmPaymentRequest request
    ) {
        return ApiResponse.success("Xác nhận thanh toán thành công", paymentService.confirmPayment(id, request));
    }

    @RequestMapping(value = "/{id:\\d+}/refund", method = {RequestMethod.PATCH, RequestMethod.PUT})
    @RequireRole({RoleConstant.STAFF, RoleConstant.ADMIN})
    @Operation(summary = "Hoàn tiền giao dịch (Admin / Staff)")
    public ApiResponse<PaymentResponse> refundPayment(@PathVariable Long id) {
        return ApiResponse.success("Hoàn tiền thành công", paymentService.refundPayment(id));
    }

    @GetMapping("/appointment/{appointmentId:\\d+}")
    @RequireRole
    @Operation(summary = "Xem thông tin thanh toán theo ID lịch hẹn")
    public ApiResponse<PaymentResponse> getByAppointmentId(@PathVariable Long appointmentId) {
        return ApiResponse.success("Lấy thông tin thanh toán thành công", paymentService.getByAppointmentId(appointmentId));
    }
}
