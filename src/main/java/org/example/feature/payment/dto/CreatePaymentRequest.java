package org.example.feature.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dữ liệu khởi tạo giao dịch thanh toán cho lịch hẹn")
public class CreatePaymentRequest {

    @NotNull(message = "ID lịch hẹn không được để trống")
    @Schema(description = "ID lịch hẹn", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long appointmentId;

    @NotBlank(message = "Phương thức thanh toán không được để trống")
    @Pattern(regexp = "^(cash|bank_transfer|momo|vnpay|credit_card)$", message = "Phương thức thanh toán không hợp lệ")
    @Schema(description = "Phương thức thanh toán", example = "cash", allowableValues = {"cash", "bank_transfer", "momo", "vnpay", "credit_card"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private String paymentMethod;
}
