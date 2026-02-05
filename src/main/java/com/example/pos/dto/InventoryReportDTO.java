package com.example.pos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryReportDTO {
    private Long itemId;
    private String itemName;
    private String categoryName;
    private int totalBatches;
    private int totalBalance;
    private double totalValue;
}
