package org.example.feature.inventory.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "supply_batches", uniqueConstraints = {
        @UniqueConstraint(name = "uq_supply_batches_supply_batch", columnNames = {"supply_id", "batch_number"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupplyBatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supply_id", nullable = false)
    private MedicalSupply supply;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(name = "batch_number", nullable = false, length = 50)
    private String batchNumber;

    @Column(name = "initial_quantity", nullable = false)
    private Integer initialQuantity;

    @Column(name = "remaining_quantity", nullable = false)
    private Integer remainingQuantity;

    @Column(name = "import_price", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal importPrice = BigDecimal.ZERO;

    @Column(name = "manufacturing_date")
    private LocalDate manufacturingDate;

    @Column(name = "expiration_date")
    private LocalDate expirationDate;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "active"; // 'active', 'depleted', 'expired', 'recalled'

    @Column(name = "received_at", updatable = false)
    @Builder.Default
    private Instant receivedAt = Instant.now();
}
