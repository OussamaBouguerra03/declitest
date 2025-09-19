package com.decliquiz.decliquiz.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank(message = "Email est requis")
    @Email(message = "Format email invalide")
    private String email;

    @NotBlank(message = "Mot de passe est requis")
    private String password;
}
