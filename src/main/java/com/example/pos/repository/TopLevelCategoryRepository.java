package com.example.pos.repository;

import com.example.pos.entity.TopLevelCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TopLevelCategoryRepository extends JpaRepository<TopLevelCategory, Long> {
    Optional<TopLevelCategory> findByName(String name);

    boolean existsByName(String name);
}
