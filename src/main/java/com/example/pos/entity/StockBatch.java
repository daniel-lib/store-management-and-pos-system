package com.example.pos.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_batch", uniqueConstraints = @UniqueConstraint(columnNames = {"item_id", "batch_identifier"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockBatch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @Column(nullable = false)
    private String batchIdentifier;

    @Column(nullable = false)
    private double purchasePrice;

    @Column(nullable = false)
    private double sellingPrice;

    @Column(nullable = false)
    private int originalQuantity;

    @Column(nullable = false)
    private int currentBalance;

    private LocalDate arrivalDate;

    @Column(nullable = false)
    private boolean archived = false;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
