package com.henrynar.inventoryManagementSystem.service;

import com.henrynar.inventoryManagementSystem.dto.ProductDTO;
import com.henrynar.inventoryManagementSystem.dto.Response;
import org.springframework.web.multipart.MultipartFile;

public interface ProductService {

    Response createProduct(ProductDTO productDTO, MultipartFile imageFile);
    Response getAllProducts();
    Response getActiveProducts();
    Response getProductById(Long id);
    Response updateProduct(ProductDTO productDTO, MultipartFile imageFile);
    Response deleteProduct(Long id);
}
