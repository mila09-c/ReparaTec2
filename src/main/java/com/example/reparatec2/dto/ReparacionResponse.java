package com.example.reparatec2.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReparacionResponse(
        int id,
        int id_reparacion,
        Integer id_diagnostico,
        Integer id_tecnico,
        String tecnico_nombre,
        Integer id_equipo,
        String codigo_inventario,
        String equipo_nombre,
        String problema_detectado,
        LocalDate fecha_inicio,
        LocalDate fecha_termino,
        String descripcion_trabajo,
        BigDecimal costo_estimado,
        BigDecimal costo_final,
        String estado_reparacion
) {}
