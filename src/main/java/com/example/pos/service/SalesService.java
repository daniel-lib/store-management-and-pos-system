package com.example.pos.service;

import com.example.pos.dto.SaleCheckoutRequest;
import com.example.pos.dto.SaleItemDTO;
import com.example.pos.dto.SaleRecordDTO;
import com.example.pos.dto.SaleReportDTO;
import com.example.pos.entity.SaleItem;
import com.example.pos.entity.SaleRecord;
import com.example.pos.entity.StockBatch;
import com.example.pos.entity.User;
import com.example.pos.repository.SaleRecordRepository;
import com.example.pos.repository.StockBatchRepository;
import com.example.pos.repository.UserRepository;
import com.example.pos.util.SecurityContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SalesService {
    private final SaleRecordRepository saleRecordRepository;
    private final StockBatchRepository stockBatchRepository;
    private final UserRepository userRepository;
    private final StockService stockService;

    @Transactional
    public SaleRecordDTO processSale(SaleCheckoutRequest request) {
        log.info("Processing sale with {} items", request.getCartItems().size());
        
        // Authorization check
        if (!SecurityContext.hasPrivilege("PROCESS_SALE")) {
            throw new RuntimeException("You do not have permission to process sales");
        }
        
        User currentUser = SecurityContext.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("No user logged in");
        }
        
        // Validate all batches have sufficient stock
        for (SaleCheckoutRequest.CartItemRequest cartItem : request.getCartItems()) {
            StockBatch batch = stockBatchRepository.findById(cartItem.getBatchId())
                .orElseThrow(() -> new RuntimeException("Batch not found"));
            
            if (batch.getCurrentBalance() < cartItem.getQuantity()) {
                throw new RuntimeException("Insufficient stock for batch: " + batch.getBatchIdentifier());
            }
        }
        
        // Create sale record
        SaleRecord saleRecord = new SaleRecord();
        saleRecord.setUser(currentUser);
        saleRecord.setPaymentMethod(request.getPaymentMethod());
        saleRecord.setSaleItems(new ArrayList<>());
        
        double totalAmount = 0.0;
        
        // Process each cart item
        for (SaleCheckoutRequest.CartItemRequest cartItem : request.getCartItems()) {
            StockBatch batch = stockBatchRepository.findById(cartItem.getBatchId()).get();
            
            // Deduct from batch
            stockService.deductFromBatch(batch.getId(), cartItem.getQuantity());
            
            // Create sale item
            SaleItem saleItem = new SaleItem();
            saleItem.setSaleRecord(saleRecord);
            saleItem.setItem(batch.getItem());
            saleItem.setBatch(batch);
            saleItem.setQuantitySold(cartItem.getQuantity());
            saleItem.setUnitPriceAtSale(batch.getSellingPrice());
            
            saleRecord.getSaleItems().add(saleItem);
            totalAmount += batch.getSellingPrice() * cartItem.getQuantity();
        }
        
        saleRecord.setTotalAmount(totalAmount);
        
        SaleRecord saved = saleRecordRepository.save(saleRecord);
        log.info("Sale processed successfully with ID: {}", saved.getId());
        
        return toDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<SaleReportDTO> getSalesReport(LocalDate startDate, LocalDate endDate) {
        log.debug("Generating sales report from {} to {}", startDate, endDate);
        
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59);
        
        List<SaleRecord> sales = saleRecordRepository.findByDateRange(startDateTime, endDateTime);
        
        return sales.stream().map(sale -> new SaleReportDTO(
            sale.getId(),
            sale.getSaleDate(),
            sale.getUser().getUsername(),
            sale.getTotalAmount(),
            sale.getSaleItems().size(),
            sale.getPaymentMethod()
        )).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SaleRecordDTO getSaleById(Long saleId) {
        log.debug("Fetching sale by ID: {}", saleId);
        SaleRecord sale = saleRecordRepository.findById(saleId)
            .orElseThrow(() -> new RuntimeException("Sale not found"));
        return toDTO(sale);
    }

    @Transactional(readOnly = true)
    public byte[] generateReceipt(Long saleId) {
        log.info("Generating receipt for sale ID: {}", saleId);
        
        SaleRecord sale = saleRecordRepository.findById(saleId)
            .orElseThrow(() -> new RuntimeException("Sale not found"));
        
        // Simple text receipt (in production, use PDF library like iText)
        StringBuilder receipt = new StringBuilder();
        receipt.append("=== RECEIPT ===\n");
        receipt.append("Sale ID: ").append(sale.getId()).append("\n");
        receipt.append("Date: ").append(sale.getSaleDate()).append("\n");
        receipt.append("Cashier: ").append(sale.getUser().getUsername()).append("\n");
        receipt.append("\nItems:\n");
        
        for (SaleItem item : sale.getSaleItems()) {
            receipt.append(item.getItem().getName())
                .append(" x").append(item.getQuantitySold())
                .append(" @ ").append(item.getUnitPriceAtSale())
                .append(" = ").append(item.getQuantitySold() * item.getUnitPriceAtSale())
                .append("\n");
        }
        
        receipt.append("\nTotal: ").append(sale.getTotalAmount()).append("\n");
        receipt.append("Payment: ").append(sale.getPaymentMethod()).append("\n");
        receipt.append("===============\n");
        
        return receipt.toString().getBytes();
    }

    private SaleRecordDTO toDTO(SaleRecord sale) {
        SaleRecordDTO dto = new SaleRecordDTO();
        dto.setId(sale.getId());
        dto.setSaleDate(sale.getSaleDate());
        dto.setTotalAmount(sale.getTotalAmount());
        dto.setUserId(sale.getUser().getId());
        dto.setUsername(sale.getUser().getUsername());
        dto.setPaymentMethod(sale.getPaymentMethod());
        
        List<SaleItemDTO> itemDTOs = sale.getSaleItems().stream().map(item -> {
            SaleItemDTO itemDTO = new SaleItemDTO();
            itemDTO.setId(item.getId());
            itemDTO.setItemId(item.getItem().getId());
            itemDTO.setItemName(item.getItem().getName());
            itemDTO.setBatchId(item.getBatch().getId());
            itemDTO.setBatchIdentifier(item.getBatch().getBatchIdentifier());
            itemDTO.setQuantitySold(item.getQuantitySold());
            itemDTO.setUnitPriceAtSale(item.getUnitPriceAtSale());
            itemDTO.setSubtotal(item.getQuantitySold() * item.getUnitPriceAtSale());
            return itemDTO;
        }).collect(Collectors.toList());
        
        dto.setSaleItems(itemDTOs);
        return dto;
    }
}
