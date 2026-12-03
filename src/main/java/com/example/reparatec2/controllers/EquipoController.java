package com.example.reparatec2.controllers;

import com.example.reparatec2.dto.EquipoRequest;
import com.example.reparatec2.dto.EquipoResponse;
import com.example.reparatec2.dto.HistorialEquipoResponse;
import com.example.reparatec2.services.EquipoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipos")
public class EquipoController {

    private final EquipoService equipoService;

    public EquipoController(EquipoService equipoService) {
        this.equipoService = equipoService;
    }

    @GetMapping
    public ResponseEntity<List<EquipoResponse>> listar() {
        return ResponseEntity.ok(equipoService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EquipoResponse> obtenerPorId(@PathVariable int id) {
        return equipoService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping("/{id}/historial")
    public ResponseEntity<List<HistorialEquipoResponse>> obtenerHistorial(@PathVariable int id) {
        return ResponseEntity.ok(equipoService.findHistorialByEquipoId(id));
    }

    @PostMapping
    public ResponseEntity<EquipoResponse> crear(@Valid @RequestBody EquipoRequest request) {
        EquipoResponse creado = equipoService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EquipoResponse> actualizar(@PathVariable int id, @Valid @RequestBody EquipoRequest request) {
        EquipoResponse actualizado = equipoService.update(id, request);
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        equipoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
