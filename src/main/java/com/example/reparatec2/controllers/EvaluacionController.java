package com.example.reparatec2.controllers;

import com.example.reparatec2.dto.EvaluacionRequest;
import com.example.reparatec2.dto.EvaluacionResponse;
import com.example.reparatec2.services.BeneficiarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/evaluaciones")
public class EvaluacionController {

    private final BeneficiarioService beneficiarioService;

    public EvaluacionController(BeneficiarioService beneficiarioService) {
        this.beneficiarioService = beneficiarioService;
    }

    @GetMapping
    public ResponseEntity<List<EvaluacionResponse>> listar() {
        return ResponseEntity.ok(beneficiarioService.findAllEvaluaciones());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EvaluacionResponse> obtenerPorId(@PathVariable int id) {
        return beneficiarioService.findEvaluacionById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping
    public ResponseEntity<EvaluacionResponse> crear(@Valid @RequestBody EvaluacionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(beneficiarioService.createEvaluacion(request));
    }
}
