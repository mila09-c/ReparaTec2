package com.example.reparatec2.controllers;

import com.example.reparatec2.dto.TecnicoResponse;
import com.example.reparatec2.services.TallerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tecnicos")
public class TecnicoController {

    private final TallerService tallerService;

    public TecnicoController(TallerService tallerService) {
        this.tallerService = tallerService;
    }

    @GetMapping
    public ResponseEntity<List<TecnicoResponse>> listar() {
        return ResponseEntity.ok(tallerService.findAllTecnicos());
    }
}