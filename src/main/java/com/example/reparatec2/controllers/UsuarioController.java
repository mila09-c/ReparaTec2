package com.example.reparatec2.controllers;

import com.example.reparatec2.dto.CreateUsuarioRequest;
import com.example.reparatec2.dto.UsuarioDetalleResponse;
import com.example.reparatec2.services.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public ResponseEntity<List<UsuarioDetalleResponse>> listar() {
        return ResponseEntity.ok(usuarioService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioDetalleResponse> obtenerPorId(@PathVariable int id) {
        return usuarioService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping
    public ResponseEntity<UsuarioDetalleResponse> crear(@Valid @RequestBody CreateUsuarioRequest request) {
        UsuarioDetalleResponse creado = usuarioService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioDetalleResponse> actualizar(
            @PathVariable int id,
            @Valid @RequestBody CreateUsuarioRequest request) {
        UsuarioDetalleResponse actualizado = usuarioService.update(id, request);
        return ResponseEntity.ok(actualizado);
    }
}