package com.example.reparatec2.dto;

import java.math.BigDecimal;

public record ComponenteResponse(
        int id,
        int id_componente,
        String nombre_componente,
        String marca,
        String modelo,
        String numero_de_serie,
        String descripcion,
        BigDecimal precio,
        String existencia
) {}
