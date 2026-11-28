package com.example.reparatec2.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroRequest(
        @NotBlank(message = "El campo name es obligatorio")
        @Size(max = 120, message = "El nombre no debe exceder 120 caracteres")
        String name,

        @NotBlank(message = "El campo email es obligatorio")
        @Email(message = "Formato de correo invalido")
        @Size(max = 180, message = "El correo no debe exceder 180 caracteres")
        String email,

        @NotBlank(message = "El campo password es obligatorio")
        @Size(min = 6, max = 72, message = "El password debe tener entre 6 y 72 caracteres")
        String password,

        String role
) {}
