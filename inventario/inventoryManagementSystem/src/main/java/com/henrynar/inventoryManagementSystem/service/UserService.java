package com.henrynar.inventoryManagementSystem.service;

import com.henrynar.inventoryManagementSystem.dto.LoginRequest;
import com.henrynar.inventoryManagementSystem.dto.RegisterRequest;
import com.henrynar.inventoryManagementSystem.dto.Response;
import com.henrynar.inventoryManagementSystem.dto.UserDTO;
import com.henrynar.inventoryManagementSystem.entity.User;

public interface UserService {
    Response registerUser(RegisterRequest registerRequest);
    Response loginUser(LoginRequest loginRequest);
    Response getAllUsers();
    User  getUserById(Long id);
    User getCurrentLoggedInUser();
    Response updateUser(Long id, UserDTO userDTO);
    Response deleteUser(Long id);
    Response getUserTransactions(Long id);
}
