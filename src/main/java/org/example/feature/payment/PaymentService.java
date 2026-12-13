package org.example.feature.payment;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.common.exception.AppException;
import org.example.common.exception.ErrorCode;
import org.example.feature.appointment.model.Appointment;
import org.example.feature.appointment.repository.AppointmentRepository;
import org.example.feature.payment.dto.ConfirmPaymentRequest;
import org.example.feature.payment.dto.CreatePaymentRequest;
import org.example.feature.payment.dto.PaymentResponse;
import org.example.feature.payment.model.Payment;
import org.example.feature.payment.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final AppointmentRepository appointmentRepository;

    @Transactional
    public PaymentResponse createPayment(CreatePaymentRequest request) {
        if (paymentRepository.existsByAppointmentId(request.getAppointmentId())) {
            throw new AppException(ErrorCode.PAYMENT_ALREADY_EXISTS);
        }

        Appointment appointment = appointmentRepository.findWithDetailsById(request.getAppointmentId())
                .orElseThrow(() -> new AppException(ErrorCode.APPOINTMENT_NOT_FOUND));

        BigDecimal amount = appointment.getService() != null
                ? appointment.getService().getPrice()
                : appointment.getDoctor().getConsultationFee();

        Payment payment = Payment.builder()
                .appointment(appointment)
                .amount(amount != null ? amount : BigDecimal.ZERO)
                .paymentMethod(request.getPaymentMethod())
                .paymentStatus("unpaid")
                .build();

        Payment saved = paymentRepository.save(payment);
        log.info("Đã tạo giao dịch thanh toán ID={} cho lịch hẹn {}", saved.getId(), appointment.getAppointmentCode());
        return mapToResponse(saved);
    }

    @Transactional
    public PaymentResponse confirmPayment(Long id, ConfirmPaymentRequest request) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PAYMENT_NOT_FOUND));

        if (!"unpaid".equalsIgnoreCase(payment.getPaymentStatus())) {
            throw new AppException(ErrorCode.INVALID_PAYMENT_STATUS, "Chỉ có thể xác nhận thanh toán cho giao dịch đang ở trạng thái unpaid");
        }

        payment.setPaymentStatus("paid");
        payment.setPaidAt(Instant.now());
        if (request != null && request.getTransactionCode() != null) {
            payment.setTransactionCode(request.getTransactionCode().trim());
        }

        Appointment appointment = payment.getAppointment();
        if ("pending".equalsIgnoreCase(appointment.getStatus())) {
            appointment.setStatus("confirmed");
            appointmentRepository.save(appointment);
        }

        return mapToResponse(paymentRepository.save(payment));
    }

    @Transactional
    public PaymentResponse refundPayment(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PAYMENT_NOT_FOUND));

        if (!"paid".equalsIgnoreCase(payment.getPaymentStatus())) {
            throw new AppException(ErrorCode.INVALID_PAYMENT_STATUS, "Chỉ có thể hoàn tiền cho giao dịch đã thanh toán (paid)");
        }

        payment.setPaymentStatus("refunded");
        return mapToResponse(paymentRepository.save(payment));
    }

    public PaymentResponse getByAppointmentId(Long appointmentId) {
        Payment payment = paymentRepository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new AppException(ErrorCode.PAYMENT_NOT_FOUND, "Chưa có giao dịch thanh toán cho lịch hẹn ID: " + appointmentId));
        return mapToResponse(payment);
    }

    private PaymentResponse mapToResponse(Payment p) {
        return PaymentResponse.builder()
                .id(p.getId())
                .appointmentId(p.getAppointment().getId())
                .appointmentCode(p.getAppointment().getAppointmentCode())
                .amount(p.getAmount())
                .paymentMethod(p.getPaymentMethod())
                .paymentStatus(p.getPaymentStatus())
                .transactionCode(p.getTransactionCode())
                .paidAt(p.getPaidAt())
                .createdAt(p.getCreatedAt())
                .build();
    }
}
