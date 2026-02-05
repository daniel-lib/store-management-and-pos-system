package com.example.pos.service;

import com.example.pos.dto.StoreConfigDTO;
import com.example.pos.dto.StoreInitializationRequest;
import com.example.pos.entity.StoreConfig;
import com.example.pos.repository.StoreConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConfigurationService {
    private final StoreConfigRepository storeConfigRepository;

    @Transactional
    public StoreConfigDTO initializeStore(StoreInitializationRequest request) {
        log.info("Initializing store with name: {}", request.getStoreName());
        
        StoreConfig config = new StoreConfig();
        config.setStoreName(request.getStoreName());
        config.setWindowTitle(request.getWindowTitle());
        config.setLogoBlob(request.getLogoBlob());
        config.setCurrency(request.getCurrency());
        config.setSetupCompleted(true);
        
        StoreConfig saved = storeConfigRepository.save(config);
        log.info("Store initialized successfully with ID: {}", saved.getId());
        
        return toDTO(saved);
    }

    @Transactional(readOnly = true)
    public StoreConfigDTO getStoreConfig() {
        log.debug("Fetching store configuration");
        List<StoreConfig> configs = storeConfigRepository.findAll();
        
        if (configs.isEmpty()) {
            log.warn("No store configuration found");
            return null;
        }
        
        return toDTO(configs.get(0));
    }

    @Transactional
    public StoreConfigDTO updateStoreConfig(Long id, StoreInitializationRequest request) {
        log.info("Updating store configuration with ID: {}", id);
        
        StoreConfig config = storeConfigRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Store configuration not found"));
        
        config.setStoreName(request.getStoreName());
        config.setWindowTitle(request.getWindowTitle());
        if (request.getLogoBlob() != null) {
            config.setLogoBlob(request.getLogoBlob());
        }
        config.setCurrency(request.getCurrency());
        
        StoreConfig updated = storeConfigRepository.save(config);
        log.info("Store configuration updated successfully");
        
        return toDTO(updated);
    }

    @Transactional(readOnly = true)
    public boolean isSetupCompleted() {
        List<StoreConfig> configs = storeConfigRepository.findAll();
        boolean completed = !configs.isEmpty() && configs.get(0).isSetupCompleted();
        log.debug("Setup completed status: {}", completed);
        return completed;
    }

    private StoreConfigDTO toDTO(StoreConfig config) {
        StoreConfigDTO dto = new StoreConfigDTO();
        dto.setId(config.getId());
        dto.setStoreName(config.getStoreName());
        dto.setWindowTitle(config.getWindowTitle());
        dto.setLogoBlob(config.getLogoBlob());
        dto.setSetupCompleted(config.isSetupCompleted());
        dto.setCurrency(config.getCurrency());
        return dto;
    }
}
