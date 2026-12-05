package com.example.inventarioacademicoug.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.inventarioacademicoug.MainActivity;
import com.example.inventarioacademicoug.R;
import com.example.inventarioacademicoug.db.IPreferenciasRepository;
import com.example.inventarioacademicoug.db.LocalPreferenciasRepository;
import com.example.inventarioacademicoug.model.PreferenciasResponsable;

public class PreferenciasActivity extends AppCompatActivity {

    private EditText edtResponsable;
    private EditText edtFacultadArea;
    private EditText edtPeriodoAcademico;
    private Button btnGuardarPreferencias;
    private IPreferenciasRepository preferenciasRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_preferencias);

        View mainView = findViewById(R.id.main);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        preferenciasRepository = new LocalPreferenciasRepository(this);
        initViews();
        configurarBottomNav();
        cargarPreferenciasGuardadas();

        btnGuardarPreferencias.setOnClickListener(v -> guardarPreferencias());
    }

    private void initViews() {
        edtResponsable = findViewById(R.id.edtResponsable);
        edtFacultadArea = findViewById(R.id.edtFacultadArea);
        edtPeriodoAcademico = findViewById(R.id.edtPeriodoAcademico);
        btnGuardarPreferencias = findViewById(R.id.btnGuardarPreferencias);
    }

    private void configurarBottomNav() {
        LinearLayout btnNavInicio = findViewById(R.id.btnNavInicio);
        LinearLayout btnNavPreferencias = findViewById(R.id.btnNavPreferencias);

        if (btnNavInicio != null) {
            btnNavInicio.setOnClickListener(v -> {
                Intent intent = new Intent(this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });
        }

        if (btnNavPreferencias != null) {
            btnNavPreferencias.setOnClickListener(v -> {
                // Ya estamos en PreferenciasActivity
            });
        }
    }

    private void cargarPreferenciasGuardadas() {
        PreferenciasResponsable prefs = preferenciasRepository.obtener();
        if (prefs != null) {
            if (prefs.getResponsable() != null) {
                edtResponsable.setText(prefs.getResponsable());
            }
            if (prefs.getFacultadArea() != null) {
                edtFacultadArea.setText(prefs.getFacultadArea());
            }
            if (prefs.getPeriodoAcademico() != null) {
                edtPeriodoAcademico.setText(prefs.getPeriodoAcademico());
            }
        }
    }

    private void guardarPreferencias() {
        String responsable = edtResponsable.getText().toString().trim();
        String facultadArea = edtFacultadArea.getText().toString().trim();
        String periodo = edtPeriodoAcademico.getText().toString().trim();

        if (TextUtils.isEmpty(responsable)) {
            edtResponsable.setError(getString(R.string.error_responsable_requerido));
            edtResponsable.requestFocus();
            return;
        }

        PreferenciasResponsable nuevasPrefs = PreferenciasResponsable.builder()
                .responsable(responsable)
                .facultadArea(facultadArea)
                .periodoAcademico(periodo)
                .build();

        preferenciasRepository.guardar(nuevasPrefs);
        Toast.makeText(this, getString(R.string.msg_preferencias_guardadas), Toast.LENGTH_SHORT).show();
        finish();
    }
}