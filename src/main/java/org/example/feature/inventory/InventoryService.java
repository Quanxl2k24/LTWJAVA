package org.example.feature.inventory;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.common.api.PageResponse;
import org.example.common.exception.AppException;
import org.example.common.exception.ErrorCode;
import org.example.common.security.UserPrincipal;
import org.example.feature.appointment.model.Appointment;
import org.example.feature.appointment.repository.AppointmentRepository;
import org.example.feature.auth.model.User;
import org.example.feature.auth.repository.UserRepository;
import org.example.feature.inventory.dto.CreateMedicalSupplyRequest;
import org.example.feature.inventory.dto.ExportSupplyRequest;
import org.example.feature.inventory.dto.ImportSupplyBatchRequest;
import org.example.feature.inventory.model.*;
import org.example.feature.inventory.repository.*;
import org.example.feature.room.model.ExaminationRoom;
import org.example.feature.room.repository.ExaminationRoomRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryService {

    private final MedicalSupplyRepository supplyRepository;
    private final SupplyCategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final SupplyBatchRepository batchRepository;
    private final InventoryTransactionRepository transactionRepository;
    private final ExaminationRoomRepository roomRepository;
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;

    @Transactional
    public MedicalSupply createSupply(CreateMedicalSupplyRequest request) {
        if (supplyRepository.existsBySku(request.getSku().trim())) {
            throw new AppException(ErrorCode.SUPPLY_SKU_EXISTS);
        }

        SupplyCategory category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new AppException(ErrorCode.SUPPLY_CATEGORY_NOT_FOUND));
        }

        MedicalSupply supply = MedicalSupply.builder()
                .category(category)
                .sku(request.getSku().trim())
                .name(request.getName().trim())
                .unit(request.getUnit().trim())
                .minStockLevel(request.getMinStockLevel() != null ? request.getMinStockLevel() : 10)
                .totalQuantity(0)
                .unitPrice(request.getUnitPrice())
                .isChargeable(request.getIsChargeable() != null ? request.getIsChargeable() : false)
                .description(request.getDescription())
                .isActive(true)
                .build();

        return supplyRepository.save(supply);
    }

    public PageResponse<MedicalSupply> searchSupplies(String keyword, Integer categoryId, Pageable pageable) {
        Page<MedicalSupply> page = supplyRepository.searchSupplies(keyword, categoryId, pageable);
        return PageResponse.<MedicalSupply>builder()
                .items(page.getContent())
                .pageNumber(page.getNumber() + 1)
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .isLast(page.isLast())
                .build();
    }

    public List<MedicalSupply> getLowStockSupplies() {
        return supplyRepository.findLowStockSupplies();
    }

    @Transactional
    public SupplyBatch importBatch(ImportSupplyBatchRequest request, UserPrincipal currentUser) {
        MedicalSupply supply = supplyRepository.findById(request.getSupplyId())
                .orElseThrow(() -> new AppException(ErrorCode.SUPPLY_NOT_FOUND));

        Supplier supplier = null;
        if (request.getSupplierId() != null) {
            supplier = supplierRepository.findById(request.getSupplierId())
                    .orElseThrow(() -> new AppException(ErrorCode.SUPPLIER_NOT_FOUND));
        }

        SupplyBatch batch = SupplyBatch.builder()
                .supply(supply)
                .supplier(supplier)
                .batchNumber(request.getBatchNumber().trim())
                .initialQuantity(request.getQuantity())
                .remainingQuantity(request.getQuantity())
                .importPrice(request.getImportPrice())
                .manufacturingDate(request.getManufacturingDate())
                .expirationDate(request.getExpirationDate())
                .status("active")
                .build();

        SupplyBatch savedBatch = batchRepository.save(batch);

        supply.setTotalQuantity(supply.getTotalQuantity() + request.getQuantity());
        supplyRepository.save(supply);

        User actor = userRepository.findById(currentUser.getId()).orElse(null);
        transactionRepository.save(InventoryTransaction.builder()
                .transactionCode("IMP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .supply(supply)
                .batch(savedBatch)
                .transactionType("import")
                .quantity(request.getQuantity())
                .performedBy(actor)
                .note(request.getNote())
                .build());

        log.info("Đã nhập {} {} vào lô {} cho vật tư {}", request.getQuantity(), supply.getUnit(), savedBatch.getBatchNumber(), supply.getSku());
        return savedBatch;
    }

    @Transactional
    public void exportFefo(ExportSupplyRequest request, UserPrincipal currentUser) {
        MedicalSupply supply = supplyRepository.findById(request.getSupplyId())
                .orElseThrow(() -> new AppException(ErrorCode.SUPPLY_NOT_FOUND));

        if (supply.getTotalQuantity() < request.getQuantity()) {
            throw new AppException(ErrorCode.INSUFFICIENT_STOCK,
                    "Tồn kho vật tư '" + supply.getName() + "' không đủ (còn: " + supply.getTotalQuantity() + ", yêu cầu: " + request.getQuantity() + ")");
        }

        ExaminationRoom room = null;
        if (request.getRoomId() != null) {
            room = roomRepository.findById(request.getRoomId())
                    .orElseThrow(() -> new AppException(ErrorCode.ROOM_NOT_FOUND));
        }

        Appointment appointment = null;
        if (request.getAppointmentId() != null) {
            appointment = appointmentRepository.findById(request.getAppointmentId())
                    .orElseThrow(() -> new AppException(ErrorCode.APPOINTMENT_NOT_FOUND));
        }

        User actor = userRepository.findById(currentUser.getId()).orElse(null);

        List<SupplyBatch> batches = batchRepository.findAvailableBatchesFefo(supply.getId());
        int remainingToExport = request.getQuantity();

        for (SupplyBatch batch : batches) {
            if (remainingToExport <= 0) break;

            int deduct = Math.min(batch.getRemainingQuantity(), remainingToExport);
            batch.setRemainingQuantity(batch.getRemainingQuantity() - deduct);
            if (batch.getRemainingQuantity() == 0) {
                batch.setStatus("depleted");
            }
            batchRepository.save(batch);

            transactionRepository.save(InventoryTransaction.builder()
                    .transactionCode("EXP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                    .supply(supply)
                    .batch(batch)
                    .transactionType("export")
                    .quantity(-deduct)
                    .room(room)
                    .appointment(appointment)
                    .performedBy(actor)
                    .note(request.getNote())
                    .build());

            remainingToExport -= deduct;
        }

        if (remainingToExport > 0) {
            throw new AppException(ErrorCode.INSUFFICIENT_STOCK);
        }

        supply.setTotalQuantity(supply.getTotalQuantity() - request.getQuantity());
        supplyRepository.save(supply);
        log.info("Đã xuất FEFO {} {} vật tư {}", request.getQuantity(), supply.getUnit(), supply.getSku());
    }
}
