package com.example.pos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StoreConfigDTO {
    private Long id;
    private String storeName;
    private String windowTitle;
    private byte[] logoBlob;
    private boolean isSetupCompleted;
    private String currency;
}
