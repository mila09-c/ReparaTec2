package com.example.reparatec2.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class DiagnosticoRequest {

    @JsonAlias({"id_equipo"})
    @NotNull(message = "El equipo es obligatorio")
    private Integer ID_Equipo;

    @JsonAlias({"fecha_diagnostico"})
    @NotNull(message = "La fecha de diagnóstico es obligatoria")
    private LocalDate Fecha_diagnostico;

    @JsonAlias({"estado_base", "estado_fisico", "Estado_fisico"})
    @NotBlank(message = "El estado base es obligatorio")
    private String Estado_base;

    @JsonAlias({"problema_detectado"})
    @NotBlank(message = "El problema detectado es obligatorio")
    private String Problema_detectado;

    @JsonAlias({"refaccion_requerida", "reparacion_requerida", "Reparacion_requerida"})
    private String Refaccion_requerida;

    @JsonAlias({"observaciones"})
    private String Observaciones;

    public Integer getID_Equipo() { return ID_Equipo; }
    public void setID_Equipo(Integer ID_Equipo) { this.ID_Equipo = ID_Equipo; }

    public LocalDate getFecha_diagnostico() { return Fecha_diagnostico; }
    public void setFecha_diagnostico(LocalDate fecha_diagnostico) { this.Fecha_diagnostico = fecha_diagnostico; }

    public String getEstado_base() { return Estado_base; }
    public void setEstado_base(String estado_base) { this.Estado_base = estado_base; }

    public String getProblema_detectado() { return Problema_detectado; }
    public void setProblema_detectado(String problema_detectado) { this.Problema_detectado = problema_detectado; }

    public String getRefaccion_requerida() { return Refaccion_requerida; }
    public void setRefaccion_requerida(String refaccion_requerida) { this.Refaccion_requerida = refaccion_requerida; }

    public String getObservaciones() { return Observaciones; }
    public void setObservaciones(String observaciones) { this.Observaciones = observaciones; }
}
