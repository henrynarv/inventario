package com.henrynar.inventoryManagementSystem.service.Impl;

import com.henrynar.inventoryManagementSystem.dto.Response;
import com.henrynar.inventoryManagementSystem.dto.TransactionDTO;
import com.henrynar.inventoryManagementSystem.dto.TransactionRequest;
import com.henrynar.inventoryManagementSystem.entity.Product;
import com.henrynar.inventoryManagementSystem.entity.Supplier;
import com.henrynar.inventoryManagementSystem.entity.Transaction;
import com.henrynar.inventoryManagementSystem.entity.User;
import com.henrynar.inventoryManagementSystem.enums.TransactionStatus;
import com.henrynar.inventoryManagementSystem.enums.TransactionType;
import com.henrynar.inventoryManagementSystem.exceptions.NameValueRequiredException;
import com.henrynar.inventoryManagementSystem.exceptions.NotFoundException;
import com.henrynar.inventoryManagementSystem.repository.ProductRepository;
import com.henrynar.inventoryManagementSystem.repository.SupplierRepository;
import com.henrynar.inventoryManagementSystem.repository.TransactionRepository;
import com.henrynar.inventoryManagementSystem.service.TransactionService;
import com.henrynar.inventoryManagementSystem.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final ModelMapper modelMapper;
    private final SupplierRepository supplierRepository;
    private final UserService userService;
    private final ProductRepository productRepository;

    @Override
    public Response restockInventory(TransactionRequest transactionRequest) {
       Long productId = transactionRequest.getProductId();
       Long supplierId = transactionRequest.getSupplierId();
       Integer quantity = transactionRequest.getQuantity();

       if(supplierId == null) throw  new NameValueRequiredException("supplierId es requerido");

        Product product = productRepository.findByIdAndDeletedFalse(productId)
                .orElseThrow(() -> new NotFoundException("Producto no encontrado"));

        Supplier supplier = supplierRepository.findByIdAndDeletedFalse(supplierId)
                .orElseThrow(() -> new NotFoundException("Proveedor no encontrado"));

        User user = userService.getCurrentLoggedInUser();

        //Actualizar el stock y guardar la transaccion
        product.setStockQuantity(product.getStockQuantity() + quantity);
        productRepository.save(product);

        //crear la transaccion
        Transaction transaction = Transaction.builder()
                .transactionType(TransactionType.PURCHASE)
                .status(TransactionStatus.COMPLETED)
                .product(product)
                .user(user)
                .supplier(supplier)
                .totalProducts(quantity)
                .totalPrice(product.getPrice().multiply(BigDecimal.valueOf(quantity)))
                .description(transactionRequest.getDescription())
                .build();
        transactionRepository.save(transaction);

        return Response.builder()
                .status(200)
                .message("Transaccion realizada con exito")
                .build();
    }

    @Override
    public Response sell(TransactionRequest transactionRequest) {
        Long productId = transactionRequest.getProductId();
        Integer quantity = transactionRequest.getQuantity();

        Product product = productRepository.findByIdAndDeletedFalse(productId)
                .orElseThrow(() -> new NotFoundException("Producto no encontrado"));

        User user = userService.getCurrentLoggedInUser();

        product.setStockQuantity(product.getStockQuantity() - quantity);
        productRepository.save(product);

        Transaction transaction = Transaction.builder()
                .transactionType(TransactionType.SALE)
                .status(TransactionStatus.COMPLETED)
                .product(product)
                .user(user)
                .totalProducts(quantity)
                .totalPrice(product.getPrice().multiply(BigDecimal.valueOf(quantity)))
                .description(transactionRequest.getDescription())
                .build();

        transactionRepository.save(transaction);

        return Response.builder()
                .status(200)
                .message("Transaccion de venta realizada con exito")
                .build();

    }

    @Override
    public Response returnToSupplier(TransactionRequest transactionRequest) {
        Long productId = transactionRequest.getProductId();
        Long supplierId = transactionRequest.getSupplierId();
        Integer quantity = transactionRequest.getQuantity();

        if(supplierId == null) throw  new NameValueRequiredException("supplierId es requerido");

        Product product = productRepository.findByIdAndDeletedFalse(productId)
                .orElseThrow(() -> new NotFoundException("Producto no encontrado"));

        Supplier suppler =  supplierRepository.findByIdAndDeletedFalse(supplierId)
                .orElseThrow(() -> new NotFoundException("Proveedor no encontrado"));

        User user = userService.getCurrentLoggedInUser();

        //actualizar el stock y guardar la transaccion
        product.setStockQuantity(product.getStockQuantity() - quantity);
        productRepository.save(product);

        //crear la transaccion
        Transaction transaction = Transaction.builder()
                .transactionType(TransactionType.RETURN_TO_SUPPLIER)
                .status(TransactionStatus.PROCESSING)
                .product(product)
                .user(user)
                .supplier(suppler)
                .totalProducts(quantity)
                .totalPrice(BigDecimal.ZERO)
                .description(transactionRequest.getDescription())
                .build();
        transactionRepository.save(transaction);
        return Response.builder()
                .status(200)
                .message("Transaccion de devolucion iniciada con exito")
                .build();

    }

    @Override
    public Response getAllTransactions(int page, int size, String searchText) {
        Pageable pageable = PageRequest.of(page,size, Sort.by(Sort.Direction.DESC, "id"));
        Page<Transaction> transactionPage = transactionRepository.searchTransactions(searchText,pageable);

        List<TransactionDTO> transactionDTOS = modelMapper
                .map(transactionPage.getContent(), new TypeToken<List<TransactionDTO>>(){}.getType());

        transactionDTOS.forEach(transactionDTOItem -> {
            transactionDTOItem.setUser(null);
            transactionDTOItem.setProduct(null);
            transactionDTOItem.setSupplier(null);
        });

        return Response.builder()
                .status(200)
                .message("Transacciones obtenidas con exito")
                .transactions(transactionDTOS)
                .build();
    }

    @Override
    public Response getTransactionById(Long id) {
        Transaction transaction  = transactionRepository.findById(id)
                .orElseThrow(() ->  new NotFoundException("Transaccion no encontrada"));

        TransactionDTO transactionDTO = modelMapper.map(transaction, TransactionDTO.class);

        transactionDTO.getUser().setTransactions(null);// no muestra los usuario de las transaciones
        //asi se evita la recurcion infinita
        return Response.builder()
                .status(200)
                .message("Transaccion obtenida con exito")
                .transaction(transactionDTO)
                .build();
    }

    @Override
    public Response getAllTransactionsByMonthAndYear(int month, int year) {
        List<Transaction> transactions = transactionRepository.findAllByMonthAndYear(month, year);

        List<TransactionDTO> transactionDTOS = modelMapper
                .map(transactions, new TypeToken<List<TransactionDTO>>() {}.getType());

        transactionDTOS.forEach(transactionDTOItem -> {
            transactionDTOItem.setUser(null);
            transactionDTOItem.setProduct(null);
            transactionDTOItem.setSupplier(null);
        });

        return Response.builder()
                .status(200)
                .message("Transacciones obtenidas con exito")
                .transactions(transactionDTOS)
                .build();



    }

    @Override
    public Response updateTransactionByStatus(Long transactionId, TransactionStatus transactionStatus) {
        Transaction existingTransaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new NotFoundException("Transaccion no encontrada"));

        existingTransaction.setStatus(transactionStatus);
        existingTransaction.setUpdatedAt(LocalDateTime.now());

        transactionRepository.save(existingTransaction);

        //TransactionDTO transactionDTO =  modelMapper.map(existingTransaction, TransactionDTO.class);

        return Response.builder()
                .status(200)
                .message("Estadado de la transaccion actualizada con exito")
                //.transaction(transactionDTO)
                .build();
    }
}
