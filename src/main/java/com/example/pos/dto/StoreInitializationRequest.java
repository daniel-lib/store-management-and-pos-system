package com.example.pos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StoreInitializationRequest {
    private String storeName;
    private String windowTitle;
    private byte[] logoBlob;
    private String currency;
}
