package com.example.greenroots;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Map;

public class VoluntarioAdapter extends RecyclerView.Adapter<VoluntarioAdapter.VoluntarioViewHolder> {

    private final List<Map<String, String>> listaVoluntarios;

    public VoluntarioAdapter(List<Map<String, String>> listaVoluntarios) {
        this.listaVoluntarios = listaVoluntarios;
    }

    @NonNull
    @Override
    public VoluntarioViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_voluntario, parent, false);
        return new VoluntarioViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VoluntarioViewHolder holder, int position) {
        Map<String, String> v = listaVoluntarios.get(position);

        holder.tvNombre.setText(v.getOrDefault("nombre", "N/A"));
        holder.tvEmail.setText("Email: " + v.getOrDefault("email", "N/A"));
        holder.tvTelefono.setText("Tel: " + v.getOrDefault("telefono", "N/A"));
        holder.tvEdad.setText("Edad: " + v.getOrDefault("edad", "N/A"));
        holder.tvDisponibilidad.setText("Disponibilidad: " + v.getOrDefault("disponibilidad", "N/A"));
        holder.tvExperiencia.setText("Experiencia: " + v.getOrDefault("experiencia", "N/A"));

        holder.itemView.setOnClickListener(view -> {
            Toast.makeText(view.getContext(),
                    "Nombre: " + holder.tvNombre.getText() + "\nEmail: " + holder.tvEmail.getText(),
                    Toast.LENGTH_LONG).show();
        });
    }

    @Override
    public int getItemCount() {
        return listaVoluntarios.size();
    }

    static class VoluntarioViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvEmail, tvTelefono, tvEdad, tvDisponibilidad, tvExperiencia;

        public VoluntarioViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvTelefono = itemView.findViewById(R.id.tvTelefono);
            tvEdad = itemView.findViewById(R.id.tvEdad);
            tvDisponibilidad = itemView.findViewById(R.id.tvDisponibilidad);
            tvExperiencia = itemView.findViewById(R.id.tvExperiencia);
        }
    }
}
