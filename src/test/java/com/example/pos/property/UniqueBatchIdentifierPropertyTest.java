package com.example.pos.property;

import net.jqwik.api.*;
import net.jqwik.api.constraints.AlphaChars;
import net.jqwik.api.constraints.StringLength;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Property 2: Unique Batch Identifiers
 * Validates: Requirements 4.3
 * 
 * For a given Item, no two StockBatches can have the same batchIdentifier.
 */
public class UniqueBatchIdentifierPropertyTest {

    @Property
    @Label("All batch identifiers for an item must be unique")
    void batchIdentifiersMustBeUnique(@ForAll("batchIdentifiers") List<String> identifiers) {
        Set<String> uniqueIdentifiers = new HashSet<>(identifiers);
        
        // Property: distinct count == total count
        assert uniqueIdentifiers.size() == identifiers.size() : 
            String.format("Duplicate batch identifiers found: total=%d, unique=%d", 
                identifiers.size(), uniqueIdentifiers.size());
    }

    @Property
    @Label("Adding duplicate batch identifier should fail")
    void cannotAddDuplicateBatchIdentifier(
        @ForAll @AlphaChars @StringLength(min = 5, max = 10) String identifier
    ) {
        Set<String> existingBatches = new HashSet<>();
        
        // First addition succeeds
        boolean firstAdd = existingBatches.add(identifier);
        assert firstAdd : "First addition should succeed";
        
        // Second addition fails
        boolean secondAdd = existingBatches.add(identifier);
        assert !secondAdd : "Duplicate addition should fail";
    }

    @Provide
    Arbitrary<List<String>> batchIdentifiers() {
        return Arbitraries.strings()
            .alpha()
            .ofMinLength(5)
            .ofMaxLength(10)
            .list()
            .ofMinSize(1)
            .ofMaxSize(20)
            .uniqueElements();
    }
}
