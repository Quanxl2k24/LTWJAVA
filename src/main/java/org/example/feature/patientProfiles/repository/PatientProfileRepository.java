package org.example.feature.patientProfiles.repository;

import org.example.feature.patientProfiles.model.PatientProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PatientProfileRepository extends JpaRepository<PatientProfile, Long> {

    List<PatientProfile> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Query("SELECT p FROM PatientProfile p WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           " LOWER(p.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           " p.phone LIKE CONCAT('%', :keyword, '%') OR " +
           " p.identityCard LIKE CONCAT('%', :keyword, '%'))")
    Page<PatientProfile> searchProfiles(@Param("keyword") String keyword, Pageable pageable);
}
