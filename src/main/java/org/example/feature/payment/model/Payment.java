package org.example.feature.payment.model;

import jakarta.persistence.*;
import lombok.*;
import org.example.feature.appointment.model.Appointment;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_id", nullable = false, unique = true)
    private Appointment appointment;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "payment_method", nullable = false, length = 30)
    private String paymentMethod; // 'cash', 'bank_transfer', 'momo', 'vnpay', 'credit_card'

    @Column(name = "payment_status", length = 20)
    @Builder.Default
    private String paymentStatus = "unpaid"; // 'unpaid', 'paid', 'refunded', 'failed'

    @Column(name = "transaction_code", length = 100)
    private String transactionCode;

    @Column(name = "paid_at")
    private Instant paidAt;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
