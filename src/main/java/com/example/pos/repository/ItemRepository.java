package com.example.pos.repository;

import com.example.pos.entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {
    Optional<Item> findByBarcode(String barcode);

    List<Item> findByNameContainingIgnoreCase(String name);

    boolean existsByNameAndCategoryId(String name, Long categoryId);

    List<Item> findByCategoryId(Long categoryId);

    @Query("SELECT i FROM Item i WHERE i.category.id = :categoryId")
    List<Item> findItemsByCategory(@Param("categoryId") Long categoryId);
}
