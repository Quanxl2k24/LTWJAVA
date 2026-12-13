package org.example.feature.doctorschedule.model;

import jakarta.persistence.*;
import lombok.*;
import org.example.feature.doctorprofile.model.DoctorProfile;
import org.example.feature.room.model.ExaminationRoom;
import org.example.feature.timeslot.model.TimeSlot;

import java.time.LocalDate;

@Entity
@Table(name = "doctor_schedules", uniqueConstraints = {
        @UniqueConstraint(name = "uq_doctor_schedule", columnNames = {"doctor_id", "work_date", "slot_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoctorSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private DoctorProfile doctor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id")
    private ExaminationRoom room;

    @Column(name = "work_date", nullable = false)
    private LocalDate workDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "slot_id", nullable = false)
    private TimeSlot slot;

    @Column(name = "max_patients")
    @Builder.Default
    private Integer maxPatients = 1;

    @Column(length = 20)
    @Builder.Default
    private String status = "available"; // 'available', 'booked', 'off'
}
