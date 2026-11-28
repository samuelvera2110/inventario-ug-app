package com.example.inventarioacademicoug.db;

import com.example.inventarioacademicoug.model.Material;

import java.util.List;

public interface IMaterialRepository {
    long crear(Material material);
    List<Material> obtenerTodos();
    Material obtenerPorId(int id);
    List<Material> buscarPorNombreOCategoria(String filtro);
    boolean actualizar(Material material);
    boolean eliminar(int id);
}
