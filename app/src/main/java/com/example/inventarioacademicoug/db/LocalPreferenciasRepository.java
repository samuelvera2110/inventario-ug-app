package com.example.inventarioacademicoug.db;

import com.example.inventarioacademicoug.model.PreferenciasResponsable;
import static com.example.inventarioacademicoug.helpers.AppContract.*;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.lifecycle.viewmodel.CreationExtras;

public class LocalPreferenciasRepository implements IPreferenciasRepository{
    private final SharedPreferences sharedPreferences;
    public LocalPreferenciasRepository(Context context)
    {
        this.sharedPreferences = context.getApplicationContext().getSharedPreferences(PREFS_NAME,
                Context.MODE_PRIVATE);
    }
    @Override
    public void guardar(PreferenciasResponsable preferenciasResponsable) {
        sharedPreferences.edit()
                .putString(KEY_RESPONSABLE, preferenciasResponsable.getResponsable())
                .putString(KEY_FACULTAD, preferenciasResponsable.getFacultadArea())
                .putString(KEY_PERIODO, preferenciasResponsable.getPeriodoAcademico())
                .apply();
    }

    @Override
    public PreferenciasResponsable obtener() {
        return PreferenciasResponsable.builder()
                .responsable(sharedPreferences.getString(KEY_RESPONSABLE, ""))
                .facultadArea(sharedPreferences.getString(KEY_FACULTAD, ""))
                .periodoAcademico(sharedPreferences.getString(KEY_PERIODO, ""))
                .build();
    }
}
