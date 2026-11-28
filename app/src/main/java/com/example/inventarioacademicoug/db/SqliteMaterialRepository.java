package com.example.inventarioacademicoug.db;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.inventarioacademicoug.helpers.InventarioDbHelper;
import com.example.inventarioacademicoug.model.Material;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import static com.example.inventarioacademicoug.helpers.AppContract.MaterialEntry.*;

public class SqliteMaterialRepository implements IMaterialRepository{
    private final InventarioDbHelper dbHelper;
    public SqliteMaterialRepository(Context context)
    {
        this.dbHelper = new InventarioDbHelper(context.getApplicationContext());
    }
    @Override
    public long crear(Material material) {
        SQLiteDatabase database = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        String fecha = (material.getFechaRegistro() == null
                || material.getFechaRegistro().trim().isEmpty())
                ? new SimpleDateFormat("yyyy-MM-dd HH:mm",
                    Locale.getDefault()).format(new Date())
                : material.getFechaRegistro();
        values.put(COL_NOMBRE, material.getNombre());
        values.put(COL_CATEGORIA, material.getCategoria());
        values.put(COL_CANTIDAD, material.getCantidad());
        values.put(COL_UBICACION, material.getUbicacion());
        values.put(COL_OBSERVACION, material.getObservacion());
        values.put(COL_FECHA_REGISTRO, fecha);
        long id = database.insert(TABLE_NAME, null, values);
        database.close();
        return id;
    }

    @Override
    public List<Material> obtenerTodos() {
        List<Material> lista = new ArrayList<>();
        SQLiteDatabase database = dbHelper.getReadableDatabase();
        @SuppressLint("Recycle")
        Cursor cursor = database.query(TABLE_NAME, null, null, null
        ,null, null, COL_ID + " DESC");
        if(cursor.moveToFirst())
        {
            do
            {
                lista.add(mapearCursor(cursor));
            }
            while (cursor.moveToNext());
        }
        cursor.close();
        database.close();
        return lista;
    }

    @Override
    public Material obtenerPorId(int id) {
        SQLiteDatabase database = dbHelper.getReadableDatabase();
        Material material = null;
        @SuppressLint("Recycle")
        Cursor cursor = database.query(TABLE_NAME, null, COL_ID + " = ?",
                new String[] { String.valueOf(id) }, null, null, null);
        if(cursor.moveToFirst()){
            material = mapearCursor(cursor);
        }
        cursor.close();
        database.close();
        return material;
    }

    @Override
    public List<Material> buscarPorNombreOCategoria(String filtro) {
        List<Material> lista = new ArrayList<>();
        SQLiteDatabase database = dbHelper.getReadableDatabase();
        String pattern = "%" + filtro.trim() + "%";
        String where = COL_NOMBRE + " LIKE ? OR " + COL_CATEGORIA + " LIKE ?";
        String[] args = new String[] { pattern, pattern };
        Cursor cursor = database.query(TABLE_NAME, null, where, args, null, null,
                COL_ID + " DESC");
        if(cursor.moveToFirst()){
            do{
                lista.add(mapearCursor(cursor));
            }while (cursor.moveToNext());
        }
        cursor.close();
        database.close();
        return lista;
    }

    @Override
    public boolean actualizar(Material material) {
        SQLiteDatabase database = dbHelper.getWritableDatabase();
        var values = new ContentValues();
        values.put(COL_NOMBRE, material.getNombre());
        values.put(COL_CATEGORIA, material.getCategoria());
        values.put(COL_CANTIDAD, material.getCantidad());
        values.put(COL_UBICACION, material.getUbicacion());
        values.put(COL_OBSERVACION, material.getObservacion());
        int rows = database.update(TABLE_NAME, values, COL_ID + " = ?",
                new String[] { String.valueOf(material.getId()) });
        database.close();
        return rows > 0;
    }

    @Override
    public boolean eliminar(int id) {
        SQLiteDatabase database = dbHelper.getWritableDatabase();
        int rows = database.delete(TABLE_NAME, COL_ID + " = ?",
                new String[] { String.valueOf(id) });
        database.close();
        return rows > 0;
    }

    public Material mapearCursor(Cursor cursor){
        return Material.builder()
                .id(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)))
                .nombre(cursor.getString(cursor.getColumnIndexOrThrow(COL_NOMBRE)))
                .categoria(cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORIA)))
                .cantidad(cursor.getInt(cursor.getColumnIndexOrThrow(COL_CANTIDAD)))
                .ubicacion(cursor.getString(cursor.getColumnIndexOrThrow(COL_UBICACION)))
                .observacion(cursor.getString(cursor.getColumnIndexOrThrow(COL_OBSERVACION)))
                .fechaRegistro(cursor.getString(cursor.getColumnIndexOrThrow(COL_FECHA_REGISTRO)))
                .build();
    }
}
