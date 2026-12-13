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
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dữ liệu nhập lô vật tư vào kho")
public class ImportSupplyBatchRequest {

    @NotNull(message = "ID vật tư không được để trống")
    private Long supplyId;

    private Integer supplierId;

    @NotBlank(message = "Số lô không được để trống")
    private String batchNumber;

    @NotNull
    @Min(value = 1, message = "Số lượng nhập phải >= 1")
    private Integer quantity;

    @NotNull
    @Builder.Default
    private BigDecimal importPrice = BigDecimal.ZERO;

    private LocalDate manufacturingDate;

    @NotNull(message = "Hạn sử dụng không được để trống")
    private LocalDate expirationDate;

    private String note;
}
