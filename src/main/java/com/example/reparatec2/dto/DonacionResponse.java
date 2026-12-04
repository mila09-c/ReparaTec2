package com.example.reparatec2.dto;

import java.time.LocalDate;

public record DonacionResponse(
        int id,
        int id_donacion,
        LocalDate fecha_donacion,
        String tipo_entrega,
        String observaciones,
        String estado,
        Integer id_donador,
        String tipo_donador
) {}
