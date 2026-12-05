package com.example.inventarioacademicoug.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.inventarioacademicoug.R;
import com.example.inventarioacademicoug.adapters.MaterialAdapter;
import com.example.inventarioacademicoug.db.FileReporteRepository;
import com.example.inventarioacademicoug.db.IMaterialRepository;
import com.example.inventarioacademicoug.db.IReporteRepository;
import com.example.inventarioacademicoug.db.LocalPreferenciasRepository;
import com.example.inventarioacademicoug.db.SqliteMaterialRepository;
import com.example.inventarioacademicoug.helpers.AppContract;
import com.example.inventarioacademicoug.model.Material;
import com.example.inventarioacademicoug.model.PreferenciasResponsable;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla 3: listado de materiales con búsqueda y filtro por categoría (RF-04).
 * - Toque en un elemento -> DetalleItemActivity (Intent explícito con EXTRA_MATERIAL_ID).
 * - FAB (+) -> FormularioItemActivity en modo creación.
 * - Botón inferior -> genera reporte .txt y lo comparte con Intent implícito (ACTION_SEND).
 */
public class ListaItemsActivity extends AppCompatActivity {

    private TextInputEditText edtBuscarMaterial;
    private Spinner spnFiltroCategoria;
    private TextView tvContadorMateriales;
    private TextView tvListaVacia;
    private ListView lvMateriales;
    private MaterialButton btnGenerarReporte;
    private FloatingActionButton fabAgregarMaterial;

    private IMaterialRepository materialRepository;
    private MaterialAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_lista_items);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        materialRepository = new SqliteMaterialRepository(this);
        inicializarVistas();
        configurarToolbar();
        configurarSpinnerFiltro();
        configurarLista();
        configurarEventos();

        // Si se llega desde el botón "Reportes" del menú principal, se genera el reporte de inmediato.
        if (savedInstanceState == null
                && getIntent().getBooleanExtra(AppContract.EXTRA_GENERAR_REPORTE, false)) {
            generarYCompartirReporte();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Se recarga al volver del formulario o del detalle (nuevo, editado o eliminado).
        cargarMateriales();
    }

    private void inicializarVistas() {
        edtBuscarMaterial = findViewById(R.id.edtBuscarMaterial);
        spnFiltroCategoria = findViewById(R.id.spnFiltroCategoria);
        tvContadorMateriales = findViewById(R.id.tvContadorMateriales);
        tvListaVacia = findViewById(R.id.tvListaVacia);
        lvMateriales = findViewById(R.id.lvMateriales);
        btnGenerarReporte = findViewById(R.id.btnGenerarReporte);
        fabAgregarMaterial = findViewById(R.id.fabAgregarMaterial);
    }

    private void configurarToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.topAppBarLista);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void configurarSpinnerFiltro() {
        ArrayAdapter<CharSequence> filtroAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.filtros_categoria,
                android.R.layout.simple_spinner_item
        );
        filtroAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnFiltroCategoria.setAdapter(filtroAdapter);
    }

    private void configurarLista() {
        adapter = new MaterialAdapter(this);
        lvMateriales.setAdapter(adapter);
    }

    private void configurarEventos() {
        // Búsqueda en vivo por nombre o categoría
        edtBuscarMaterial.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                cargarMateriales();
            }
        });

        // Filtro por categoría
        spnFiltroCategoria.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                cargarMateriales();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        // Toque en un elemento -> detalle
        lvMateriales.setOnItemClickListener((parent, view, position, id) -> {
            Material material = adapter.getItem(position);
            if (material == null) {
                return;
            }
            Intent intent = new Intent(ListaItemsActivity.this, DetalleItemActivity.class);
            intent.putExtra(AppContract.EXTRA_MATERIAL_ID, material.getId());
            startActivity(intent);
        });

        // FAB -> registrar nuevo material
        fabAgregarMaterial.setOnClickListener(v ->
                startActivity(new Intent(ListaItemsActivity.this, FormularioItemActivity.class)));

        // Reporte .txt + compartir
        btnGenerarReporte.setOnClickListener(v -> generarYCompartirReporte());
    }

    /** Aplica el texto de búsqueda (en SQLite) y la categoría elegida (en memoria). */
    private void cargarMateriales() {
        String textoBusqueda = edtBuscarMaterial.getText() != null
                ? edtBuscarMaterial.getText().toString().trim()
                : "";

        List<Material> base = textoBusqueda.isEmpty()
                ? materialRepository.obtenerTodos()
                : materialRepository.buscarPorNombreOCategoria(textoBusqueda);

        List<Material> resultado = new ArrayList<>();
        int posicionFiltro = spnFiltroCategoria.getSelectedItemPosition();
        Object filtroSeleccionado = spnFiltroCategoria.getSelectedItem();
        if (posicionFiltro > 0 && filtroSeleccionado != null) {
            String categoriaFiltro = filtroSeleccionado.toString().trim();
            for (Material m : base) {
                if (m.getCategoria() != null && m.getCategoria().trim().equalsIgnoreCase(categoriaFiltro)) {
                    resultado.add(m);
                }
            }
        } else {
            resultado.addAll(base);
        }

        adapter.actualizar(resultado);
        tvContadorMateriales.setText(getResources().getQuantityString(
                R.plurals.contador_materiales, resultado.size(), resultado.size()));
        actualizarEstadoVacio(resultado.isEmpty(), textoBusqueda, posicionFiltro);
    }

    private void actualizarEstadoVacio(boolean listaVacia, String textoBusqueda, int posicionFiltro) {
        if (!listaVacia) {
            tvListaVacia.setVisibility(View.GONE);
            lvMateriales.setVisibility(View.VISIBLE);
            return;
        }
        boolean hayFiltros = !textoBusqueda.isEmpty() || posicionFiltro > 0;
        tvListaVacia.setText(hayFiltros ? R.string.msg_sin_resultados : R.string.msg_lista_vacia);
        tvListaVacia.setVisibility(View.VISIBLE);
        lvMateriales.setVisibility(View.GONE);
    }

    /**
     * Construye el reporte con TODOS los materiales (no solo los filtrados), lo guarda en los
     * archivos locales (interno y externo) y abre el selector de apps con ACTION_SEND.
     */
    private void generarYCompartirReporte() {
        List<Material> materiales = materialRepository.obtenerTodos();
        if (materiales.isEmpty()) {
            Toast.makeText(this, R.string.msg_reporte_vacio, Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            IReporteRepository reporteRepository = new FileReporteRepository(this);
            PreferenciasResponsable responsable = new LocalPreferenciasRepository(this).obtener();

            String contenido = reporteRepository.construirTextoReporte(responsable, materiales);
            reporteRepository.exportarArchivosLocales(contenido);
            Toast.makeText(this, R.string.msg_reporte_generado, Toast.LENGTH_SHORT).show();

            Intent enviar = new Intent(Intent.ACTION_SEND);
            enviar.setType("text/plain");
            enviar.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.asunto_reporte));
            enviar.putExtra(Intent.EXTRA_TEXT, contenido);
            startActivity(Intent.createChooser(enviar, getString(R.string.titulo_compartir_reporte)));
        } catch (IOException e) {
            Toast.makeText(this, R.string.msg_error_reporte, Toast.LENGTH_LONG).show();
        }
    }
}
