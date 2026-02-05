package com.example.pos.service;

import com.example.pos.dto.ItemDTO;
import com.example.pos.dto.ItemRegistrationRequest;
import com.example.pos.entity.Item;
import com.example.pos.entity.SubCategory;
import com.example.pos.repository.ItemRepository;
import com.example.pos.repository.SubCategoryRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private SubCategoryRepository subCategoryRepository;

    @InjectMocks
    private ItemService itemService;

    private SubCategory testCategory;
    private Item testItem;

    @BeforeEach
    void setUp() {
        testCategory = new SubCategory();
        testCategory.setId(1L);
        testCategory.setName("Electronics");

        testItem = new Item();
        testItem.setId(1L);
        testItem.setName("Laptop");
        testItem.setBarcode("123456");
        testItem.setCategory(testCategory);
    }

    @Test
    void testFindByBarcode_Success() {
        when(itemRepository.findByBarcode("123456")).thenReturn(Optional.of(testItem));

        ItemDTO result = itemService.findByBarcode("123456");

        assertNotNull(result);
        assertEquals("Laptop", result.getName());
        assertEquals("123456", result.getBarcode());
        verify(itemRepository).findByBarcode("123456");
    }

    @Test
    void testFindByBarcode_NotFound() {
        when(itemRepository.findByBarcode("999999")).thenReturn(Optional.empty());

        ItemDTO result = itemService.findByBarcode("999999");

        assertNull(result);
        verify(itemRepository).findByBarcode("999999");
    }

    @Test
    void testSearchByName_Success() {
        when(itemRepository.findByNameContainingIgnoreCase("Laptop"))
            .thenReturn(Arrays.asList(testItem));

        List<ItemDTO> results = itemService.searchByName("Laptop");

        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals("Laptop", results.get(0).getName());
        verify(itemRepository).findByNameContainingIgnoreCase("Laptop");
    }

    @Test
    void testExistsByNameAndCategory_True() {
        when(itemRepository.existsByNameAndCategoryId("Laptop", 1L)).thenReturn(true);

        boolean exists = itemService.existsByNameAndCategory("Laptop", 1L);

        assertTrue(exists);
        verify(itemRepository).existsByNameAndCategoryId("Laptop", 1L);
    }

    @Test
    void testExistsByNameAndCategory_False() {
        when(itemRepository.existsByNameAndCategoryId("Phone", 1L)).thenReturn(false);

        boolean exists = itemService.existsByNameAndCategory("Phone", 1L);

        assertFalse(exists);
        verify(itemRepository).existsByNameAndCategoryId("Phone", 1L);
    }

    @Test
    void testGetAllItems_Success() {
        when(itemRepository.findAll()).thenReturn(Arrays.asList(testItem));

        List<ItemDTO> results = itemService.getAllItems();

        assertNotNull(results);
        assertEquals(1, results.size());
        verify(itemRepository).findAll();
    }
}
