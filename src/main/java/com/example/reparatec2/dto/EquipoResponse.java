package com.example.reparatec2.dto;

import java.time.LocalDate;

public record EquipoResponse(
        int id,
        int id_equipo,
        String codigo_inventario,
        String marca,
        String modelo,
        String numero_de_serie,
        String procesador,
        String memoria_ram,
        String capacidad_almacenamiento,
        String sistema_operativo,
        String perfil_rendimiento,
        LocalDate fecha_registro,
        String estado_equipo,
        Integer id_categoria,
        String nombre_categoria,
        Integer id_donacion,
        String donacion_info
) {}
