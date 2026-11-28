package com.example.reparatec2.dto;

public record LoginResponse(
        String token,
        UsuarioResponse user
) {}