package com.example.reparatec2.controllers;

import com.example.reparatec2.dto.ComponenteRequest;
import com.example.reparatec2.dto.ComponenteResponse;
import com.example.reparatec2.dto.DetalleComponenteResponse;
import com.example.reparatec2.services.TallerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/componentes")
public class ComponenteController {

    private final TallerService tallerService;

    public ComponenteController(TallerService tallerService) {
        this.tallerService = tallerService;
    }

    @GetMapping
    public ResponseEntity<List<ComponenteResponse>> listar() {
        return ResponseEntity.ok(tallerService.findAllComponentes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComponenteResponse> obtenerPorId(@PathVariable int id) {
        return tallerService.findComponenteById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping("/detalles")
    public ResponseEntity<List<DetalleComponenteResponse>> listarDetalles() {
        return ResponseEntity.ok(tallerService.findAllDetallesComponentes());
    }

    @PostMapping
    public ResponseEntity<ComponenteResponse> crear(@Valid @RequestBody ComponenteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tallerService.createComponente(request));
    }
}
