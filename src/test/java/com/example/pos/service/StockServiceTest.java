package com.example.pos.service;

import com.example.pos.dto.StockBatchDTO;
import com.example.pos.entity.Item;
import com.example.pos.entity.StockBatch;
import com.example.pos.repository.ItemRepository;
import com.example.pos.repository.StockBatchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StockServiceTest {

    @Mock
    private StockBatchRepository stockBatchRepository;

    @Mock
    private ItemRepository itemRepository;

    @InjectMocks
    private StockService stockService;

    private Item testItem;
    private StockBatch testBatch;

    @BeforeEach
    void setUp() {
        testItem = new Item();
        testItem.setId(1L);
        testItem.setName("Laptop");

        testBatch = new StockBatch();
        testBatch.setId(1L);
        testBatch.setItem(testItem);
        testBatch.setBatchIdentifier("BATCH-001");
        testBatch.setOriginalQuantity(100);
        testBatch.setCurrentBalance(100);
        testBatch.setSellingPrice(999.99);
        testBatch.setArchived(false);
    }

    @Test
    void testGetAvailableBatches_Success() {
        when(stockBatchRepository.findAvailableBatches(1L))
            .thenReturn(Arrays.asList(testBatch));

        List<StockBatchDTO> results = stockService.getAvailableBatches(1L);

        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals("BATCH-001", results.get(0).getBatchIdentifier());
        verify(stockBatchRepository).findAvailableBatches(1L);
    }

    @Test
    void testGetBatchById_Success() {
        when(stockBatchRepository.findById(1L)).thenReturn(Optional.of(testBatch));

        StockBatchDTO result = stockService.getBatchById(1L);

        assertNotNull(result);
        assertEquals("BATCH-001", result.getBatchIdentifier());
        assertEquals(100, result.getCurrentBalance());
        verify(stockBatchRepository).findById(1L);
    }

    @Test
    void testGetBatchById_NotFound() {
        when(stockBatchRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> stockService.getBatchById(999L));
        verify(stockBatchRepository).findById(999L);
    }

    @Test
    void testDeductFromBatch_Success() {
        when(stockBatchRepository.findById(1L)).thenReturn(Optional.of(testBatch));
        when(stockBatchRepository.save(any(StockBatch.class))).thenReturn(testBatch);

        stockService.deductFromBatch(1L, 10);

        assertEquals(90, testBatch.getCurrentBalance());
        verify(stockBatchRepository).save(testBatch);
    }

    @Test
    void testDeductFromBatch_InsufficientStock() {
        when(stockBatchRepository.findById(1L)).thenReturn(Optional.of(testBatch));

        assertThrows(RuntimeException.class, () -> stockService.deductFromBatch(1L, 150));
        verify(stockBatchRepository, never()).save(any());
    }

    @Test
    void testArchiveBatch_Success() {
        when(stockBatchRepository.findById(1L)).thenReturn(Optional.of(testBatch));
        when(stockBatchRepository.save(any(StockBatch.class))).thenReturn(testBatch);

        stockService.archiveBatch(1L);

        assertTrue(testBatch.isArchived());
        verify(stockBatchRepository).save(testBatch);
    }
}
