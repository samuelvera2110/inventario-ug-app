package com.example.inventarioacademicoug.helpers;

import android.app.Activity;
import android.app.ActivityOptions;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.inventarioacademicoug.MainActivity;
import com.example.inventarioacademicoug.R;
import com.example.inventarioacademicoug.activities.ListaItemsActivity;
import com.example.inventarioacademicoug.activities.PreferenciasActivity;

import java.util.HashMap;
import java.util.Map;

public final class NavigationHelper {

    private static final Map<Integer, Class<? extends Activity>> DESTINOS = new HashMap<>();

    static {
        DESTINOS.put(R.id.navInicio, MainActivity.class);
        DESTINOS.put(R.id.navInventario, ListaItemsActivity.class);
        DESTINOS.put(R.id.navAjustes, PreferenciasActivity.class);
    }

    private NavigationHelper() {
    }

    public static void configurarNavigation(Activity activityActual, int activeNavId) {
        int colorActivo = ContextCompat.getColor(activityActual, R.color.ug_azul_primario);
        int colorInactivo = Color.parseColor("#757575");

        marcarItem(activityActual, R.id.imgNavInicio, R.id.tvNavInicio,
                activeNavId == R.id.navInicio ? colorActivo : colorInactivo,
                activeNavId == R.id.navInicio);

        marcarItem(activityActual, R.id.imgNavInventario, R.id.tvNavInventario,
                activeNavId == R.id.navInventario ? colorActivo : colorInactivo,
                activeNavId == R.id.navInventario);

        marcarItem(activityActual, R.id.imgNavAjustes, R.id.tvNavAjustes,
                activeNavId == R.id.navAjustes ? colorActivo : colorInactivo,
                activeNavId == R.id.navAjustes);

        for (Map.Entry<Integer, Class<? extends Activity>> entry : DESTINOS.entrySet()) {
            View itemView = activityActual.findViewById(entry.getKey());
            if (itemView != null) {
                Class<? extends Activity> destino = entry.getValue();
                itemView.setOnClickListener(v -> {
                    if (activityActual.getClass().equals(destino)) {
                        return;
                    }
                    Intent intent = new Intent(activityActual, destino);
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    ActivityOptions opciones = ActivityOptions.makeCustomAnimation(activityActual, 0, 0);
                    activityActual.startActivity(intent, opciones.toBundle());
                });
            }
        }
    }

    private static void marcarItem(Activity activity, int imgId, int tvId, int color, boolean activo) {
        ImageView img = activity.findViewById(imgId);
        TextView tv = activity.findViewById(tvId);
        if (img != null) {
            img.setColorFilter(color);
        }
        if (tv != null) {
            tv.setTextColor(color);
            tv.setTypeface(null, activo ? Typeface.BOLD : Typeface.NORMAL);
        }
    }
}