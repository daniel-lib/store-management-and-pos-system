package com.example.pos.repository;

import com.example.pos.entity.SaleRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SaleRecordRepository extends JpaRepository<SaleRecord, Long> {
    List<SaleRecord> findByUserId(Long userId);

    @Query("SELECT s FROM SaleRecord s WHERE s.saleDate BETWEEN :startDate AND :endDate")
    List<SaleRecord> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT s FROM SaleRecord s WHERE s.user.id = :userId AND s.saleDate BETWEEN :startDate AND :endDate")
    List<SaleRecord> findByUserAndDateRange(@Param("userId") Long userId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
