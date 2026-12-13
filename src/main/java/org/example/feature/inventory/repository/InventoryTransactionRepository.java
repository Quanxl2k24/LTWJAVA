package org.example.feature.inventory.repository;

import org.example.feature.inventory.model.InventoryTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {

    @EntityGraph(attributePaths = {"supply", "batch", "performedBy"})
    Page<InventoryTransaction> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
