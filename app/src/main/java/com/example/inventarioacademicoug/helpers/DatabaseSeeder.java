package com.example.inventarioacademicoug.helpers;

import android.content.Context;

import com.example.inventarioacademicoug.R;
import com.example.inventarioacademicoug.db.IMaterialRepository;
import com.example.inventarioacademicoug.model.Material;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class DatabaseSeeder {
    /*TODO:
    *  Eliminar la llamada de esta clase al terminar
    *  las pruebas en local
    */
    private DatabaseSeeder() {
    }

    public static void precargarSiEstaVacia(Context context, IMaterialRepository repository) {
        if (!repository.obtenerTodos().isEmpty()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(context.getResources().openRawResource(R.raw.datos),
                        StandardCharsets.UTF_8))) {

            StringBuilder jsonBuilder = new StringBuilder();
            String linea;
            while ((linea = reader.readLine()) != null) {
                jsonBuilder.append(linea);
            }

            JSONArray array = new JSONArray(jsonBuilder.toString());
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                Material material = Material.builder()
                        .nombre(obj.getString("nombre"))
                        .categoria(obj.getString("categoria"))
                        .cantidad(obj.getInt("cantidad"))
                        .ubicacion(obj.optString("ubicacion", ""))
                        .observacion(obj.optString("observacion", ""))
                        .build();
                repository.crear(material);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
