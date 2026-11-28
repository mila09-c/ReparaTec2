package com.example.reparatec2.dto;

import java.time.Instant;
import java.util.List;

public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String mensaje,
        String ruta,
        List<String> detalles
) {
    public static ErrorResponse of(int status, String error, String mensaje, String ruta) {
        return new ErrorResponse(Instant.now(), status, error, mensaje, ruta, List.of());
    }

    public static ErrorResponse of(int status, String error, String mensaje, String ruta, List<String> detalles) {
        return new ErrorResponse(Instant.now(), status, error, mensaje, ruta, detalles);
    }
}