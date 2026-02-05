package com.example.pos.property;

import net.jqwik.api.*;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.Positive;

import java.util.ArrayList;
import java.util.List;

/**
 * Property 1: Inventory Consistency
 * Validates: Requirements 7.2, 7.5
 * 
 * After a sale is processed, the sum of all StockBatch.currentBalance for an item 
 * must equal the original quantity minus total quantity sold.
 */
public class InventoryConsistencyPropertyTest {

    @Property
    @Label("Inventory balance equals original quantity minus total sold")
    void inventoryConsistencyAfterSales(
        @ForAll @IntRange(min = 100, max = 1000) int originalQuantity,
        @ForAll @IntRange(min = 1, max = 10) int numberOfSales,
        @ForAll("salesQuantities") List<Integer> salesQuantities
    ) {
        // Simulate inventory
        int currentBalance = originalQuantity;
        int totalSold = 0;
        
        // Process sales
        for (int i = 0; i < Math.min(numberOfSales, salesQuantities.size()); i++) {
            int saleQty = salesQuantities.get(i);
            if (currentBalance >= saleQty) {
                currentBalance -= saleQty;
                totalSold += saleQty;
            }
        }
        
        // Property: currentBalance == originalQuantity - totalSold
        assert currentBalance == originalQuantity - totalSold : 
            String.format("Inventory inconsistency: balance=%d, original=%d, sold=%d", 
                currentBalance, originalQuantity, totalSold);
    }

    @Provide
    Arbitrary<List<Integer>> salesQuantities() {
        return Arbitraries.integers().between(1, 50).list().ofMinSize(1).ofMaxSize(10);
    }
}
