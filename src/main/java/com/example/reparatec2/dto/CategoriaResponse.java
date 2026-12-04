package com.example.reparatec2.dto;

public record CategoriaResponse(
        int id_categoria,
        String nombre_categoria,
        String descripcion,
        String estado
) {}
