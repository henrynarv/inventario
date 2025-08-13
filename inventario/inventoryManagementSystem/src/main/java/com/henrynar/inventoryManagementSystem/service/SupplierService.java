package com.henrynar.inventoryManagementSystem.service;

import com.henrynar.inventoryManagementSystem.dto.Response;
import com.henrynar.inventoryManagementSystem.dto.SupplierDTO;

public  interface  SupplierService {

    Response addSupplier(SupplierDTO supplierDTO);
    Response updateSupplier(Long id , SupplierDTO supplierDTO);
    Response getAllSuppliers();
    Response getSupplierById(Long id);
    Response deleteSupplier(Long id);


}
