package org.example.feature.appointment.model;

import jakarta.persistence.*;
import lombok.*;
import org.example.feature.doctorprofile.model.DoctorProfile;
import org.example.feature.doctorschedule.model.DoctorSchedule;
import org.example.feature.medicalservice.model.MedicalService;
import org.example.feature.patientProfiles.model.PatientProfile;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "appointments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "appointment_code", nullable = false, unique = true, length = 20)
    private String appointmentCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_profile_id", nullable = false)
    private PatientProfile patientProfile;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private DoctorProfile doctor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id", nullable = false)
    private DoctorSchedule schedule;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id")
    private MedicalService service;

    @Column(name = "appointment_date", nullable = false)
    private LocalDate appointmentDate;

    @Column(name = "queue_number")
    private Integer queueNumber;

    @Column(columnDefinition = "TEXT")
    private String symptoms;

    @Column(length = 20)
    @Builder.Default
    private String status = "pending"; // 'pending', 'confirmed', 'completed', 'cancelled', 'no_show'

    @Column(name = "cancellation_reason", columnDefinition = "TEXT")
    private String cancellationReason;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();
}
