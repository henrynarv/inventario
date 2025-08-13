package com.henrynar.inventoryManagementSystem.service.Impl;

import com.henrynar.inventoryManagementSystem.dto.ProductDTO;
import com.henrynar.inventoryManagementSystem.dto.Response;
import com.henrynar.inventoryManagementSystem.entity.Category;
import com.henrynar.inventoryManagementSystem.entity.Product;
import com.henrynar.inventoryManagementSystem.exceptions.NotFoundException;
import com.henrynar.inventoryManagementSystem.repository.CategoryRepository;
import com.henrynar.inventoryManagementSystem.repository.ProductRepository;
import com.henrynar.inventoryManagementSystem.service.ProductService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ModelMapper modelMapper;
    private final Validator validator;

    private static final String IMAGE_DIRECTORY = System.getProperty("user.dir") + "/product-image/";
    @Override
    public Response createProduct(ProductDTO productDTO, MultipartFile imageFile) {
        Category category = categoryRepository.findById(productDTO.getCategoryId())
                .orElseThrow(() -> new NotFoundException("Categoria no encontrada"));

        /*Product productToSave = modelMapper.map(productDTO, Product.class);*/

        Product productToSave = Product.builder()
                .name(productDTO.getName())
                .sku(productDTO.getSku())
                .price(productDTO.getPrice())
                .stockQuantity(productDTO.getStockQuantity())
                .description(productDTO.getDescription())
                .category(category)
                .build();

        if(imageFile != null && !imageFile.isEmpty()){
            String fileName = saveImage(imageFile);
            String imageUrl = "http://localhost:8080/product-image/" + fileName;
            productToSave.setImageUrl(imageUrl);
        }

        //Validacion manaul de  la entida no  del DTO
        Set<ConstraintViolation<Product>> violations = validator.validate(productToSave);
        if(!violations.isEmpty()){
            String message = violations.stream()
                    .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                    .collect(Collectors.joining("; "));
            throw  new ConstraintViolationException(message, violations);

        }
        productRepository.save(productToSave);

        return  Response.builder()
                .status(200)
                .message("Producto creado con exito")
                .build();
    }

    @Override
    public Response getAllProducts() {
        List<Product> products = productRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));

        List<ProductDTO> productDTOS = products.stream()
                .map(product -> modelMapper.map(product, ProductDTO.class))
                .toList();

        return Response.builder()
                .status(200)
                .message("Productos obtenidos con exito")
                .products(productDTOS)
                .build();
    }

    @Override
    public Response getActiveProducts() {
        List<Product> products = productRepository.findByDeletedFalse(Sort.by(Sort.Direction.DESC, "id"));

        List<ProductDTO> productDTOS = products.stream()
                .map(product -> modelMapper.map(product, ProductDTO.class))
                .toList();

        return Response.builder()
                .status(200)
                .message("Productos obtenidos con exito")
                .products(productDTOS)
                .build();
    }

    @Override
    public Response getProductById(Long id) {
        Product product = productRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Producto no encontrado"));

        ProductDTO productDTO = modelMapper.map(product, ProductDTO.class);


        return Response.builder()
                .status(200)
                .message("Producto obtenido con exito")
                .product(productDTO)
                .build();

    }

    @Override
    public Response updateProduct(ProductDTO productDTO, MultipartFile imageFile) {
        Product existingProduct = productRepository.findById(productDTO.getProductId())
                .orElseThrow(() -> new NotFoundException("Producto no encontrado"));

        if(imageFile != null && !imageFile.isEmpty()){
            String fileName = saveImage(imageFile);
            String imageUrl = "http://localhost:8080/product-image/" + fileName;
            existingProduct.setImageUrl(imageUrl);
        }

        if(productDTO.getCategoryId() != null && productDTO.getCategoryId() > 0){
            Category category = categoryRepository.findById(productDTO.getCategoryId())
                    .orElseThrow(() -> new NotFoundException("Categoria no encontrada"));

            existingProduct.setCategory(category);
        }

        if(productDTO.getName() != null  && !productDTO.getName().isBlank()){
            existingProduct.setName(productDTO.getName());
        }
        if(productDTO.getSku() != null  && !productDTO.getSku().isBlank()){
            existingProduct.setSku(productDTO.getSku());
        }
        if(existingProduct.isDeleted() != productDTO.isDeleted()){
            existingProduct.setDeleted(productDTO.isDeleted());
        }

        if(productDTO.getDescription() != null  && !productDTO.getDescription().isBlank()){
            existingProduct.setDescription(productDTO.getDescription());
        }

        if(productDTO.getPrice() != null  && (productDTO.getPrice().compareTo(BigDecimal.ZERO) >=0)){
            existingProduct.setPrice(productDTO.getPrice());
        }
        if(productDTO.getStockQuantity() != null  && productDTO.getStockQuantity() >= 0){
            existingProduct.setStockQuantity(productDTO.getStockQuantity());
        }

        //actualiza el producto
        productRepository.save(existingProduct);

        return Response.builder()
                .status(200)
                .message("Producto actualizado con exito")
                .build();

    }

    @Override
    public Response deleteProduct(Long id) {
        Product product = productRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Producto no encontrado"));

        product.setDeleted(true);
        productRepository.save(product);
        return Response.builder()
                .status(200)
                .message("Producto eliminado con exito")
                .build();
    }

    // Guarda la imagen y devuelve su nombre, no la ruta
    private String saveImage(MultipartFile imageFile) {
        //verificar si es imagen ose validar si es imagen
        if(!imageFile.getContentType().startsWith("image/")){
            throw new IllegalArgumentException("El archivo debe ser una imagen");
        }

        //crear el directorio si no existe
        File imageDirectory = new File(IMAGE_DIRECTORY);
        if(!imageDirectory.exists()){
            imageDirectory.mkdir();
            log.info("Directorio creado: {}", imageDirectory.getAbsolutePath());
        }

        //generar un nombre unico para la imagen
        String uniqueFileName = UUID.randomUUID() + "_" + imageFile.getOriginalFilename();
        log.info("Nombre unico de la imagen: {}", uniqueFileName);

        //obtener la ruta absoluta de la imagen
        String imagePath = IMAGE_DIRECTORY + uniqueFileName;
        log.info("Ruta absoluta de la imagen: {}", imagePath);

        //guardar la imagen
        try {
            File destinationFile = new File(imagePath);
            imageFile.transferTo(destinationFile);
            log.info("Imagen guardada en: {}", imagePath);
        }catch (Exception e){
            throw  new IllegalArgumentException("Error al guardar la imagen " + e.getMessage());
        }
        return uniqueFileName; //retorna solo el nombre unico de la imagen
    }
}
