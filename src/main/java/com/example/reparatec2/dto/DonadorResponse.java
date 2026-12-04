package com.example.reparatec2.dto;

public record DonadorResponse(
        int id,
        int id_donador,
        String tipo_donador,
        String direccion,
        String estado
) {}
