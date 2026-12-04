package com.example.reparatec2.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ReparacionRequest {

    @JsonAlias({"id_diagnostico"})
    @NotNull(message = "El diagnóstico es obligatorio")
    private Integer ID_Diagnostico;

    @JsonAlias({"id_tecnico"})
    @NotNull(message = "El técnico es obligatorio")
    private Integer ID_Tecnico;

    @JsonAlias({"fecha_inicio"})
    @NotNull(message = "La fecha de inicio es obligatoria")
    private LocalDate Fecha_inicio;

    @JsonAlias({"fecha_termino"})
    private LocalDate Fecha_termino;

    @JsonAlias({"descripcion_trabajo"})
    @NotBlank(message = "La descripción del trabajo es obligatoria")
    private String Descripcion_trabajo;

    @JsonAlias({"costo_estimado"})
    @NotNull(message = "El costo estimado es obligatorio")
    @DecimalMin(value = "0.0", message = "El costo estimado no puede ser negativo")
    private BigDecimal Costo_estimado;

    @JsonAlias({"costo_final"})
    @DecimalMin(value = "0.0", message = "El costo final no puede ser negativo")
    private BigDecimal Costo_final;

    @JsonAlias({"estado_reparacion"})
    @NotBlank(message = "El estado de reparación es obligatorio")
    @Size(max = 40)
    private String Estado_reparacion;

    public Integer getID_Diagnostico() { return ID_Diagnostico; }
    public void setID_Diagnostico(Integer ID_Diagnostico) { this.ID_Diagnostico = ID_Diagnostico; }

    public Integer getID_Tecnico() { return ID_Tecnico; }
    public void setID_Tecnico(Integer ID_Tecnico) { this.ID_Tecnico = ID_Tecnico; }

    public LocalDate getFecha_inicio() { return Fecha_inicio; }
    public void setFecha_inicio(LocalDate fecha_inicio) { this.Fecha_inicio = fecha_inicio; }

    public LocalDate getFecha_termino() { return Fecha_termino; }
    public void setFecha_termino(LocalDate fecha_termino) { this.Fecha_termino = fecha_termino; }

    public String getDescripcion_trabajo() { return Descripcion_trabajo; }
    public void setDescripcion_trabajo(String descripcion_trabajo) { this.Descripcion_trabajo = descripcion_trabajo; }

    public BigDecimal getCosto_estimado() { return Costo_estimado; }
    public void setCosto_estimado(BigDecimal costo_estimado) { this.Costo_estimado = costo_estimado; }

    public BigDecimal getCosto_final() { return Costo_final; }
    public void setCosto_final(BigDecimal costo_final) { this.Costo_final = costo_final; }

    public String getEstado_reparacion() { return Estado_reparacion; }
    public void setEstado_reparacion(String estado_reparacion) { this.Estado_reparacion = estado_reparacion; }
}
