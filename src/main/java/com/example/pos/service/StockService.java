package com.example.pos.service;

import com.example.pos.dto.InventoryReportDTO;
import com.example.pos.dto.StockBatchDTO;
import com.example.pos.dto.StockBatchRequest;
import com.example.pos.entity.Item;
import com.example.pos.entity.StockBatch;
import com.example.pos.repository.ItemRepository;
import com.example.pos.repository.StockBatchRepository;
import com.example.pos.util.SecurityContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class StockService {
    private final StockBatchRepository stockBatchRepository;
    private final ItemRepository itemRepository;

    @Transactional
    public StockBatchDTO addBatch(Long itemId, StockBatchRequest request) {
        log.info("Adding batch for item ID: {}", itemId);
        
        // Authorization check
        if (!SecurityContext.hasPrivilege("ITEM_RESTOCK")) {
            throw new RuntimeException("You do not have permission to restock items");
        }
        
        Item item = itemRepository.findById(itemId)
            .orElseThrow(() -> new RuntimeException("Item not found"));
        
        // Check for unique batch identifier
        if (stockBatchRepository.existsByItemIdAndBatchIdentifier(itemId, request.getBatchIdentifier())) {
            throw new RuntimeException("Batch identifier already exists for this item");
        }
        
        StockBatch batch = new StockBatch();
        batch.setItem(item);
        batch.setBatchIdentifier(request.getBatchIdentifier());
        batch.setPurchasePrice(request.getPurchasePrice());
        batch.setSellingPrice(request.getSellingPrice());
        batch.setOriginalQuantity(request.getQuantity());
        batch.setCurrentBalance(request.getQuantity());
        batch.setArrivalDate(request.getArrivalDate());
        batch.setArchived(false);
        
        StockBatch saved = stockBatchRepository.save(batch);
        log.info("Batch added with ID: {}", saved.getId());
        
        return toDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<StockBatchDTO> getAvailableBatches(Long itemId) {
        log.debug("Fetching available batches for item ID: {}", itemId);
        return stockBatchRepository.findAvailableBatches(itemId).stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public StockBatchDTO getBatchById(Long batchId) {
        log.debug("Fetching batch by ID: {}", batchId);
        StockBatch batch = stockBatchRepository.findById(batchId)
            .orElseThrow(() -> new RuntimeException("Batch not found"));
        return toDTO(batch);
    }

    @Transactional
    public void deductFromBatch(Long batchId, int quantity) {
        log.info("Deducting {} units from batch ID: {}", quantity, batchId);
        
        StockBatch batch = stockBatchRepository.findById(batchId)
            .orElseThrow(() -> new RuntimeException("Batch not found"));
        
        if (batch.getCurrentBalance() < quantity) {
            throw new RuntimeException("Insufficient stock in batch");
        }
        
        batch.setCurrentBalance(batch.getCurrentBalance() - quantity);
        stockBatchRepository.save(batch);
        
        log.info("Batch balance updated. New balance: {}", batch.getCurrentBalance());
    }

    @Transactional(readOnly = true)
    public List<InventoryReportDTO> getInventoryReport(Long categoryId) {
        log.debug("Generating inventory report for category ID: {}", categoryId);
        
        List<Item> items = categoryId != null 
            ? itemRepository.findByCategoryId(categoryId)
            : itemRepository.findAll();
        
        return items.stream().map(item -> {
            List<StockBatch> batches = stockBatchRepository.findNonArchivedBatches(item.getId());
            
            int totalBatches = batches.size();
            int totalBalance = batches.stream().mapToInt(StockBatch::getCurrentBalance).sum();
            double totalValue = batches.stream()
                .mapToDouble(b -> b.getCurrentBalance() * b.getSellingPrice())
                .sum();
            
            return new InventoryReportDTO(
                item.getId(),
                item.getName(),
                item.getCategory().getName(),
                totalBatches,
                totalBalance,
                totalValue
            );
        }).collect(Collectors.toList());
    }

    @Transactional
    public void archiveBatch(Long batchId) {
        log.info("Archiving batch ID: {}", batchId);
        
        StockBatch batch = stockBatchRepository.findById(batchId)
            .orElseThrow(() -> new RuntimeException("Batch not found"));
        
        batch.setArchived(true);
        stockBatchRepository.save(batch);
        
        log.info("Batch archived successfully");
    }

    private StockBatchDTO toDTO(StockBatch batch) {
        StockBatchDTO dto = new StockBatchDTO();
        dto.setId(batch.getId());
        dto.setItemId(batch.getItem().getId());
        dto.setBatchIdentifier(batch.getBatchIdentifier());
        dto.setPurchasePrice(batch.getPurchasePrice());
        dto.setSellingPrice(batch.getSellingPrice());
        dto.setOriginalQuantity(batch.getOriginalQuantity());
        dto.setCurrentBalance(batch.getCurrentBalance());
        dto.setArrivalDate(batch.getArrivalDate());
        dto.setArchived(batch.isArchived());
        return dto;
    }
}
