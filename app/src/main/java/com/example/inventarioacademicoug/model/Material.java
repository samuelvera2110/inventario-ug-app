package com.example.inventarioacademicoug.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Material {
    private int id;
    private String nombre;
    private String categoria;
    private int cantidad;
    private String ubicacion;
    private String observacion;
    private String fechaRegistro;

    //TODO: Constructor para inserción SQLite con id autogenerado
    public Material(String nombre, String categoria, int cantidad,
                    String ubicacion, String observacion, String fechaRegistro)
    {
        this.nombre = nombre;
        this.categoria = categoria;
        this.cantidad = cantidad;
        this.ubicacion = ubicacion;
        this.observacion = observacion;
        this.fechaRegistro = fechaRegistro;
    }

}
