package com.example.reparatec2.dto;

import java.time.LocalDate;

public record AsignacionResponse(
        int id,
        int id_asignacion,
        Integer id_solicitud,
        String beneficiario_nombre,
        Integer id_equipo,
        String equipo_codigo,
        String equipo_nombre,
        String equipo_estado,
        LocalDate fecha_programada,
        LocalDate fecha_entrega,
        String condiciones_entrega,
        String recomendaciones,
        String estado
) {}
