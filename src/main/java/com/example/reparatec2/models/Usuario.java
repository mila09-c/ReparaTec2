package com.example.reparatec2.models;

public class Usuario {
    private int id;
    private String nombre;
    private String correo;
    private String rol;
    private String estado;
    private String contrasenaHash;

    public Usuario(int id, String nombre, String correo, String rol, String estado) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.rol = rol;
        this.estado = estado;
    }

    public Usuario(int id, String nombre, String correo, String contrasenaHash, String estado, String rol) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.contrasenaHash = contrasenaHash;
        this.estado = estado;
        this.rol = rol;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public String getRol() { return rol; }
    public String getEstado() { return estado; }
    public String getContrasenaHash() { return contrasenaHash; }
}