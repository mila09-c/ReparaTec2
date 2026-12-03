package com.example.reparatec2.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class SolicitudRequest {

    @JsonAlias({"id_beneficiario"})
    @NotNull(message = "El beneficiario es obligatorio")
    private Integer ID_Beneficiario;

    @JsonAlias({"fecha_solicitud"})
    @NotNull(message = "La fecha de solicitud es obligatoria")
    private LocalDate Fecha_solicitud;

    @JsonAlias({"prioridad"})
    @NotBlank(message = "La prioridad es obligatoria")
    @Size(max = 30)
    private String Prioridad;

    @JsonAlias({"estado"})
    @NotBlank(message = "El estado es obligatorio")
    @Size(max = 30)
    private String Estado;

    @JsonAlias({"motivo"})
    @NotBlank(message = "El motivo es obligatorio")
    private String Motivo;

    @JsonAlias({"uso_destinado"})
    @NotBlank(message = "El uso destinado es obligatorio")
    private String Uso_destinado;

    @JsonAlias({"observaciones"})
    private String Observaciones;

    public Integer getID_Beneficiario() { return ID_Beneficiario; }
    public void setID_Beneficiario(Integer ID_Beneficiario) { this.ID_Beneficiario = ID_Beneficiario; }

    public LocalDate getFecha_solicitud() { return Fecha_solicitud; }
    public void setFecha_solicitud(LocalDate fecha_solicitud) { this.Fecha_solicitud = fecha_solicitud; }

    public String getPrioridad() { return Prioridad; }
    public void setPrioridad(String prioridad) { this.Prioridad = prioridad; }

    public String getEstado() { return Estado; }
    public void setEstado(String estado) { this.Estado = estado; }

    public String getMotivo() { return Motivo; }
    public void setMotivo(String motivo) { this.Motivo = motivo; }

    public String getUso_destinado() { return Uso_destinado; }
    public void setUso_destinado(String uso_destinado) { this.Uso_destinado = uso_destinado; }

    public String getObservaciones() { return Observaciones; }
    public void setObservaciones(String observaciones) { this.Observaciones = observaciones; }
}
