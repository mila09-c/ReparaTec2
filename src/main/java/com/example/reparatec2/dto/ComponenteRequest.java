package com.example.reparatec2.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ComponenteRequest(
        @JsonAlias({"nombre_componente", "nombre"})
        @NotBlank(message = "El nombre del componente es obligatorio")
        @Size(max = 100)
        String Nombre_componente,

        @JsonAlias({"marca"})
        @NotBlank(message = "La marca es obligatoria")
        @Size(max = 80)
        String Marca,

        @JsonAlias({"modelo"})
        @NotBlank(message = "El modelo es obligatorio")
        @Size(max = 80)
        String Modelo,

        @JsonAlias({"numero_de_serie"})
        @NotBlank(message = "El número de serie es obligatorio")
        @Size(max = 100)
        String Numero_de_serie,

        @JsonAlias({"descripcion"})
        String Descripcion,

        @JsonAlias({"precio"})
        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.0", message = "El precio no puede ser negativo")
        BigDecimal Precio,

        @JsonAlias({"existencia"})
        @NotBlank(message = "La existencia es obligatoria")
        String Existencia
) {}
