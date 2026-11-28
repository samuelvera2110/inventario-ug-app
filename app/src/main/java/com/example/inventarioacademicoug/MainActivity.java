package com.example.inventarioacademicoug;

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

import com.example.inventarioacademicoug.db.SqliteMaterialRepository;
import com.example.inventarioacademicoug.helpers.DatabaseSeeder;
import com.example.inventarioacademicoug.helpers.NavigationHelper;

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


        /* TODO EQUIPO (SOLO DESARROLLO): Precarga 10 materiales de prueba desde
        *  res/raw/datos.json si la BD está vacía para que puedan probar sus
        *  pantallas sin llenar formularios a mano.
        *  IMPORTANTE: Comentar esta línea antes de generar el APK final y grabar
        *   el video de entrega para demostrar el registro desde cero.
        */
        DatabaseSeeder.precargarSiEstaVacia(this, new SqliteMaterialRepository(this));

        NavigationHelper.configurarNavigation(this, R.id.navInicio);
    }

    @Override
    protected void onResume() {
        super.onResume();
        NavigationHelper.configurarNavigation(this, R.id.navInicio);
    }
}