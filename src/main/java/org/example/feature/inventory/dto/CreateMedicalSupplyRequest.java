package org.example.feature.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dữ liệu tạo mới vật tư y tế")
public class CreateMedicalSupplyRequest {

    @Schema(description = "ID danh mục vật tư", example = "1")
    private Integer categoryId;

    @NotBlank(message = "Mã SKU không được để trống")
    @Schema(description = "Mã SKU duy nhất", example = "VT-KT-001", requiredMode = Schema.RequiredMode.REQUIRED)
    private String sku;

    @NotBlank(message = "Tên vật tư không được để trống")
    @Schema(description = "Tên vật tư y tế", example = "Khẩu trang y tế 4 lớp", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @NotBlank(message = "Đơn vị tính không được để trống")
    @Schema(description = "Đơn vị tính", example = "Hộp", requiredMode = Schema.RequiredMode.REQUIRED)
    private String unit;

    @Min(0)
    @Builder.Default
    private Integer minStockLevel = 10;

    @NotNull
    @Builder.Default
    private BigDecimal unitPrice = BigDecimal.ZERO;

    @Builder.Default
    private Boolean isChargeable = false;

    private String description;
}
