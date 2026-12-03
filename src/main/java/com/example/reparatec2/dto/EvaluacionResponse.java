package com.example.reparatec2.dto;

import java.time.LocalDate;

public record EvaluacionResponse(
        int id,
        int id_evaluacion,
        Integer id_beneficiario,
        String beneficiario_nombre,
        LocalDate fecha_evaluacion,
        Integer calificacion,
        String estado_funcionamiento,
        String observaciones
) {}
