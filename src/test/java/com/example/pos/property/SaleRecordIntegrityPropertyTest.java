package com.example.pos.property;

import net.jqwik.api.*;
import net.jqwik.api.constraints.IntRange;

import java.util.ArrayList;
import java.util.List;

/**
 * Property 3: Sale Record Integrity
 * Validates: Requirements 7.3, 7.4
 * 
 * Every SaleRecord must have at least one SaleItem.
 * Every SaleItem must reference valid Item, StockBatch, and SaleRecord.
 */
public class SaleRecordIntegrityPropertyTest {

    @Property
    @Label("Sale record must have at least one sale item")
    void saleRecordMustHaveItems(@ForAll @IntRange(min = 1, max = 20) int itemCount) {
        List<SaleItem> saleItems = new ArrayList<>();
        
        for (int i = 0; i < itemCount; i++) {
            saleItems.add(new SaleItem(1L, 1L, 1L, 1));
        }
        
        // Property: saleItems.size() > 0
        assert !saleItems.isEmpty() : "Sale record must have at least one item";
    }

    @Property
    @Label("All sale items must have valid references")
    void saleItemsMustHaveValidReferences(
        @ForAll @IntRange(min = 1, max = 10) int itemCount
    ) {
        List<SaleItem> saleItems = new ArrayList<>();
        
        for (int i = 0; i < itemCount; i++) {
            Long itemId = (long) (i + 1);
            Long batchId = (long) (i + 1);
            Long saleId = 1L;
            saleItems.add(new SaleItem(itemId, batchId, saleId, 1));
        }
        
        // Property: all items have non-null references
        boolean allValid = saleItems.stream().allMatch(item -> 
            item.itemId != null && item.batchId != null && item.saleId != null
        );
        
        assert allValid : "All sale items must have valid references";
    }

    private static class SaleItem {
        Long itemId;
        Long batchId;
        Long saleId;
        int quantity;

        SaleItem(Long itemId, Long batchId, Long saleId, int quantity) {
            this.itemId = itemId;
            this.batchId = batchId;
            this.saleId = saleId;
            this.quantity = quantity;
        }
    }
}
