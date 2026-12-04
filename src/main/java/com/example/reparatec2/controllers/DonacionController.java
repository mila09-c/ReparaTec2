package com.example.reparatec2.controllers;

import com.example.reparatec2.dto.DonacionRequest;
import com.example.reparatec2.dto.DonacionResponse;
import com.example.reparatec2.services.DonacionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/donaciones")
public class DonacionController {

    private final DonacionService donacionService;

    public DonacionController(DonacionService donacionService) {
        this.donacionService = donacionService;
    }

    @GetMapping
    public ResponseEntity<List<DonacionResponse>> listar() {
        return ResponseEntity.ok(donacionService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DonacionResponse> obtenerPorId(@PathVariable int id) {
        return donacionService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping
    public ResponseEntity<DonacionResponse> crear(@Valid @RequestBody DonacionRequest request) {
        DonacionResponse creada = donacionService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DonacionResponse> actualizar(@PathVariable int id, @Valid @RequestBody DonacionRequest request) {
        DonacionResponse actualizada = donacionService.update(id, request);
        return ResponseEntity.ok(actualizada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        donacionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
