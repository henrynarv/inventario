package com.henrynar.inventoryManagementSystem.repository;

import com.henrynar.inventoryManagementSystem.entity.Category;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    //Solo los que no esten eliminados
    List<Category> findByDeletedFalse(Sort sort);

    //busca las categorias  que no estan eliminados, osea deleted= false
    Optional<Category> findByIdAndDeletedFalse(Long id);
}
