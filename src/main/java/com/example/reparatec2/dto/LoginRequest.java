package com.example.reparatec2.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "El campo email es obligatorio")
        @Email(message = "Formato de correo invalido")
        String email,

        @NotBlank(message = "El campo password es obligatorio")
        String password,

        String role
) {}