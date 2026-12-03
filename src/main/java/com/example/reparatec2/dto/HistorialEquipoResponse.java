package com.example.reparatec2.dto;

import java.time.LocalDateTime;

public record HistorialEquipoResponse(
        int id,
        int id_historial,
        LocalDateTime fecha_movimiento,
        String tipo_movimiento,
        String descripcion,
        String ubicacion_anterior,
        String ubicacion_nueva,
        Integer id_asignacion,
        int id_equipo,
        String codigo_inventario,
        String equipo_nombre
) {}
