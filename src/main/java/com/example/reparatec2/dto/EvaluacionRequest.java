package com.example.reparatec2.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class EvaluacionRequest {

    @JsonAlias({"id_beneficiario"})
    @NotNull(message = "El beneficiario es obligatorio")
    private Integer ID_Beneficiario;

    @JsonAlias({"fecha_evaluacion"})
    @NotNull(message = "La fecha de evaluación es obligatoria")
    private LocalDate Fecha_evaluacion;

    @JsonAlias({"calificacion"})
    @NotNull(message = "La calificación es obligatoria")
    @Min(value = 1, message = "La calificación mínima es 1")
    @Max(value = 5, message = "La calificación máxima es 5")
    private Integer Calificacion;

    @JsonAlias({"estado_funcionamiento"})
    @NotBlank(message = "El estado de funcionamiento es obligatorio")
    @Size(max = 40)
    private String Estado_funcionamiento;

    @JsonAlias({"observaciones"})
    private String Observaciones;

    public Integer getID_Beneficiario() { return ID_Beneficiario; }
    public void setID_Beneficiario(Integer ID_Beneficiario) { this.ID_Beneficiario = ID_Beneficiario; }

    public LocalDate getFecha_evaluacion() { return Fecha_evaluacion; }
    public void setFecha_evaluacion(LocalDate fecha_evaluacion) { this.Fecha_evaluacion = fecha_evaluacion; }

    public Integer getCalificacion() { return Calificacion; }
    public void setCalificacion(Integer calificacion) { this.Calificacion = calificacion; }

    public String getEstado_funcionamiento() { return Estado_funcionamiento; }
    public void setEstado_funcionamiento(String estado_funcionamiento) { this.Estado_funcionamiento = estado_funcionamiento; }

    public String getObservaciones() { return Observaciones; }
    public void setObservaciones(String observaciones) { this.Observaciones = observaciones; }
}
