package org.example.feature.inventory.repository;

import org.example.feature.inventory.model.MedicalSupply;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicalSupplyRepository extends JpaRepository<MedicalSupply, Long> {

    boolean existsBySku(String sku);

    @EntityGraph(attributePaths = {"category"})
    @Query("SELECT m FROM MedicalSupply m WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR LOWER(m.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(m.sku) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:categoryId IS NULL OR m.category.id = :categoryId)")
    Page<MedicalSupply> searchSupplies(@Param("keyword") String keyword, @Param("categoryId") Integer categoryId, Pageable pageable);

    @Query("SELECT m FROM MedicalSupply m WHERE m.isActive = true AND m.totalQuantity <= m.minStockLevel ORDER BY m.totalQuantity ASC")
    List<MedicalSupply> findLowStockSupplies();
}
