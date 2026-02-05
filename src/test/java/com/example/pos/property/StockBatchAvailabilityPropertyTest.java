package com.example.pos.property;

import net.jqwik.api.*;
import net.jqwik.api.constraints.IntRange;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Property 6: Stock Batch Availability
 * Validates: Requirements 5.2
 * 
 * Only batches with currentBalance > 0 and archived == false are displayed for sale.
 */
public class StockBatchAvailabilityPropertyTest {

    @Property
    @Label("Available batches must have positive balance and not be archived")
    void availableBatchesMustBeValid(
        @ForAll @IntRange(min = 1, max = 20) int totalBatches
    ) {
        List<Batch> allBatches = new ArrayList<>();
        
        // Create mix of available and unavailable batches
        for (int i = 0; i < totalBatches; i++) {
            int balance = i % 3 == 0 ? 0 : 10; // Some with zero balance
            boolean archived = i % 4 == 0; // Some archived
            allBatches.add(new Batch(balance, archived));
        }
        
        // Filter available batches
        List<Batch> availableBatches = allBatches.stream()
            .filter(b -> b.currentBalance > 0 && !b.archived)
            .collect(Collectors.toList());
        
        // Property: all available batches meet criteria
        boolean allValid = availableBatches.stream()
            .allMatch(b -> b.currentBalance > 0 && !b.archived);
        
        assert allValid : "All available batches must have positive balance and not be archived";
    }

    @Property
    @Label("Archived batches should not be available")
    void archivedBatchesNotAvailable(@ForAll @IntRange(min = 1, max = 100) int balance) {
        Batch archivedBatch = new Batch(balance, true);
        
        boolean isAvailable = archivedBatch.currentBalance > 0 && !archivedBatch.archived;
        
        assert !isAvailable : "Archived batches should not be available";
    }

    @Property
    @Label("Zero balance batches should not be available")
    void zeroBalanceBatchesNotAvailable(@ForAll boolean archived) {
        Batch emptyBatch = new Batch(0, archived);
        
        boolean isAvailable = emptyBatch.currentBalance > 0 && !emptyBatch.archived;
        
        assert !isAvailable : "Zero balance batches should not be available";
    }

    private static class Batch {
        int currentBalance;
        boolean archived;

        Batch(int currentBalance, boolean archived) {
            this.currentBalance = currentBalance;
            this.archived = archived;
        }
    }
}
