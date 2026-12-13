package org.example.feature.inventory.repository;

import org.example.feature.inventory.model.SupplyBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SupplyBatchRepository extends JpaRepository<SupplyBatch, Long> {

    @Query("SELECT b FROM SupplyBatch b WHERE b.supply.id = :supplyId AND b.status = 'active' AND b.remainingQuantity > 0 " +
           "ORDER BY b.expirationDate ASC NULLS LAST, b.receivedAt ASC")
    List<SupplyBatch> findAvailableBatchesFefo(@Param("supplyId") Long supplyId);
}
