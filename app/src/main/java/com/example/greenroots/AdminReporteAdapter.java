package com.example.greenroots;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class AdminReporteAdapter extends RecyclerView.Adapter<AdminReporteAdapter.ViewHolder> {

    private Context context;
    private List<AdminReporte> lista;
    private FirebaseFirestore db;

    public AdminReporteAdapter(Context context, List<AdminReporte> lista) {
        this.context = context;
        this.lista = lista;
        this.db = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_reporte, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AdminReporte reporte = lista.get(position);

        holder.tvTitulo.setText(reporte.titulo != null ? reporte.titulo : "Sin título");
        holder.tvDescripcion.setText(reporte.contenido != null ? reporte.contenido : "Sin descripción");


        // Convertir Timestamp a String
        if (reporte.fecha != null) {
            Timestamp ts = reporte.fecha;
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            holder.tvFecha.setText(sdf.format(ts.toDate()));
        } else {
            holder.tvFecha.setText("Sin fecha");
        }

        holder.tvUsuario.setText(reporte.usuario != null ? "Enviado por: " + reporte.usuario : "Enviado por: Desconocido");

        // Botón eliminar
        holder.btnEliminar.setOnClickListener(v -> {
            if (reporte.id != null) {
                db.collection("reportes").document(reporte.id)
                        .delete()
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(context, "Reporte eliminado", Toast.LENGTH_SHORT).show();
                            lista.remove(position);
                            notifyItemRemoved(position);
                            notifyItemRangeChanged(position, lista.size());
                        })
                        .addOnFailureListener(e -> Toast.makeText(context, "Error al eliminar: " + e.getMessage(), Toast.LENGTH_LONG).show());
            } else {
                Toast.makeText(context, "ID inválido, no se puede eliminar", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvDescripcion, tvFecha, tvUsuario;
        Button btnEliminar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitulo = itemView.findViewById(R.id.tvTituloReporte);
            tvDescripcion = itemView.findViewById(R.id.tvDescripcionReporte);
            tvFecha = itemView.findViewById(R.id.tvFechaReporte);
            tvUsuario = itemView.findViewById(R.id.tvUsuarioReporte);
            btnEliminar = itemView.findViewById(R.id.btnEliminarReporte);
        }
    }
}
