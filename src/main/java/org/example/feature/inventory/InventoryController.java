package org.example.feature.inventory;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.common.api.ApiResponse;
import org.example.common.api.PageResponse;
import org.example.common.security.CurrentUser;
import org.example.common.security.RequireRole;
import org.example.common.security.RoleConstant;
import org.example.common.security.UserPrincipal;
import org.example.feature.inventory.dto.CreateMedicalSupplyRequest;
import org.example.feature.inventory.dto.ExportSupplyRequest;
import org.example.feature.inventory.dto.ImportSupplyBatchRequest;
import org.example.feature.inventory.model.MedicalSupply;
import org.example.feature.inventory.model.SupplyBatch;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
@Tag(name = "Inventory & Supply Feature", description = "Các API quản lý vật tư y tế, nhập lô và xuất kho theo nguyên tắc FEFO")
@SecurityRequirement(name = "BearerAuth")
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping("/supplies")
    @ResponseStatus(HttpStatus.CREATED)
    @RequireRole({RoleConstant.ADMIN, RoleConstant.STAFF})
    @Operation(summary = "Tạo mới vật tư y tế (Admin / Staff)")
    public ApiResponse<MedicalSupply> createSupply(@Valid @RequestBody CreateMedicalSupplyRequest request) {
        return ApiResponse.success("Tạo mới vật tư y tế thành công", inventoryService.createSupply(request));
    }

    @GetMapping("/supplies")
    @RequireRole({RoleConstant.ADMIN, RoleConstant.STAFF, RoleConstant.DOCTOR})
    @Operation(summary = "Tìm kiếm danh sách vật tư y tế")
    public ApiResponse<PageResponse<MedicalSupply>> searchSupplies(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page > 0 ? page - 1 : 0, size);
        return ApiResponse.success("Lấy danh sách vật tư thành công",
                inventoryService.searchSupplies(keyword, categoryId, pageable));
    }

    @GetMapping("/supplies/low-stock")
    @RequireRole({RoleConstant.ADMIN, RoleConstant.STAFF})
    @Operation(summary = "Cảnh báo vật tư dưới mức tồn kho tối thiểu")
    public ApiResponse<List<MedicalSupply>> getLowStockSupplies() {
        return ApiResponse.success("Lấy danh sách vật tư sắp hết hàng thành công", inventoryService.getLowStockSupplies());
    }

    @PostMapping("/import")
    @ResponseStatus(HttpStatus.CREATED)
    @RequireRole({RoleConstant.ADMIN, RoleConstant.STAFF})
    @Operation(summary = "Nhập lô vật tư mới vào kho")
    public ApiResponse<SupplyBatch> importBatch(
            @Valid @RequestBody ImportSupplyBatchRequest request,
            @Parameter(hidden = true) @CurrentUser UserPrincipal currentUser
    ) {
        return ApiResponse.success("Nhập lô vật tư thành công", inventoryService.importBatch(request, currentUser));
    }

    @PostMapping("/export")
    @RequireRole({RoleConstant.ADMIN, RoleConstant.STAFF, RoleConstant.DOCTOR})
    @Operation(summary = "Xuất kho vật tư theo nguyên tắc FEFO (Hết hạn trước xuất trước)")
    public ApiResponse<Void> exportFefo(
            @Valid @RequestBody ExportSupplyRequest request,
            @Parameter(hidden = true) @CurrentUser UserPrincipal currentUser
    ) {
        inventoryService.exportFefo(request, currentUser);
        return ApiResponse.success("Xuất kho vật tư theo FEFO thành công", null);
    }
}
