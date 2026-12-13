package org.example.feature.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dữ liệu xuất kho vật tư theo FEFO (hết hạn trước xuất trước)")
public class ExportSupplyRequest {

    @NotNull(message = "ID vật tư không được để trống")
    private Long supplyId;

    @NotNull
    @Min(value = 1, message = "Số lượng xuất phải >= 1")
    private Integer quantity;

    @Schema(description = "ID phòng khám nhận vật tư (nếu xuất phòng)")
    private Integer roomId;

    @Schema(description = "ID lịch hẹn (nếu xuất tiêu hao cho ca khám)")
    private Long appointmentId;

    private String note;
}
