package com.example.reparatec2.dto;

public record TecnicoResponse(
        int id,
        int id_tecnico,
        String especialidad,
        String disponibilidad
) {}
