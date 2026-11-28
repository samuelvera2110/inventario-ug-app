package com.example.inventarioacademicoug.helpers;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;
import static com.example.inventarioacademicoug.helpers.AppContract.MaterialEntry.*;
import static com.example.inventarioacademicoug.helpers.AppContract.*;

public class InventarioDbHelper extends SQLiteOpenHelper {
    public InventarioDbHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION, null);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        var st = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NOMBRE + " TEXT NOT NULL, " +
                COL_CATEGORIA + " TEXT NOT NULL, " +
                COL_CANTIDAD + " INTEGER NOT NULL, " +
                COL_UBICACION + " TEXT, " +
                COL_OBSERVACION + " TEXT, " +
                COL_FECHA_REGISTRO + " TEXT NOT NULL " + ");";
        sqLiteDatabase.execSQL(st);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(sqLiteDatabase);
    }
}
