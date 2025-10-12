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

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class AdminUsuarioAdapter extends RecyclerView.Adapter<AdminUsuarioAdapter.ViewHolder> {

    private Context context;
    private List<AdminUsuario> lista;
    private FirebaseFirestore db;

    public AdminUsuarioAdapter(Context context, List<AdminUsuario> lista) {
        this.context = context;
        this.lista = lista;
        this.db = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_usuario_admin, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AdminUsuario usuario = lista.get(position);

        // Validaciones para evitar NullPointerException
        holder.tvNombre.setText(usuario.nombre != null ? usuario.nombre : "Sin nombre");
        holder.tvEmail.setText(usuario.email != null ? usuario.email : "Sin email");
        holder.tvTelefono.setText(usuario.telefono != null ? usuario.telefono : "Sin teléfono");
        holder.tvRol.setText(usuario.rol != null ? usuario.rol : "Sin rol"); // <-- agregamos el rol

        // Botón eliminar
        holder.btnEliminar.setOnClickListener(view -> {
            if (usuario.uid != null) {
                db.collection("usuarios").document(usuario.uid)
                        .delete()
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(context, "Usuario eliminado", Toast.LENGTH_SHORT).show();
                            lista.remove(position);
                            notifyItemRemoved(position);
                            notifyItemRangeChanged(position, lista.size());
                        })
                        .addOnFailureListener(e -> Toast.makeText(context, "Error al eliminar: " + e.getMessage(), Toast.LENGTH_LONG).show());
            } else {
                Toast.makeText(context, "UID inválido, no se puede eliminar", Toast.LENGTH_SHORT).show();
            }
        });

        // Botón editar
        holder.btnEditar.setOnClickListener(view -> {
            Toast.makeText(context, "Editar usuario: " + (usuario.nombre != null ? usuario.nombre : "Sin nombre"), Toast.LENGTH_SHORT).show();
            // Aquí podrías abrir otra actividad o diálogo para editar los datos
        });
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvEmail, tvTelefono, tvRol; // <-- agregamos tvRol
        Button btnEditar, btnEliminar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvTelefono = itemView.findViewById(R.id.tvTelefono);
            tvRol = itemView.findViewById(R.id.tvRol); // <-- enlazamos el TextView del rol
            btnEditar = itemView.findViewById(R.id.btnEditar);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);
        }
    }
}
