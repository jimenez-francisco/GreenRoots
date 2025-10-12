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

public class AdminAlertaAdapter extends RecyclerView.Adapter<AdminAlertaAdapter.ViewHolder> {

    private Context context;
    private List<AdminAlerta> lista;
    private FirebaseFirestore db;

    public AdminAlertaAdapter(Context context, List<AdminAlerta> lista) {
        this.context = context;
        this.lista = lista;
        this.db = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_alerta, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AdminAlerta alerta = lista.get(position);

        holder.tvTitulo.setText(alerta.titulo != null ? alerta.titulo : "Sin título");
        holder.tvDescripcion.setText(alerta.descripcion != null ? alerta.descripcion : "Sin descripción");
        holder.tvVoluntario.setText(alerta.voluntario != null ? alerta.voluntario : "Usuario desconocido");

        // Convertir Timestamp a String
        if (alerta.fecha != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            holder.tvFecha.setText(sdf.format(alerta.fecha.toDate()));
        } else {
            holder.tvFecha.setText("Sin fecha");
        }

        // Botón eliminar
        holder.btnEliminar.setOnClickListener(v -> {
            if (alerta.id != null) {
                db.collection("alertas").document(alerta.id)
                        .delete()
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(context, "Alerta eliminada", Toast.LENGTH_SHORT).show();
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
        TextView tvTitulo, tvDescripcion, tvFecha, tvVoluntario;
        Button btnEliminar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitulo = itemView.findViewById(R.id.tvTituloAlerta);
            tvDescripcion = itemView.findViewById(R.id.tvDescripcionAlerta);
            tvFecha = itemView.findViewById(R.id.tvFechaAlerta);
            tvVoluntario = itemView.findViewById(R.id.tvVoluntario);
            btnEliminar = itemView.findViewById(R.id.btnEliminarAlerta);
        }
    }
}
