package com.henrynar.inventoryManagementSystem.service.Impl;

import com.henrynar.inventoryManagementSystem.dto.CategoryDTO;
import com.henrynar.inventoryManagementSystem.dto.Response;
import com.henrynar.inventoryManagementSystem.entity.Category;
import com.henrynar.inventoryManagementSystem.exceptions.NotFoundException;
import com.henrynar.inventoryManagementSystem.repository.CategoryRepository;
import com.henrynar.inventoryManagementSystem.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ModelMapper modelMapper;
    @Override
    public Response createCategory(CategoryDTO categoryDTO) {
        Category categoryToSave = modelMapper.map(categoryDTO, Category.class);

        categoryRepository.save(categoryToSave);

        return Response.builder()
                .status(200)
                .message("Categoria creada con exito")
                .build();
    }

    @Override
    public Response getAllCategories(){
        List<Category> categories = categoryRepository.findAll();

        List<CategoryDTO> categoryDTOS = modelMapper.map(categories, new TypeToken<List<CategoryDTO>>(){}.getType());

        return Response.builder()
                .status(200)
                .message("Categorias obtenidas con exito")
                .categories(categoryDTOS)
                .build();
    }
    @Override
    public Response getActiveCategories() {
        List<Category> categories = categoryRepository.findByDeletedFalse(Sort.by(Sort.Direction.DESC, "id"));

        List<CategoryDTO> categoryDTOS = modelMapper.map(categories, new TypeToken<List<CategoryDTO>>(){}.getType());

        //OTRA IMPLEMENTACON QUE FUNCIONA
        /*List<CategoryDTO> categoryDTOS= categories.stream()
                .map(category -> modelMapper.map(category, CategoryDTO.class))
                .toList();
        */
        return Response.builder()
                .status(200)
                .message("Categorias obtenidas con exito")
                .categories(categoryDTOS)
                .build();
    }

    @Override
    public Response getCategoryById(Long id) {
        /*Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Categoria no encontrada"));*/

        //Encuentra las ategorias que no esten eliminadas osea que son setDeleted = false
        Category category = categoryRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Categoria no encontrada"));


        CategoryDTO categoryDTO = modelMapper.map(category, CategoryDTO.class);

        return Response.builder()
                .status(200)
                .message("Categoria obtenida con exito")
                .category(categoryDTO)
                .build();
    }

    @Override
    public Response updateCategory(Long id, CategoryDTO categoryDTO) {
        Category existingCategory = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Categoria no encontrada"));

        //if(categoryDTO.getName() != null) existingCategory.setName(categoryDTO.getName());
        if(existingCategory.isDeleted() != categoryDTO.isDeleted()){
            System.out.println("el estado ha cambiado de " + existingCategory.isDeleted() + " a " + categoryDTO.isDeleted());

            existingCategory.setDeleted(categoryDTO.isDeleted());
        }
        if(categoryDTO.getName() != null && !categoryDTO.getName().trim().isEmpty()) existingCategory.setName(categoryDTO.getName());
        categoryRepository.save(existingCategory);

        return Response.builder()
                .status(200)
                .message("Categoria actualizada con exito")
                .build();
    }

    @Override
    public Response deleteCategory(Long id) {
        categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Categoria no encontrada"));

        categoryRepository.deleteById(id);

        return Response.builder()
                .status(200)
                .message("Categoria eliminada con exito")
                .build();
    }

    @Override
    public Response deleteCategoryLogically(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Categoria no encontrada"));

        category.setDeleted(true);

        categoryRepository.save(category);

        return Response.builder()
                .status(200)
                .message("Categoria eliminada con exito")
                .build();
    }
}
