package com.example.reparatec2.controllers;

import com.example.reparatec2.dto.CategoriaRequest;
import com.example.reparatec2.dto.CategoriaResponse;
import com.example.reparatec2.services.EquipoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final EquipoService equipoService;

    public CategoriaController(EquipoService equipoService) {
        this.equipoService = equipoService;
    }

    @GetMapping
    public ResponseEntity<List<CategoriaResponse>> listar() {
        return ResponseEntity.ok(equipoService.findAllCategorias());
    }

    @PostMapping
    public ResponseEntity<CategoriaResponse> crear(@RequestBody CategoriaRequest request) {
        CategoriaResponse creada = equipoService.createCategoria(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }
}