package com.henrynar.inventoryManagementSystem.repository;

import com.henrynar.inventoryManagementSystem.entity.Supplier;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    //Muetra todos los proveedores que no esten eliminados osea deleted= false
    List<Supplier> findByDeletedFalse(Sort sort);

    //busca los proveedores  que no estan eliminados, osea deleted= false
    Optional<Supplier> findByIdAndDeletedFalse(Long id);
}
