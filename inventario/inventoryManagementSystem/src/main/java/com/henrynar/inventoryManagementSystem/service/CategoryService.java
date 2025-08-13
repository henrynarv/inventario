package com.henrynar.inventoryManagementSystem.service;

import com.henrynar.inventoryManagementSystem.dto.CategoryDTO;
import com.henrynar.inventoryManagementSystem.dto.Response;

public interface CategoryService {
    Response createCategory(CategoryDTO categoryDTO);

    Response getAllCategories();

    Response getActiveCategories();

    Response getCategoryById(Long id);
    Response updateCategory(Long id, CategoryDTO categoryDTO);

    Response deleteCategory(Long id);

    Response deleteCategoryLogically(Long id);
}
