package com.henrynar.inventoryManagementSystem.service;

import com.henrynar.inventoryManagementSystem.dto.Response;
import com.henrynar.inventoryManagementSystem.dto.TransactionRequest;
import com.henrynar.inventoryManagementSystem.enums.TransactionStatus;
import org.modelmapper.internal.bytebuddy.asm.Advice;

public interface TransactionService {
    Response restockInventory(TransactionRequest transactionRequest);
    Response sell(TransactionRequest transactionRequest);
    Response returnToSupplier(TransactionRequest transactionRequest);
    Response getAllTransactions(int page, int size, String searchText);
    Response getTransactionById(Long id);
    Response getAllTransactionsByMonthAndYear(int month, int year);
    Response updateTransactionByStatus(Long transactionId, TransactionStatus transactionStatus);

}
