package com.example.reparatec2.dto;

import java.time.LocalDate;

public record DiagnosticoResponse(
        int id,
        int id_diagnostico,
        Integer id_equipo,
        String codigo_inventario,
        String equipo_nombre,
        LocalDate fecha_diagnostico,
        String estado_base,
        String estado_fisico,
        String problema_detectado,
        String refaccion_requerida,
        String reparacion_requerida,
        String observaciones
) {}