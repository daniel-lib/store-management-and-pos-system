package com.example.pos.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "store_config")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StoreConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String storeName;

    private String windowTitle;

    @Column(name = "logo_blob", columnDefinition = "BLOB")
    private byte[] logoBlob;

    @Column(nullable = false)
    private boolean isSetupCompleted = false;

    private String currency;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
