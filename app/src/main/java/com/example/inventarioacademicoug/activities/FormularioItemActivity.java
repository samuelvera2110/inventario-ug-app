package com.example.inventarioacademicoug.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.inventarioacademicoug.R;
import com.example.inventarioacademicoug.db.IMaterialRepository;
import com.example.inventarioacademicoug.db.SqliteMaterialRepository;
import com.example.inventarioacademicoug.helpers.AppContract;
import com.example.inventarioacademicoug.model.Material;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class FormularioItemActivity extends AppCompatActivity {

    private TextInputLayout tilNombreMaterial;
    private TextInputLayout tilCantidadMaterial;
    private TextInputLayout tilUbicacionMaterial;
    private TextInputLayout tilObservacionMaterial;

    private TextInputEditText edtNombreMaterial;
    private TextInputEditText edtCantidadMaterial;
    private TextInputEditText edtUbicacionMaterial;
    private TextInputEditText edtObservacionMaterial;

    private Spinner spnCategoriaMaterial;
    private TextView tvErrorCategoria;
    private MaterialButton btnGuardarMaterial;
    private MaterialButton btnCancelarFormulario;

    private IMaterialRepository materialRepository;
    private boolean modoEdicion = false;
    private int materialIdEdicion = -1;
    private String fechaRegistroOriginal = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_formulario_item);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainFormularioItem), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        materialRepository = new SqliteMaterialRepository(this);
        inicializarVistas();
        configurarToolbar();
        configurarSpinnerCategorias();
        leerModoYDatosIntent();
        configurarEventos();
    }

    private void inicializarVistas() {
        tilNombreMaterial = findViewById(R.id.tilNombreMaterial);
        tilCantidadMaterial = findViewById(R.id.tilCantidadMaterial);
        tilUbicacionMaterial = findViewById(R.id.tilUbicacionMaterial);
        tilObservacionMaterial = findViewById(R.id.tilObservacionMaterial);

        edtNombreMaterial = findViewById(R.id.edtNombreMaterial);
        edtCantidadMaterial = findViewById(R.id.edtCantidadMaterial);
        edtUbicacionMaterial = findViewById(R.id.edtUbicacionMaterial);
        edtObservacionMaterial = findViewById(R.id.edtObservacionMaterial);

        spnCategoriaMaterial = findViewById(R.id.spnCategoriaMaterial);
        tvErrorCategoria = findViewById(R.id.tvErrorCategoria);
        btnGuardarMaterial = findViewById(R.id.btnGuardarMaterial);
        btnCancelarFormulario = findViewById(R.id.btnCancelarFormulario);
    }

    private void configurarToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.topAppBarFormulario);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void configurarSpinnerCategorias() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.categorias_material,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnCategoriaMaterial.setAdapter(adapter);
    }

    private void leerModoYDatosIntent() {
        Intent intent = getIntent();
        if (intent != null) {
            modoEdicion = intent.getBooleanExtra(AppContract.EXTRA_MODO_EDICION, false);
            materialIdEdicion = intent.getIntExtra(AppContract.EXTRA_MATERIAL_ID, -1);
        }

        MaterialToolbar toolbar = findViewById(R.id.topAppBarFormulario);
        if (modoEdicion && materialIdEdicion > 0) {
            toolbar.setTitle(R.string.titulo_editar_material);
            btnGuardarMaterial.setText(R.string.btn_actualizar_material);
            cargarMaterialExistente(materialIdEdicion);
        } else {
            modoEdicion = false;
            toolbar.setTitle(R.string.titulo_registrar_material);
            btnGuardarMaterial.setText(R.string.btn_guardar_material);
        }
    }

    private void cargarMaterialExistente(int id) {
        Material material = materialRepository.obtenerPorId(id);
        if (material == null) {
            Toast.makeText(this, R.string.msg_error_cargar_material, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        fechaRegistroOriginal = material.getFechaRegistro();
        edtNombreMaterial.setText(material.getNombre());
        edtCantidadMaterial.setText(String.valueOf(material.getCantidad()));
        edtUbicacionMaterial.setText(material.getUbicacion() != null ? material.getUbicacion() : "");
        edtObservacionMaterial.setText(material.getObservacion() != null ? material.getObservacion() : "");

        if (material.getCategoria() != null) {
            for (int i = 0; i < spnCategoriaMaterial.getCount(); i++) {
                Object item = spnCategoriaMaterial.getItemAtPosition(i);
                if (item != null && item.toString().equalsIgnoreCase(material.getCategoria().trim())) {
                    spnCategoriaMaterial.setSelection(i);
                    break;
                }
            }
        }
    }

    private void configurarEventos() {
        btnGuardarMaterial.setOnClickListener(v -> guardarMaterial());
        btnCancelarFormulario.setOnClickListener(v -> finish());
    }

    private void guardarMaterial() {
        limpiarErrores();

        String nombre = texto(edtNombreMaterial);
        String cantidadTexto = texto(edtCantidadMaterial);
        String ubicacion = texto(edtUbicacionMaterial);
        String observacion = texto(edtObservacionMaterial);

        int posicionCategoria = spnCategoriaMaterial.getSelectedItemPosition();
        Object categoriaSeleccionadaObj = spnCategoriaMaterial.getSelectedItem();
        String categoria = categoriaSeleccionadaObj != null ? categoriaSeleccionadaObj.toString().trim() : "";

        boolean esValido = true;

        if (nombre.isEmpty()) {
            tilNombreMaterial.setError(getString(R.string.error_nombre_requerido));
            esValido = false;
        }

        if (posicionCategoria <= 0 || categoria.isEmpty()) {
            tvErrorCategoria.setText(R.string.error_categoria_requerida);
            tvErrorCategoria.setVisibility(View.VISIBLE);
            esValido = false;
        }

        int cantidad = 0;
        if (cantidadTexto.isEmpty()) {
            tilCantidadMaterial.setError(getString(R.string.error_cantidad_invalida));
            esValido = false;
        } else {
            try {
                cantidad = Integer.parseInt(cantidadTexto);
                if (cantidad <= 0) {
                    tilCantidadMaterial.setError(getString(R.string.error_cantidad_invalida));
                    esValido = false;
                }
            } catch (NumberFormatException e) {
                tilCantidadMaterial.setError(getString(R.string.error_cantidad_invalida));
                esValido = false;
            }
        }

        if (!esValido) {
            return;
        }

        if (modoEdicion) {
            Material materialActualizado = Material.builder()
                    .id(materialIdEdicion)
                    .nombre(nombre)
                    .categoria(categoria)
                    .cantidad(cantidad)
                    .ubicacion(ubicacion)
                    .observacion(observacion)
                    .fechaRegistro(fechaRegistroOriginal)
                    .build();

            boolean actualizado = materialRepository.actualizar(materialActualizado);
            if (actualizado) {
                Toast.makeText(this, R.string.msg_material_actualizado, Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, R.string.msg_error_guardar_material, Toast.LENGTH_SHORT).show();
            }
        } else {
            String fechaActual = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());
            Material nuevoMaterial = new Material(
                    nombre,
                    categoria,
                    cantidad,
                    ubicacion,
                    observacion,
                    fechaActual
            );

            long nuevoId = materialRepository.crear(nuevoMaterial);
            if (nuevoId > 0) {
                Toast.makeText(this, R.string.msg_material_guardado, Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, R.string.msg_error_guardar_material, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void limpiarErrores() {
        tilNombreMaterial.setError(null);
        tilCantidadMaterial.setError(null);
        tvErrorCategoria.setText(null);
        tvErrorCategoria.setVisibility(View.GONE);
    }

    private String texto(TextInputEditText editText) {
        return editText != null && editText.getText() != null
                ? editText.getText().toString().trim()
                : "";
    }
}