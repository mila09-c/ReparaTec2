package com.example.reparatec2.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class AsignacionRequest {

    @JsonAlias({"id_solicitud"})
    @NotNull(message = "La solicitud es obligatoria")
    private Integer ID_Solicitud;

    @JsonAlias({"id_equipo"})
    @NotNull(message = "El equipo es obligatorio")
    private Integer ID_Equipo;

    @JsonAlias({"fecha_programada"})
    @NotNull(message = "La fecha programada es obligatoria")
    private LocalDate Fecha_programada;

    @JsonAlias({"fecha_entrega"})
    private LocalDate Fecha_entrega;

    @JsonAlias({"estado"})
    @NotBlank(message = "El estado es obligatorio")
    @Size(max = 30)
    private String Estado;

    @JsonAlias({"condiciones_entrega"})
    @NotBlank(message = "Las condiciones de entrega son obligatorias")
    private String Condiciones_entrega;

    @JsonAlias({"recomendaciones"})
    private String Recomendaciones;

    public Integer getID_Solicitud() { return ID_Solicitud; }
    public void setID_Solicitud(Integer ID_Solicitud) { this.ID_Solicitud = ID_Solicitud; }

    public Integer getID_Equipo() { return ID_Equipo; }
    public void setID_Equipo(Integer ID_Equipo) { this.ID_Equipo = ID_Equipo; }

    public LocalDate getFecha_programada() { return Fecha_programada; }
    public void setFecha_programada(LocalDate fecha_programada) { this.Fecha_programada = fecha_programada; }

    public LocalDate getFecha_entrega() { return Fecha_entrega; }
    public void setFecha_entrega(LocalDate fecha_entrega) { this.Fecha_entrega = fecha_entrega; }

    public String getEstado() { return Estado; }
    public void setEstado(String estado) { this.Estado = estado; }

    public String getCondiciones_entrega() { return Condiciones_entrega; }
    public void setCondiciones_entrega(String condiciones_entrega) { this.Condiciones_entrega = condiciones_entrega; }

    public String getRecomendaciones() { return Recomendaciones; }
    public void setRecomendaciones(String recomendaciones) { this.Recomendaciones = recomendaciones; }
}
