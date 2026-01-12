package com.example.apptesis.Adaptadores;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.apptesis.Model.Reporte.Reporte;
import com.example.apptesis.R;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import com.bumptech.glide.Glide;

public class ListReporteAdapter extends RecyclerView.Adapter<ListReporteAdapter.ReporteViewHolder> {
    private List<Reporte> reportes;

    public ListReporteAdapter(List<Reporte> list) {
        this.reportes = list;
    }

    public ReporteViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new ReporteViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_reporte, viewGroup, false));
    }

    public void onBindViewHolder(ReporteViewHolder holder, int i) {
        holder.bind(this.reportes.get(i));
    }

    public int getItemCount() {
        return this.reportes.size();
    }

    public class ReporteViewHolder extends RecyclerView.ViewHolder {
        private TextView tvDescripcion;
        private TextView tvDireccion;
        private TextView tvFecha;
        private ImageView imgReporte;

        public ReporteViewHolder(View view) {
            super(view);
            this.tvDescripcion = view.findViewById(R.id.tvDescripcion);
            this.tvDireccion = view.findViewById(R.id.tvDireccion);
            this.tvFecha = view.findViewById(R.id.tvFecha);
            this.imgReporte = view.findViewById(R.id.imgReporte);
        }

        public void bind(Reporte reporte) {
            this.tvDescripcion.setText(reporte.getDescripcion());
            this.tvDireccion.setText(reporte.getDireccion());
            this.tvFecha.setText(formatDate(reporte.getCreatedAt()));

            // Cargar la imagen
            Glide.with(itemView.getContext())
                    .load(reporte.getImagenUrl()) // Asegúrate que la URL sea completa
                    .placeholder(R.drawable.ic_image) // opcional
                    .error(R.drawable.ic_error) // opcional
                    .into(imgReporte);
        }

        private String formatDate(String str) {
            try {
                return DateTimeFormatter.ofPattern("yyyy-MM-dd / hh:mm a", Locale.ENGLISH)
                        .withZone(ZoneId.systemDefault())
                        .format(Instant.parse(str));
            } catch (Exception e) {
                e.printStackTrace();
                return str;
            }
        }
    }

    public void updateReportes(List<Reporte> list) {
        this.reportes = list;
        notifyDataSetChanged();
    }
}