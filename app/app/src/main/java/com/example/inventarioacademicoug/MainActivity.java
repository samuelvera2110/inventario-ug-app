package com.example.inventarioacademicoug;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.inventarioacademicoug.activities.FormularioItemActivity;
import com.example.inventarioacademicoug.activities.ListaItemsActivity;
import com.example.inventarioacademicoug.activities.PreferenciasActivity;
import com.example.inventarioacademicoug.db.LocalPreferenciasRepository;
import com.example.inventarioacademicoug.db.SqliteMaterialRepository;
import com.example.inventarioacademicoug.helpers.AppContract;
import com.example.inventarioacademicoug.model.PreferenciasResponsable;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        LinearLayout layoutSplash = findViewById(R.id.layoutSplash);
        ImageView imgLogoSplash = findViewById(R.id.imgLogoSplash);
        TextView tvTextoSplash = findViewById(R.id.tvTextoSplash);
        if (savedInstanceState == null) {
            Animation entrada = AnimationUtils.loadAnimation(this, R.anim.splash_animation);
            imgLogoSplash.startAnimation(entrada);
            tvTextoSplash.startAnimation(entrada);
            new Handler(Looper.getMainLooper()).postDelayed(() ->
                    layoutSplash.animate().alpha(0f).setDuration(400)
                            .withEndAction(() -> layoutSplash.setVisibility(View.GONE))
                            .start(), 1800);
        } else {
            layoutSplash.setVisibility(View.GONE);
        }

        View btnRegistrarMaterial = findViewById(R.id.btnRegistrarMaterial);
        if (btnRegistrarMaterial != null) {
            btnRegistrarMaterial.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, FormularioItemActivity.class);
                startActivity(intent);
            });
        }

        View btnIrInventario = findViewById(R.id.btnIrInventario);
        if (btnIrInventario != null) {
            btnIrInventario.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, ListaItemsActivity.class);
                startActivity(intent);
            });
        }

        View btnVerReporte = findViewById(R.id.btnVerReporte);
        if (btnVerReporte != null) {
            btnVerReporte.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, ListaItemsActivity.class);
                intent.putExtra(AppContract.EXTRA_GENERAR_REPORTE, true);
                startActivity(intent);
            });
        }

        View btnPreferencias = findViewById(R.id.btnPreferencias);
        if (btnPreferencias != null) {
            btnPreferencias.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, PreferenciasActivity.class);
                startActivity(intent);
            });
        }

        /* TODO EQUIPO (SOLO DESARROLLO): Precarga 10 materiales de prueba desde
-  res/raw/datos.json si la BD está vacía para que puedan probar sus
-  pantallas sin llenar formularios a mano.
-  IMPORTANTE: Comentar esta línea antes de generar el APK final y grabar
-   el video de entrega para demostrar el registro desde cero.
        */
        //DatabaseSeeder.precargarSiEstaVacia(this, new SqliteMaterialRepository(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        int totalMateriales = new SqliteMaterialRepository(this).obtenerTodos().size();
        PreferenciasResponsable prefs = new LocalPreferenciasRepository(this).obtener();

        TextView tvConteoMats = findViewById(R.id.tvConteoMateriales);
        TextView tvResponsable = findViewById(R.id.tvNombreResponsable);
        tvConteoMats.setText(String.valueOf(totalMateriales));

        String nombreResponsable = (prefs != null) ? prefs.getResponsable() : null;
        if (nombreResponsable != null && !nombreResponsable.trim().isEmpty()) {
            tvResponsable.setText(nombreResponsable);
        } else {
            tvResponsable.setText(R.string.val_sin_responsable);
        }
    }
}