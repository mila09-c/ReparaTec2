package com.example.reparatec2.controllers;

import com.example.reparatec2.dto.DiagnosticoRequest;
import com.example.reparatec2.dto.DiagnosticoResponse;
import com.example.reparatec2.services.TallerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/diagnosticos")
public class DiagnosticoController {

    private final TallerService tallerService;

    public DiagnosticoController(TallerService tallerService) {
        this.tallerService = tallerService;
    }

    @GetMapping
    public ResponseEntity<List<DiagnosticoResponse>> listar() {
        return ResponseEntity.ok(tallerService.findAllDiagnosticos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DiagnosticoResponse> obtenerPorId(@PathVariable int id) {
        return tallerService.findDiagnosticoById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping
    public ResponseEntity<DiagnosticoResponse> crear(@Valid @RequestBody DiagnosticoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tallerService.createDiagnostico(request));
    }
}
