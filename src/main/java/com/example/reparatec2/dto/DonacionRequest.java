package com.example.reparatec2.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class DonacionRequest {

    @JsonAlias({"Fecha_donacion"})
    @NotNull(message = "La fecha de donación es obligatoria")
    private LocalDate fecha_donacion;

    @JsonAlias({"Tipo_entrega"})
    @NotBlank(message = "El tipo de entrega es obligatorio")
    @Size(max = 50, message = "El tipo de entrega no debe exceder 50 caracteres")
    private String tipo_entrega;

    @JsonAlias({"Observaciones"})
    private String observaciones;

    @JsonAlias({"Estado"})
    @Size(max = 30, message = "El estado no debe exceder 30 caracteres")
    private String estado;

    @JsonAlias({"ID_Donador"})
    @NotNull(message = "El donador es obligatorio")
    private Integer id_donador;

    public LocalDate getFecha_donacion() { return fecha_donacion; }
    public void setFecha_donacion(LocalDate fecha_donacion) { this.fecha_donacion = fecha_donacion; }

    public String getTipo_entrega() { return tipo_entrega; }
    public void setTipo_entrega(String tipo_entrega) { this.tipo_entrega = tipo_entrega; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Integer getId_donador() { return id_donador; }
    public void setId_donador(Integer id_donador) { this.id_donador = id_donador; }
}
