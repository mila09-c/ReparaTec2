package com.example.reparatec2.dto;

public class DonadorRequest {

    private String tipo_donador;
    private String direccion;

    public String getTipo_donador() {
        return tipo_donador;
    }

    public void setTipo_donador(String tipo_donador) {
        this.tipo_donador = tipo_donador;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }
}