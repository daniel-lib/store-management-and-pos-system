package com.example.pos.service;

import com.example.pos.dto.ItemDTO;
import com.example.pos.dto.ItemRegistrationRequest;
import com.example.pos.entity.Item;
import com.example.pos.entity.SubCategory;
import com.example.pos.repository.ItemRepository;
import com.example.pos.repository.SubCategoryRepository;
import com.example.pos.util.SecurityContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ItemService {
    private final ItemRepository itemRepository;
    private final SubCategoryRepository subCategoryRepository;

    @Transactional
    public ItemDTO registerItem(ItemRegistrationRequest request) {
        log.info("Registering item: {}", request.getName());
        
        // Authorization check
        if (!SecurityContext.hasPrivilege("ITEM_REGISTER")) {
            throw new RuntimeException("You do not have permission to register items");
        }
        
        SubCategory category = subCategoryRepository.findById(request.getCategoryId())
            .orElseThrow(() -> new RuntimeException("Category not found"));
        
        // Check for duplicate
        if (itemRepository.existsByNameAndCategoryId(request.getName(), request.getCategoryId())) {
            throw new RuntimeException("Item already exists in this category");
        }
        
        Item item = new Item();
        item.setName(request.getName());
        item.setBarcode(request.getBarcode());
        item.setQrCode(request.getQrCode());
        item.setCategory(category);
        item.setDescription(request.getDescription());
        
        Item saved = itemRepository.save(item);
        log.info("Item registered with ID: {}", saved.getId());
        
        return toDTO(saved);
    }

    @Transactional(readOnly = true)
    public ItemDTO findByBarcode(String barcode) {
        log.debug("Finding item by barcode: {}", barcode);
        return itemRepository.findByBarcode(barcode)
            .map(this::toDTO)
            .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<ItemDTO> searchByName(String name) {
        log.debug("Searching items by name: {}", name);
        return itemRepository.findByNameContainingIgnoreCase(name).stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public boolean existsByNameAndCategory(String name, Long categoryId) {
        return itemRepository.existsByNameAndCategoryId(name, categoryId);
    }

    @Transactional(readOnly = true)
    public List<ItemDTO> getAllItems() {
        log.debug("Fetching all items");
        return itemRepository.findAll().stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    private ItemDTO toDTO(Item item) {
        ItemDTO dto = new ItemDTO();
        dto.setId(item.getId());
        dto.setName(item.getName());
        dto.setBarcode(item.getBarcode());
        dto.setQrCode(item.getQrCode());
        dto.setCategoryId(item.getCategory().getId());
        dto.setCategoryName(item.getCategory().getName());
        dto.setDescription(item.getDescription());
        return dto;
    }
}
