package com.example.pos.repository;

import com.example.pos.entity.StockBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockBatchRepository extends JpaRepository<StockBatch, Long> {
    List<StockBatch> findByItemId(Long itemId);

    Optional<StockBatch> findByItemIdAndBatchIdentifier(Long itemId, String batchIdentifier);

    @Query("SELECT b FROM StockBatch b WHERE b.item.id = :itemId AND b.currentBalance > 0 AND b.archived = false")
    List<StockBatch> findAvailableBatches(@Param("itemId") Long itemId);

    @Query("SELECT b FROM StockBatch b WHERE b.item.id = :itemId AND b.archived = false")
    List<StockBatch> findNonArchivedBatches(@Param("itemId") Long itemId);

    boolean existsByItemIdAndBatchIdentifier(Long itemId, String batchIdentifier);
}
