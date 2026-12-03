package com.example.reparatec2.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class ComponenteRequest {

    @JsonAlias({"nombre_componente", "nombre"})
    @NotBlank(message = "El nombre del componente es obligatorio")
    @Size(max = 100)
    private String Nombre_componente;

    @JsonAlias({"marca"})
    @NotBlank(message = "La marca es obligatoria")
    @Size(max = 80)
    private String Marca;

    @JsonAlias({"modelo"})
    @NotBlank(message = "El modelo es obligatorio")
    @Size(max = 80)
    private String Modelo;

    @JsonAlias({"numero_de_serie"})
    @NotBlank(message = "El número de serie es obligatorio")
    @Size(max = 100)
    private String Numero_de_serie;

    @JsonAlias({"descripcion"})
    private String Descripcion;

    @JsonAlias({"precio"})
    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.0", message = "El precio no puede ser negativo")
    private BigDecimal Precio;

    @JsonAlias({"existencia"})
    @NotBlank(message = "La existencia es obligatoria")
    private String Existencia;

    public String getNombre_componente() { return Nombre_componente; }
    public void setNombre_componente(String nombre_componente) { this.Nombre_componente = nombre_componente; }

    public String getMarca() { return Marca; }
    public void setMarca(String marca) { this.Marca = marca; }

    public String getModelo() { return Modelo; }
    public void setModelo(String modelo) { this.Modelo = modelo; }

    public String getNumero_de_serie() { return Numero_de_serie; }
    public void setNumero_de_serie(String numero_de_serie) { this.Numero_de_serie = numero_de_serie; }

    public String getDescripcion() { return Descripcion; }
    public void setDescripcion(String descripcion) { this.Descripcion = descripcion; }

    public BigDecimal getPrecio() { return Precio; }
    public void setPrecio(BigDecimal precio) { this.Precio = precio; }

    public String getExistencia() { return Existencia; }
    public void setExistencia(String existencia) { this.Existencia = existencia; }
}
