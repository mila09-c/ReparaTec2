package com.example.reparatec2.dto;

import java.time.LocalDateTime;

public record UsuarioDetalleResponse(
        int id,
        String nombre_usuario,
        String apellido,
        String nombre,
        String correo,
        String telefono,
        LocalDateTime fecha_registro,
        String estado,
        int id_rol,
        String rol
) {}
