package com.example.reparatec2.controllers;

import com.example.reparatec2.dto.HistorialEquipoResponse;
import com.example.reparatec2.services.AsignacionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/historial-equipos")
public class HistorialEquipoController {

    private final AsignacionService asignacionService;

    public HistorialEquipoController(AsignacionService asignacionService) {
        this.asignacionService = asignacionService;
    }

    @GetMapping
    public ResponseEntity<List<HistorialEquipoResponse>> listar() {
        return ResponseEntity.ok(asignacionService.findAllHistorial());
    }
}
