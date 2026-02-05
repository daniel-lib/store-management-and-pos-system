package com.example.pos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaleRecordDTO {
    private Long id;
    private LocalDateTime saleDate;
    private double totalAmount;
    private Long userId;
    private String username;
    private String paymentMethod;
    private List<SaleItemDTO> saleItems;
}
