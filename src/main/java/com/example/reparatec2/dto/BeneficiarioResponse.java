package com.example.reparatec2.dto;

public record BeneficiarioResponse(
        int id,
        int id_beneficiario,
        String tipo_beneficiario,
        String institucion,
        String necesidad_tecnologica
) {}
