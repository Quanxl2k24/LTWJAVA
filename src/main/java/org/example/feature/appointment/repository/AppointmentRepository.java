package org.example.feature.appointment.repository;

import org.example.feature.appointment.model.Appointment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    @EntityGraph(attributePaths = {"patientProfile", "patientProfile.user", "doctor", "doctor.user", "doctor.specialty", "schedule", "schedule.room", "schedule.slot", "service"})
    Optional<Appointment> findWithDetailsById(Long id);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.schedule.id = :scheduleId AND a.status <> 'cancelled'")
    long countActiveByScheduleId(@Param("scheduleId") Long scheduleId);

    @Query("SELECT COALESCE(MAX(a.queueNumber), 0) FROM Appointment a WHERE a.doctor.id = :doctorId AND a.appointmentDate = :date")
    Integer findMaxQueueNumberByDoctorAndDate(@Param("doctorId") Long doctorId, @Param("date") LocalDate date);

    @EntityGraph(attributePaths = {"patientProfile", "doctor", "doctor.user", "schedule", "schedule.slot", "service"})
    @Query("SELECT a FROM Appointment a WHERE a.patientProfile.user.id = :userId ORDER BY a.createdAt DESC")
    Page<Appointment> findByPatientUserId(@Param("userId") Long userId, Pageable pageable);

    @EntityGraph(attributePaths = {"patientProfile", "doctor", "doctor.user", "schedule", "schedule.slot", "service"})
    @Query("SELECT a FROM Appointment a WHERE a.doctor.user.id = :userId " +
           "AND (:date IS NULL OR a.appointmentDate = :date) " +
           "AND (:status IS NULL OR :status = '' OR a.status = :status) " +
           "ORDER BY a.appointmentDate DESC, a.queueNumber ASC")
    Page<Appointment> findByDoctorUserId(
            @Param("userId") Long userId,
            @Param("date") LocalDate date,
            @Param("status") String status,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"patientProfile", "doctor", "doctor.user", "schedule", "schedule.slot", "service"})
    @Query("SELECT a FROM Appointment a WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR LOWER(a.appointmentCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(a.patientProfile.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:doctorId IS NULL OR a.doctor.id = :doctorId) AND " +
           "(:date IS NULL OR a.appointmentDate = :date) AND " +
           "(:status IS NULL OR :status = '' OR a.status = :status) " +
           "ORDER BY a.createdAt DESC")
    Page<Appointment> searchAppointments(
            @Param("keyword") String keyword,
            @Param("doctorId") Long doctorId,
            @Param("date") LocalDate date,
            @Param("status") String status,
            Pageable pageable
    );
}
