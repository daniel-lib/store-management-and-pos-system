package com.example.pos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockBatchRequest {
    private String batchIdentifier;
    private double purchasePrice;
    private double sellingPrice;
    private int quantity;
    private LocalDate arrivalDate;
}
