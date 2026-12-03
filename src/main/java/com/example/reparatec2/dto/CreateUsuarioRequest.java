package com.example.reparatec2.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateUsuarioRequest {

    @JsonAlias({"nombre", "Nombre_Usuario"})
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no debe exceder 100 caracteres")
    private String nombre_usuario;

    @JsonAlias({"Apellido"})
    @NotBlank(message = "El apellido es obligatorio")
    @Size(max = 200, message = "El apellido no debe exceder 200 caracteres")
    private String apellido;

    @JsonAlias({"Correo"})
    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El formato del correo no es válido")
    @Size(max = 120, message = "El correo no debe exceder 120 caracteres")
    private String correo;

    @JsonAlias({"Telefono"})
    @Size(max = 25, message = "El teléfono no debe exceder 25 caracteres")
    private String telefono;

    @JsonAlias({"ID_Rol", "rol"})
    @NotNull(message = "El rol es obligatorio")
    private Integer id_rol;

    @JsonAlias({"Estado"})
    @Size(max = 20, message = "El estado no debe exceder 20 caracteres")
    private String estado;

    @JsonAlias({"Contrasena_hash", "contrasena"})
    @Size(min = 6, max = 72, message = "La contraseña debe tener entre 6 y 72 caracteres")
    private String password;

    public String getNombre_usuario() { return nombre_usuario; }
    public void setNombre_usuario(String nombre_usuario) { this.nombre_usuario = nombre_usuario; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public Integer getId_rol() { return id_rol; }
    public void setId_rol(Integer id_rol) { this.id_rol = id_rol; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}