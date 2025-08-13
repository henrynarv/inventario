package com.henrynar.inventoryManagementSystem.service.Impl;

import com.henrynar.inventoryManagementSystem.dto.Response;
import com.henrynar.inventoryManagementSystem.dto.SupplierDTO;
import com.henrynar.inventoryManagementSystem.entity.Supplier;
import com.henrynar.inventoryManagementSystem.exceptions.NotFoundException;
import com.henrynar.inventoryManagementSystem.repository.SupplierRepository;
import com.henrynar.inventoryManagementSystem.service.SupplierService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository;
    private final ModelMapper modelMapper;

    @Override
    public Response addSupplier(SupplierDTO supplierDTO) {
        Supplier supplierToSave = modelMapper.map(supplierDTO, Supplier.class);

        supplierRepository.save(supplierToSave);

        return Response.builder()
                .status(200)
                .message("Proveedor creado con exito")
                .build();
    }

    @Override
    public Response updateSupplier(Long id, SupplierDTO supplierDTO) {
        Supplier existingSupplier = supplierRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Proveedor no encontrado"));

        if(supplierDTO.getName() != null) existingSupplier.setName(supplierDTO.getName());
        if(supplierDTO.getAddress() != null) existingSupplier.setAddress(supplierDTO.getAddress());
        if(existingSupplier.isDeleted() != supplierDTO.isDeleted()) existingSupplier.setDeleted(supplierDTO.isDeleted());

        supplierRepository.save(existingSupplier);

        return Response.builder()
                .status(200)
                .message("Proveedor actualizado con exito")
                .build();
    }

    @Override
    public Response getAllSuppliers() {
        List<Supplier> suppliers = supplierRepository.findByDeletedFalse(Sort.by(Sort.Direction.DESC, "id"));

        List<SupplierDTO> supplierDTOS = suppliers.stream()
                .map(supplier -> modelMapper.map(supplier, SupplierDTO.class))
                .toList();
        return Response.builder()
                .status(200)
                .message("Proveedores obtenidos con exito")
                .suppliers(supplierDTOS)
                .build();
    }

    @Override
    public Response getSupplierById(Long id) {
        Supplier supplier = supplierRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Proveedor no encontrado"));

        SupplierDTO supplierDTO = modelMapper.map(supplier, SupplierDTO.class);
        return Response.builder()
                .status(200)
                .message("Proveedor obtenido con exito")
                .supplier(supplierDTO)
                .build();
    }

    @Override
    public Response deleteSupplier(Long id) {
        Supplier supplier = supplierRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Proveedor no encontrado"));

        supplier.setDeleted(true);
        supplierRepository.save(supplier);

        return Response.builder()
                .status(200)
                .message("Proveedor eliminado con exito")
                .build();
    }
}
