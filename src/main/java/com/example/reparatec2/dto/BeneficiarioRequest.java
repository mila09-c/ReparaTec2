package com.example.reparatec2.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class BeneficiarioRequest {

    @JsonAlias({"tipo_beneficiario"})
    @NotBlank(message = "El tipo de beneficiario es obligatorio")
    @Size(max = 80)
    private String Tipo_beneficiario;

    @JsonAlias({"institucion"})
    @NotBlank(message = "La institución o nombre es obligatorio")
    @Size(max = 150)
    private String Institucion;

    @JsonAlias({"necesidad_tecnologica"})
    @NotBlank(message = "La necesidad tecnológica es obligatoria")
    private String Necesidad_tecnologica;

    public String getTipo_beneficiario() { return Tipo_beneficiario; }
    public void setTipo_beneficiario(String tipo_beneficiario) { this.Tipo_beneficiario = tipo_beneficiario; }

    public String getInstitucion() { return Institucion; }
    public void setInstitucion(String institucion) { this.Institucion = institucion; }

    public String getNecesidad_tecnologica() { return Necesidad_tecnologica; }
    public void setNecesidad_tecnologica(String necesidad_tecnologica) { this.Necesidad_tecnologica = necesidad_tecnologica; }
}