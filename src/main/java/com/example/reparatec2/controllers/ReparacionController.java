package com.example.reparatec2.controllers;

import com.example.reparatec2.dto.ReparacionRequest;
import com.example.reparatec2.dto.ReparacionResponse;
import com.example.reparatec2.services.TallerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reparaciones")
public class ReparacionController {

    private final TallerService tallerService;

    public ReparacionController(TallerService tallerService) {
        this.tallerService = tallerService;
    }

    @GetMapping
    public ResponseEntity<List<ReparacionResponse>> listar() {
        return ResponseEntity.ok(tallerService.findAllReparaciones());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReparacionResponse> obtenerPorId(@PathVariable int id) {
        return tallerService.findReparacionById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping
    public ResponseEntity<ReparacionResponse> crear(@Valid @RequestBody ReparacionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tallerService.createReparacion(request));
    }
}
