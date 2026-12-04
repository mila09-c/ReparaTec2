package com.example.reparatec2.controllers;

import com.example.reparatec2.dto.AsignacionRequest;
import com.example.reparatec2.dto.AsignacionResponse;
import com.example.reparatec2.services.AsignacionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/asignaciones")
public class AsignacionController {

    private final AsignacionService asignacionService;

    public AsignacionController(AsignacionService asignacionService) {
        this.asignacionService = asignacionService;
    }

    @GetMapping
    public ResponseEntity<List<AsignacionResponse>> listar() {
        return ResponseEntity.ok(asignacionService.findAllAsignaciones());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AsignacionResponse> obtenerPorId(@PathVariable int id) {
        return asignacionService.findAsignacionById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping
    public ResponseEntity<AsignacionResponse> crear(@Valid @RequestBody AsignacionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(asignacionService.createAsignacion(request));
    }
}
