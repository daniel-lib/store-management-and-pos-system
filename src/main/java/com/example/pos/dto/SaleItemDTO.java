package com.example.pos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaleItemDTO {
    private Long id;
    private Long itemId;
    private String itemName;
    private Long batchId;
    private String batchIdentifier;
    private int quantitySold;
    private double unitPriceAtSale;
    private double subtotal;
}
