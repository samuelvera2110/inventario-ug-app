package com.example.inventarioacademicoug.db;

import com.example.inventarioacademicoug.model.PreferenciasResponsable;

public interface IPreferenciasRepository {
    void guardar(PreferenciasResponsable preferenciasResponsable);
    PreferenciasResponsable obtener();
}
