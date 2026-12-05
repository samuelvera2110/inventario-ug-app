package com.example.inventarioacademicoug.activities;

import android.content.Intent;
import android.os.Bundle;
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
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Pantalla 4: detalle de un material (RF-05).
 * - "Editar registro" abre FormularioItemActivity en modo edición (RF-06).
 * - "Eliminar registro" pide confirmación con un AlertDialog antes de borrar (RF-07).
 */
public class DetalleItemActivity extends AppCompatActivity {

    private TextView tvDetalleId;
    private TextView tvDetalleNombre;
    private TextView tvDetalleCategoria;
    private TextView tvDetalleCantidad;
    private TextView tvDetalleUbicacion;
    private TextView tvDetalleObservaciones;
    private TextView tvDetalleFecha;
    private MaterialButton btnEditarRegistro;
    private MaterialButton btnEliminarRegistro;

    private IMaterialRepository materialRepository;
    private int materialId = -1;
    private Material material;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detalle_item);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        materialRepository = new SqliteMaterialRepository(this);
        inicializarVistas();
        configurarToolbar();

        materialId = getIntent().getIntExtra(AppContract.EXTRA_MATERIAL_ID, -1);
        if (materialId <= 0) {
            Toast.makeText(this, R.string.msg_material_no_encontrado, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        configurarEventos();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Se recarga al volver del formulario para reflejar los cambios de la edición.
        if (materialId > 0) {
            cargarMaterial();
        }
    }

    private void inicializarVistas() {
        tvDetalleId = findViewById(R.id.tvDetalleId);
        tvDetalleNombre = findViewById(R.id.tvDetalleNombre);
        tvDetalleCategoria = findViewById(R.id.tvDetalleCategoria);
        tvDetalleCantidad = findViewById(R.id.tvDetalleCantidad);
        tvDetalleUbicacion = findViewById(R.id.tvDetalleUbicacion);
        tvDetalleObservaciones = findViewById(R.id.tvDetalleObservaciones);
        tvDetalleFecha = findViewById(R.id.tvDetalleFecha);
        btnEditarRegistro = findViewById(R.id.btnEditarRegistro);
        btnEliminarRegistro = findViewById(R.id.btnEliminarRegistro);
    }

    private void configurarToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.topAppBarDetalle);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void configurarEventos() {
        btnEditarRegistro.setOnClickListener(v -> abrirEdicion());
        btnEliminarRegistro.setOnClickListener(v -> mostrarDialogoEliminar());
    }

    private void cargarMaterial() {
        material = materialRepository.obtenerPorId(materialId);
        if (material == null) {
            Toast.makeText(this, R.string.msg_material_no_encontrado, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvDetalleId.setText(String.valueOf(material.getId()));
        tvDetalleNombre.setText(material.getNombre());
        tvDetalleCategoria.setText(material.getCategoria());
        tvDetalleCantidad.setText(String.valueOf(material.getCantidad()));
        tvDetalleUbicacion.setText(valorOPorDefecto(material.getUbicacion(), R.string.val_sin_ubicacion));
        tvDetalleObservaciones.setText(valorOPorDefecto(material.getObservacion(), R.string.val_sin_observaciones));
        tvDetalleFecha.setText(material.getFechaRegistro());
    }

    private String valorOPorDefecto(String valor, int recursoPorDefecto) {
        return (valor == null || valor.trim().isEmpty())
                ? getString(recursoPorDefecto)
                : valor.trim();
    }

    /** Reutiliza el formulario del compañero en modo edición. */
    private void abrirEdicion() {
        Intent intent = new Intent(this, FormularioItemActivity.class);
        intent.putExtra(AppContract.EXTRA_MODO_EDICION, true);
        intent.putExtra(AppContract.EXTRA_MATERIAL_ID, materialId);
        startActivity(intent);
    }

    private void mostrarDialogoEliminar() {
        if (material == null) {
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialogo_eliminar_titulo)
                .setMessage(getString(R.string.dialogo_eliminar_mensaje, material.getNombre()))
                .setPositiveButton(R.string.btn_confirmar_eliminar, (dialog, which) -> eliminarMaterial())
                .setNegativeButton(R.string.btn_cancelar_dialogo, null)
                .show();
    }

    private void eliminarMaterial() {
        boolean eliminado = materialRepository.eliminar(materialId);
        if (eliminado) {
            Toast.makeText(this, R.string.msg_material_eliminado, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, R.string.msg_error_eliminar_material, Toast.LENGTH_SHORT).show();
        }
    }
}
