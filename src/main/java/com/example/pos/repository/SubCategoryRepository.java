package com.example.pos.repository;

import com.example.pos.entity.SubCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubCategoryRepository extends JpaRepository<SubCategory, Long> {
    List<SubCategory> findByTopLevelCategoryId(Long topLevelCategoryId);

    Optional<SubCategory> findByNameAndTopLevelCategoryId(String name, Long topLevelCategoryId);

    boolean existsByNameAndTopLevelCategoryId(String name, Long topLevelCategoryId);
}
