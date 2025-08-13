package com.henrynar.inventoryManagementSystem.repository;

import com.henrynar.inventoryManagementSystem.entity.Product;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByDeletedFalse(Sort sort);
    Optional<Product> findByIdAndDeletedFalse(Long id);
}
