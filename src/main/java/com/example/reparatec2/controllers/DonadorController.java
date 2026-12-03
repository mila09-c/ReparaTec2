package com.example.reparatec2.controllers;

import com.example.reparatec2.dto.DonadorResponse;
import com.example.reparatec2.services.DonacionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/donadores")
public class DonadorController {

    private final DonacionService donacionService;

    public DonadorController(DonacionService donacionService) {
        this.donacionService = donacionService;
    }

    @GetMapping
    public ResponseEntity<List<DonadorResponse>> listar() {
        return ResponseEntity.ok(donacionService.findAllDonadores());
    }
}
