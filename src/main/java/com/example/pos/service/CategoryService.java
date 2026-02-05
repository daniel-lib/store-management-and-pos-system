package com.example.pos.service;

import com.example.pos.dto.SubCategoryDTO;
import com.example.pos.dto.TopLevelCategoryDTO;
import com.example.pos.entity.SubCategory;
import com.example.pos.entity.TopLevelCategory;
import com.example.pos.repository.SubCategoryRepository;
import com.example.pos.repository.TopLevelCategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryService {
    private final TopLevelCategoryRepository topLevelCategoryRepository;
    private final SubCategoryRepository subCategoryRepository;

    @Transactional
    public TopLevelCategoryDTO createTopLevelCategory(String name) {
        log.info("Creating top-level category: {}", name);
        
        if (topLevelCategoryRepository.existsByName(name)) {
            throw new RuntimeException("Top-level category already exists: " + name);
        }
        
        TopLevelCategory category = new TopLevelCategory();
        category.setName(name);
        
        TopLevelCategory saved = topLevelCategoryRepository.save(category);
        log.info("Top-level category created with ID: {}", saved.getId());
        
        return toTopLevelDTO(saved);
    }

    @Transactional
    public SubCategoryDTO createSubCategory(String name, Long topLevelId) {
        log.info("Creating sub-category: {} under top-level ID: {}", name, topLevelId);
        
        TopLevelCategory topLevel = topLevelCategoryRepository.findById(topLevelId)
            .orElseThrow(() -> new RuntimeException("Top-level category not found"));
        
        if (subCategoryRepository.existsByNameAndTopLevelCategoryId(name, topLevelId)) {
            throw new RuntimeException("Sub-category already exists: " + name);
        }
        
        SubCategory subCategory = new SubCategory();
        subCategory.setName(name);
        subCategory.setTopLevelCategory(topLevel);
        
        SubCategory saved = subCategoryRepository.save(subCategory);
        log.info("Sub-category created with ID: {}", saved.getId());
        
        return toSubCategoryDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<TopLevelCategoryDTO> getAllTopLevelCategories() {
        log.debug("Fetching all top-level categories");
        return topLevelCategoryRepository.findAll().stream()
            .map(this::toTopLevelDTO)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SubCategoryDTO> getSubCategories(Long topLevelId) {
        log.debug("Fetching sub-categories for top-level ID: {}", topLevelId);
        return subCategoryRepository.findByTopLevelCategoryId(topLevelId).stream()
            .map(this::toSubCategoryDTO)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SubCategoryDTO getCategoryById(Long categoryId) {
        log.debug("Fetching category by ID: {}", categoryId);
        SubCategory category = subCategoryRepository.findById(categoryId)
            .orElseThrow(() -> new RuntimeException("Category not found"));
        return toSubCategoryDTO(category);
    }

    private TopLevelCategoryDTO toTopLevelDTO(TopLevelCategory category) {
        return new TopLevelCategoryDTO(category.getId(), category.getName());
    }

    private SubCategoryDTO toSubCategoryDTO(SubCategory category) {
        return new SubCategoryDTO(
            category.getId(),
            category.getName(),
            category.getTopLevelCategory().getId()
        );
    }
}
