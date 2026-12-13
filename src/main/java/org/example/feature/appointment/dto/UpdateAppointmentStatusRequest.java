package org.example.feature.appointment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dữ liệu cập nhật trạng thái lịch hẹn")
public class UpdateAppointmentStatusRequest {

    @NotBlank(message = "Trạng thái mới không được để trống")
    @Pattern(regexp = "^(confirmed|completed|cancelled|no_show)$", message = "Trạng thái chỉ nhận: confirmed, completed, cancelled, no_show")
    @Schema(description = "Trạng thái mới", example = "confirmed", allowableValues = {"confirmed", "completed", "cancelled", "no_show"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private String status;

    @Size(max = 500, message = "Ghi chú / lý do không được vượt quá 500 ký tự")
    @Schema(description = "Ghi chú hoặc lý do hủy lịch", example = "Xác nhận lịch hẹn qua điện thoại")
    private String note;
}
