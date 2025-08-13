package com.henrynar.inventoryManagementSystem.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es requerido")
    private String name;

    @NotBlank(message = "El sku es requerido")
    @Column(unique = true)
    private String sku;

    private boolean deleted = false;


    @Positive(message = "El precio debe ser un numero positivo")
    private BigDecimal price;

    @Min(value = 0, message = "El stock no debe ser menor a cero")
    private Integer stockQuantity;

    //description
    private String description;

    //imageUrl
    private String imageUrl;

    private LocalDateTime expiryDate;
    private LocalDateTime updatedAt;
    private final ZonedDateTime createdAt = ZonedDateTime.now();


    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    /*@ManyToOne
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;*/

    @Override
    public String toString() {
        return "Product{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", sku='" + sku + '\'' +
                ", price=" + price +
                ", stockQuantity=" + stockQuantity +
                ", description='" + description + '\'' +
                ", imageUrl='" + imageUrl + '\'' +
                ", expiryDate=" + expiryDate +
                ", updatedAt=" + updatedAt +
                ", createdAt=" + createdAt +
                '}';
    }
}
