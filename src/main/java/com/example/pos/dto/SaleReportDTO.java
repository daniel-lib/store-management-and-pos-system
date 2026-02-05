package com.example.pos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaleReportDTO {
    private Long saleId;
    private LocalDateTime saleDate;
    private String cashierName;
    private double totalAmount;
    private int itemCount;
    private String paymentMethod;
}
