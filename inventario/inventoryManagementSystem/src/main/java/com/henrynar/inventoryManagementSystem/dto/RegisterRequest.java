package com.henrynar.inventoryManagementSystem.dto;

import com.henrynar.inventoryManagementSystem.enums.UserRole;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "El nombre es requerido")
    private String name;
    @NotBlank(message = "El email es requerido")
    private String email;
    @NotBlank(message = "La contraseña es requerida")
    private String password;
    @NotBlank(message = "El numero de telefono es requerido")
    private String phoneNumber;
    private UserRole role;
}
