package com.example.inventarioacademicoug.db;

import com.example.inventarioacademicoug.model.Material;
import com.example.inventarioacademicoug.model.PreferenciasResponsable;

import java.io.IOException;
import java.util.List;

public interface IReporteRepository {
    String construirTextoReporte(PreferenciasResponsable responsable, List<Material> materiales)
            throws IOException;
    void exportarArchivosLocales(String contenido) throws IOException;
}
