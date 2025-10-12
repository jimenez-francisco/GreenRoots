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

public class AdminEventoAdapter extends RecyclerView.Adapter<AdminEventoAdapter.ViewHolder> {

    private Context context;
    private List<AdminEvento> lista;
    private FirebaseFirestore db;

    public AdminEventoAdapter(Context context, List<AdminEvento> lista) {
        this.context = context;
        this.lista = lista;
        this.db = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_evento, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AdminEvento evento = lista.get(position);

        holder.tvTitulo.setText(evento.titulo != null ? evento.titulo : "Sin título");
        holder.tvDescripcion.setText(evento.descripcion != null ? evento.descripcion : "Sin descripción");

        if (evento.fecha != null) {
            Timestamp ts = evento.fecha;
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            holder.tvFecha.setText(sdf.format(ts.toDate()));
        } else {
            holder.tvFecha.setText("Sin fecha");
        }

        holder.tvAutor.setText(evento.autor != null ? "Publicado por: " + evento.autor : "Publicado por: Administrador");

        // Botón eliminar
        holder.btnEliminar.setOnClickListener(v -> {
            if (evento.id != null) {
                db.collection("eventos").document(evento.id)
                        .delete()
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(context, "Evento eliminado", Toast.LENGTH_SHORT).show();
                            lista.remove(position);
                            notifyItemRemoved(position);
                            notifyItemRangeChanged(position, lista.size());
                        })
                        .addOnFailureListener(e -> Toast.makeText(context, "Error al eliminar: " + e.getMessage(), Toast.LENGTH_LONG).show());
            } else {
                Toast.makeText(context, "ID inválido", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvDescripcion, tvFecha, tvAutor;
        Button btnEliminar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitulo = itemView.findViewById(R.id.tvTituloEvento);
            tvDescripcion = itemView.findViewById(R.id.tvDescripcionEvento);
            tvFecha = itemView.findViewById(R.id.tvFechaEvento);
            tvAutor = itemView.findViewById(R.id.tvAutorEvento);
            btnEliminar = itemView.findViewById(R.id.btnEliminarEvento);
        }
    }
}
