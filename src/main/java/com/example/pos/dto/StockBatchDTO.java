package com.example.pos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockBatchDTO {
    private Long id;
    private Long itemId;
    private String batchIdentifier;
    private double purchasePrice;
    private double sellingPrice;
    private int originalQuantity;
    private int currentBalance;
    private LocalDate arrivalDate;
    private boolean archived;
}
