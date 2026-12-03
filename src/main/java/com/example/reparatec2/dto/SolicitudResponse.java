package com.example.reparatec2.dto;

import java.time.LocalDate;

public record SolicitudResponse(
        int id,
        int id_solicitud,
        Integer id_beneficiario,
        String beneficiario_nombre,
        LocalDate fecha_solicitud,
        String motivo,
        String uso_destinado,
        String prioridad,
        String estado,
        String observaciones
) {}
