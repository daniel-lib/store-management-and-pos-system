package com.example.pos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemRegistrationRequest {
    private String name;
    private String barcode;
    private String qrCode;
    private Long categoryId;
    private String description;
}
