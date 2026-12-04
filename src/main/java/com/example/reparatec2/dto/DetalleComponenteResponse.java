package com.example.reparatec2.dto;

import java.math.BigDecimal;

public record DetalleComponenteResponse(
        int id,
        int id_detalle,
        Integer id_reparacion,
        String reparacion_label,
        String equipo_label,
        Integer id_componente,
        String nombre_componente,
        String cantidad_utilizada,
        BigDecimal costo_unitario,
        BigDecimal subtotal
) {}
