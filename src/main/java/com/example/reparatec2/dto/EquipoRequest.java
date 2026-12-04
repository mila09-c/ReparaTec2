package com.example.reparatec2.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class EquipoRequest {

    @JsonAlias({"codigo_inventario"})
    @NotBlank(message = "El código de inventario es obligatorio")
    @Size(max = 60, message = "El código de inventario no debe exceder 60 caracteres")
    private String Codigo_inventario;

    @JsonAlias({"marca"})
    @NotBlank(message = "La marca es obligatoria")
    @Size(max = 80, message = "La marca no debe exceder 80 caracteres")
    private String Marca;

    @JsonAlias({"modelo"})
    @NotBlank(message = "El modelo es obligatorio")
    @Size(max = 80, message = "El modelo no debe exceder 80 caracteres")
    private String Modelo;

    @JsonAlias({"numero_de_serie"})
    @NotBlank(message = "El número de serie es obligatorio")
    @Size(max = 100, message = "El número de serie no debe exceder 100 caracteres")
    private String Numero_de_serie;

    @JsonAlias({"procesador"})
    @Size(max = 100, message = "El procesador no debe exceder 100 caracteres")
    private String Procesador;

    @JsonAlias({"memoria_ram"})
    @Size(max = 50, message = "La memoria RAM no debe exceder 50 caracteres")
    private String Memoria_ram;

    @JsonAlias({"capacidad_almacenamiento"})
    @Size(max = 50, message = "La capacidad de almacenamiento no debe exceder 50 caracteres")
    private String Capacidad_almacenamiento;

    @JsonAlias({"sistema_operativo"})
    @Size(max = 80, message = "El sistema operativo no debe exceder 80 caracteres")
    private String Sistema_operativo;

    @JsonAlias({"perfil_rendimiento"})
    @NotBlank(message = "El perfil de rendimiento es obligatorio")
    @Size(max = 80, message = "El perfil de rendimiento no debe exceder 80 caracteres")
    private String Perfil_rendimiento;

    @JsonAlias({"fecha_registro"})
    @NotNull(message = "La fecha de registro es obligatoria")
    private LocalDate Fecha_registro;

    @JsonAlias({"estado_equipo"})
    @NotBlank(message = "El estado del equipo es obligatorio")
    @Size(max = 50, message = "El estado del equipo no debe exceder 50 caracteres")
    private String Estado_equipo;

    @JsonAlias({"id_categoria"})
    @NotNull(message = "La categoría es obligatoria")
    private Integer ID_Categoria;

    @JsonAlias({"id_donacion"})
    private Integer ID_Donacion;

    public String getCodigo_inventario() { return Codigo_inventario; }
    public void setCodigo_inventario(String codigo_inventario) { this.Codigo_inventario = codigo_inventario; }

    public String getMarca() { return Marca; }
    public void setMarca(String marca) { this.Marca = marca; }

    public String getModelo() { return Modelo; }
    public void setModelo(String modelo) { this.Modelo = modelo; }

    public String getNumero_de_serie() { return Numero_de_serie; }
    public void setNumero_de_serie(String numero_de_serie) { this.Numero_de_serie = numero_de_serie; }

    public String getProcesador() { return Procesador; }
    public void setProcesador(String procesador) { this.Procesador = procesador; }

    public String getMemoria_ram() { return Memoria_ram; }
    public void setMemoria_ram(String memoria_ram) { this.Memoria_ram = memoria_ram; }

    public String getCapacidad_almacenamiento() { return Capacidad_almacenamiento; }
    public void setCapacidad_almacenamiento(String capacidad_almacenamiento) { this.Capacidad_almacenamiento = capacidad_almacenamiento; }

    public String getSistema_operativo() { return Sistema_operativo; }
    public void setSistema_operativo(String sistema_operativo) { this.Sistema_operativo = sistema_operativo; }

    public String getPerfil_rendimiento() { return Perfil_rendimiento; }
    public void setPerfil_rendimiento(String perfil_rendimiento) { this.Perfil_rendimiento = perfil_rendimiento; }

    public LocalDate getFecha_registro() { return Fecha_registro; }
    public void setFecha_registro(LocalDate fecha_registro) { this.Fecha_registro = fecha_registro; }

    public String getEstado_equipo() { return Estado_equipo; }
    public void setEstado_equipo(String estado_equipo) { this.Estado_equipo = estado_equipo; }

    public Integer getID_Categoria() { return ID_Categoria; }
    public void setID_Categoria(Integer ID_Categoria) { this.ID_Categoria = ID_Categoria; }

    public Integer getID_Donacion() { return ID_Donacion; }
    public void setID_Donacion(Integer ID_Donacion) { this.ID_Donacion = ID_Donacion; }
}
