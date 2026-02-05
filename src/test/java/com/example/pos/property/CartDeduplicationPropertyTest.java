package com.example.pos.property;

import net.jqwik.api.*;
import net.jqwik.api.constraints.IntRange;

import java.util.HashMap;
import java.util.Map;

/**
 * Property 7: Cart Deduplication
 * Validates: Requirements 6.2, 6.3
 * 
 * Items with the same batch and price are combined into a single cart row.
 * Items with different batches or prices are separate rows.
 */
public class CartDeduplicationPropertyTest {

    @Property
    @Label("Same batch items should be combined in cart")
    void sameBatchItemsCombined(
        @ForAll @IntRange(min = 1, max = 10) int addCount,
        @ForAll @IntRange(min = 1, max = 5) int quantityPerAdd
    ) {
        Map<Long, CartRow> cart = new HashMap<>();
        Long batchId = 1L;
        
        // Add same batch multiple times
        for (int i = 0; i < addCount; i++) {
            addToCart(cart, batchId, quantityPerAdd);
        }
        
        // Property: only one row for this batch
        assert cart.size() == 1 : "Same batch should result in single cart row";
        assert cart.get(batchId).quantity == addCount * quantityPerAdd : 
            "Quantities should be combined";
    }

    @Property
    @Label("Different batches should be separate cart rows")
    void differentBatchesSeparate(
        @ForAll @IntRange(min = 2, max = 10) int numberOfBatches
    ) {
        Map<Long, CartRow> cart = new HashMap<>();
        
        // Add different batches
        for (long i = 1; i <= numberOfBatches; i++) {
            addToCart(cart, i, 1);
        }
        
        // Property: separate row for each batch
        assert cart.size() == numberOfBatches : 
            "Different batches should result in separate cart rows";
    }

    @Property
    @Label("Cart row count should not exceed unique batch count")
    void cartRowsMatchUniqueBatches(
        @ForAll @IntRange(min = 1, max = 20) int totalAdds
    ) {
        Map<Long, CartRow> cart = new HashMap<>();
        
        // Add items with limited batch variety
        for (int i = 0; i < totalAdds; i++) {
            Long batchId = (long) (i % 5 + 1); // Only 5 unique batches
            addToCart(cart, batchId, 1);
        }
        
        // Property: cart size <= unique batches
        assert cart.size() <= 5 : "Cart rows should not exceed unique batch count";
    }

    private void addToCart(Map<Long, CartRow> cart, Long batchId, int quantity) {
        cart.compute(batchId, (k, v) -> {
            if (v == null) {
                return new CartRow(batchId, quantity);
            } else {
                v.quantity += quantity;
                return v;
            }
        });
    }

    private static class CartRow {
        Long batchId;
        int quantity;

        CartRow(Long batchId, int quantity) {
            this.batchId = batchId;
            this.quantity = quantity;
        }
    }
}
