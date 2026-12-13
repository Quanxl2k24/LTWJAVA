package org.example.feature.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dữ liệu xác nhận thanh toán")
public class ConfirmPaymentRequest {

    @Size(max = 100, message = "Mã giao dịch không được vượt quá 100 ký tự")
    @Schema(description = "Mã giao dịch đối soát từ ngân hàng / ví điện tử (tùy chọn)", example = "VNP14523698")
    private String transactionCode;
}
