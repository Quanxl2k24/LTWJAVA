package org.example.feature.doctorschedule.repository;

import jakarta.persistence.LockModeType;
import org.example.feature.doctorschedule.model.DoctorSchedule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface DoctorScheduleRepository extends JpaRepository<DoctorSchedule, Long> {

    boolean existsByDoctorIdAndWorkDateAndSlotId(Long doctorId, LocalDate workDate, Integer slotId);

    @EntityGraph(attributePaths = {"doctor", "doctor.user", "doctor.specialty", "room", "slot"})
    Optional<DoctorSchedule> findWithDetailsById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ds FROM DoctorSchedule ds WHERE ds.id = :id")
    Optional<DoctorSchedule> findByIdForUpdate(@Param("id") Long id);

    @EntityGraph(attributePaths = {"doctor", "doctor.user", "doctor.specialty", "room", "slot"})
    @Query("SELECT ds FROM DoctorSchedule ds " +
           "WHERE (:doctorId IS NULL OR ds.doctor.id = :doctorId) " +
           "AND (:specialtyId IS NULL OR ds.doctor.specialty.id = :specialtyId) " +
           "AND (:workDate IS NULL OR ds.workDate = :workDate) " +
           "AND (:status IS NULL OR :status = '' OR ds.status = :status)")
    Page<DoctorSchedule> searchSchedules(
            @Param("doctorId") Long doctorId,
            @Param("specialtyId") Integer specialtyId,
            @Param("workDate") LocalDate workDate,
            @Param("status") String status,
            Pageable pageable
    );
}
