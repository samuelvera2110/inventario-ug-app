package com.example.inventarioacademicoug.helpers;

public final class AppContract {
    private AppContract() { }
    public static final String DATABASE_NAME = "inventario_ug.db";
    public static final int DATABASE_VERSION = 1;
    public static final class MaterialEntry
    {
        public static final String TABLE_NAME = "materiales";
        public static final String COL_ID = "id";
        public static final String COL_NOMBRE = "nombre";
        public static final String COL_CATEGORIA = "categoria";
        public static final String COL_CANTIDAD = "cantidad";
        public static final String COL_UBICACION = "ubicacion";
        public static final String COL_OBSERVACION = "observacion";
        public static final String COL_FECHA_REGISTRO = "fecha_registro";
    }
    public static final String PREFS_NAME = "prefs_inventario_ug";
    public static final String KEY_RESPONSABLE = "pref_responsable";
    public static final String KEY_FACULTAD = "pref_facultad_area";
    public static final String KEY_PERIODO = "pref_periodo_academico";
    public static final String ARCHIVO_INTERNO = "resumen_interno.txt";
    public static final String ARCHIVO_EXTERNO = "reporte_inventario.txt";
    public static final String EXTRA_MATERIAL_ID = "extra_material_id";
    public static final String EXTRA_MODO_EDICION = "extra_modo_edicion";
    public static final String EXTRA_GENERAR_REPORTE = "extra_generar_reporte";
}
