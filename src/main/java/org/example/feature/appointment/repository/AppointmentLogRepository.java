package org.example.feature.appointment.repository;

import org.example.feature.appointment.model.AppointmentLog;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppointmentLogRepository extends JpaRepository<AppointmentLog, Long> {

    @EntityGraph(attributePaths = {"changedBy"})
    List<AppointmentLog> findByAppointmentIdOrderByCreatedAtAsc(Long appointmentId);
}
