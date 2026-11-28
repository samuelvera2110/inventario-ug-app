package com.example.inventarioacademicoug.db;

import static com.example.inventarioacademicoug.helpers.AppContract.*;

import android.content.Context;

import com.example.inventarioacademicoug.R;
import com.example.inventarioacademicoug.model.Material;
import com.example.inventarioacademicoug.model.PreferenciasResponsable;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FileReporteRepository implements IReporteRepository {
    private final Context context;

    public FileReporteRepository(Context context) {
        this.context = context.getApplicationContext();
    }

    @Override
    public String construirTextoReporte(PreferenciasResponsable responsable, List<Material> materiales) throws IOException {
        StringBuilder detalle = new StringBuilder();
        String fechaEmision = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                .format(new Date());

        int totalUnidades = 0;
        for (Material m : materiales) {
            totalUnidades += m.getCantidad();
        }

        if (materiales.isEmpty()) {
            detalle.append("No existen materiales que mostrar.").append(System.lineSeparator());
        } else {
            for (int i = 0; i < materiales.size(); i++) {
                Material m = materiales.get(i);
                detalle.append(String.format(Locale.getDefault(),
                        "%d. [%s] %s%n   - Cantidad: %d%n   - Ubicación: %s%n   - Observación: %s%n   - Registro: %s%n%n",
                        i + 1,
                        m.getCategoria(), m.getNombre(), m.getCantidad(),
                        valorVacio(m.getUbicacion()), valorVacio(m.getObservacion()),
                        m.getFechaRegistro()
                ));
            }
        }

        String plantilla = leerPlantilla(R.raw.plantilla);
        return plantilla
                .replace("{{FECHA}}", fechaEmision)
                .replace("{{RESPONSABLE}}", valorVacio(responsable.getResponsable()))
                .replace("{{FACULTAD}}", valorVacio(responsable.getFacultadArea()))
                .replace("{{PERIODO}}", valorVacio(responsable.getPeriodoAcademico()))
                .replace("{{TOTAL_ITEMS}}", String.valueOf(materiales.size()))
                .replace("{{TOTAL_UNIDADES}}", String.valueOf(totalUnidades))
                .replace("{{DETALLE_MATERIALES}}", detalle.toString());
    }

    @Override
    public void exportarArchivosLocales(String contenido) throws IOException {

        try (PrintWriter pwInterno = new PrintWriter(
                new OutputStreamWriter(
                        context.openFileOutput(ARCHIVO_INTERNO, Context.MODE_PRIVATE),
                        StandardCharsets.UTF_8))) {
            pwInterno.print(contenido);
            pwInterno.flush();
            if (pwInterno.checkError()) {
                throw new IOException("Error al escribir el archivo interno: " + ARCHIVO_INTERNO);
            }
        }

        File dirExterno = context.getExternalFilesDir(null);
        if (dirExterno == null) {
            throw new IOException("Almacenamiento externo no disponible.");
        }
        File archivoExterno = new File(dirExterno, ARCHIVO_EXTERNO);
        try (PrintWriter pwExterno = new PrintWriter(
                new OutputStreamWriter(
                        new FileOutputStream(archivoExterno),
                        StandardCharsets.UTF_8))) {
            pwExterno.print(contenido);
            pwExterno.flush();
            if (pwExterno.checkError()) {
                throw new IOException("Error al escribir el archivo externo: " + ARCHIVO_EXTERNO);
            }
        }
    }

    private String leerPlantilla(int rawResId) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(context.getResources().openRawResource(rawResId),
                        StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                sb.append(linea).append(System.lineSeparator());
            }
        }
        return sb.toString();
    }

    private String valorVacio(String valor) {
        return (valor == null || valor.trim().isEmpty()) ? "" : valor.trim();
    }
}