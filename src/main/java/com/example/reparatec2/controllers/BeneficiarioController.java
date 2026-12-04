package com.example.reparatec2.controllers;

import com.example.reparatec2.dto.BeneficiarioRequest;
import com.example.reparatec2.dto.BeneficiarioResponse;
import com.example.reparatec2.services.BeneficiarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/beneficiarios")
public class BeneficiarioController {

    private final BeneficiarioService beneficiarioService;

    public BeneficiarioController(BeneficiarioService beneficiarioService) {
        this.beneficiarioService = beneficiarioService;
    }

    @GetMapping
    public ResponseEntity<List<BeneficiarioResponse>> listar() {
        return ResponseEntity.ok(beneficiarioService.findAllBeneficiarios());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BeneficiarioResponse> obtenerPorId(@PathVariable int id) {
        return beneficiarioService.findBeneficiarioById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping
    public ResponseEntity<BeneficiarioResponse> crear(@Valid @RequestBody BeneficiarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(beneficiarioService.createBeneficiario(request));
    }
}
