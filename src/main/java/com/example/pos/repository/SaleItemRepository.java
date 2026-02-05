package com.example.pos.repository;

import com.example.pos.entity.SaleItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SaleItemRepository extends JpaRepository<SaleItem, Long> {
    List<SaleItem> findBySaleRecordId(Long saleRecordId);

    @Query("SELECT si FROM SaleItem si WHERE si.item.id = :itemId")
    List<SaleItem> findByItemId(@Param("itemId") Long itemId);

    @Query("SELECT si FROM SaleItem si WHERE si.batch.id = :batchId")
    List<SaleItem> findByBatchId(@Param("batchId") Long batchId);
}
