package org.example.feature.doctorschedule.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Cập nhật trạng thái ca trực bác sĩ")
public class UpdateScheduleStatusRequest {

    @NotBlank(message = "Trạng thái không được để trống")
    @Pattern(regexp = "^(available|booked|off)$", message = "Trạng thái chỉ nhận: available, booked, off")
    @Schema(description = "Trạng thái mới", example = "off", allowableValues = {"available", "booked", "off"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private String status;
}
