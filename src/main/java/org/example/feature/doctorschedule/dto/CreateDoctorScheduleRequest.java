package org.example.feature.doctorschedule.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dữ liệu tạo lịch làm việc (ca trực) cho bác sĩ (hỗ trợ xếp nhiều khung giờ cùng lúc)")
public class CreateDoctorScheduleRequest {

    @NotNull(message = "ID bác sĩ không được để trống")
    @Schema(description = "ID hồ sơ bác sĩ", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long doctorId;

    @Schema(description = "ID phòng khám (nếu có)", example = "1")
    private Integer roomId;

    @NotNull(message = "Ngày làm việc không được để trống")
    @Schema(description = "Ngày làm việc (YYYY-MM-DD)", example = "2026-12-20", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate workDate;

    @NotEmpty(message = "Danh sách khung giờ không được để trống")
    @Schema(description = "Danh sách ID khung giờ khám trong ngày", example = "[1, 2, 3]", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Integer> slotIds;

    @Min(value = 1, message = "Số bệnh nhân tối đa mỗi ca phải >= 1")
    @Schema(description = "Số lượng bệnh nhân tối đa trong 1 ca (mặc định: 1)", example = "1", defaultValue = "1")
    @Builder.Default
    private Integer maxPatients = 1;
}
