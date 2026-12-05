package com.example.inventarioacademicoug.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.inventarioacademicoug.R;
import com.example.inventarioacademicoug.model.Material;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adaptador del ListView de ListaItemsActivity.
 * Cada fila usa el layout item_material.xml.
 */
public class MaterialAdapter extends ArrayAdapter<Material> {

    private final LayoutInflater inflater;

    public MaterialAdapter(@NonNull Context context) {
        super(context, 0, new ArrayList<>());
        this.inflater = LayoutInflater.from(context);
    }

    /** Reemplaza el contenido de la lista y refresca la vista. */
    public void actualizar(List<Material> materiales) {
        setNotifyOnChange(false);
        clear();
        addAll(materiales);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_material, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Material material = getItem(position);
        if (material != null) {
            String nombre = material.getNombre() != null ? material.getNombre().trim() : "";
            String categoria = material.getCategoria() != null ? material.getCategoria().trim() : "";
            String ubicacion = material.getUbicacion() != null ? material.getUbicacion().trim() : "";

            holder.tvInicial.setText(nombre.isEmpty()
                    ? "?"
                    : nombre.substring(0, 1).toUpperCase(Locale.getDefault()));
            holder.tvNombre.setText(nombre);

            String cantidad = getContext().getString(R.string.fmt_cantidad_item, material.getCantidad());
            holder.tvCategoriaCantidad.setText(categoria.isEmpty()
                    ? cantidad
                    : categoria + "  •  " + cantidad);

            if (ubicacion.isEmpty()) {
                holder.tvUbicacion.setVisibility(View.GONE);
            } else {
                holder.tvUbicacion.setText(ubicacion);
                holder.tvUbicacion.setVisibility(View.VISIBLE);
            }
        }
        return convertView;
    }

    private static class ViewHolder {
        final TextView tvInicial;
        final TextView tvNombre;
        final TextView tvCategoriaCantidad;
        final TextView tvUbicacion;

        ViewHolder(View view) {
            tvInicial = view.findViewById(R.id.tvInicialMaterial);
            tvNombre = view.findViewById(R.id.tvNombreItem);
            tvCategoriaCantidad = view.findViewById(R.id.tvCategoriaCantidadItem);
            tvUbicacion = view.findViewById(R.id.tvUbicacionItem);
        }
    }
}
