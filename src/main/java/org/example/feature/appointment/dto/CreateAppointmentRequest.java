package org.example.feature.appointment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dữ liệu đặt lịch hẹn khám mới")
public class CreateAppointmentRequest {

    @NotNull(message = "ID hồ sơ bệnh nhân không được để trống")
    @Schema(description = "ID hồ sơ bệnh nhân", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long patientProfileId;

    @NotNull(message = "ID ca trực của bác sĩ không được để trống")
    @Schema(description = "ID lịch làm việc của bác sĩ (doctor_schedules.id)", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long scheduleId;

    @Schema(description = "ID dịch vụ khám (tùy chọn)", example = "1")
    private Integer serviceId;

    @Size(max = 2000, message = "Mô tả triệu chứng không được vượt quá 2000 ký tự")
    @Schema(description = "Triệu chứng hoặc lý do khám", example = "Đau đầu kéo dài 3 ngày, chóng mặt")
    private String symptoms;
}
