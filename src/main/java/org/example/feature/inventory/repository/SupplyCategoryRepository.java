package org.example.feature.inventory.repository;

import org.example.feature.inventory.model.SupplyCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SupplyCategoryRepository extends JpaRepository<SupplyCategory, Integer> {
    boolean existsBySlug(String slug);
    List<SupplyCategory> findByIsActiveTrueOrderByNameAsc();
}
