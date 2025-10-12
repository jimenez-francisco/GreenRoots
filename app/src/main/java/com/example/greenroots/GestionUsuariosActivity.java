package com.example.greenroots;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class GestionUsuariosActivity extends AppCompatActivity {

    private TextView tvTitulo;
    private Button btnRegresar;
    private RecyclerView recyclerUsuarios;

    private List<AdminUsuario> listaUsuarios; // Lista exclusiva para la pantalla Admin
    private AdminUsuarioAdapter adapter;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion_usuarios);

        // Referencias al layout
        tvTitulo = findViewById(R.id.tvTitulo);
        btnRegresar = findViewById(R.id.btnRegresar);
        recyclerUsuarios = findViewById(R.id.recyclerUsuarios);

        tvTitulo.setText("Gestión de Usuarios");

        // Crear lista y adapter
        listaUsuarios = new ArrayList<>();
        adapter = new AdminUsuarioAdapter(this, listaUsuarios);
        recyclerUsuarios.setLayoutManager(new LinearLayoutManager(this));
        recyclerUsuarios.setAdapter(adapter);

        // Firestore
        db = FirebaseFirestore.getInstance();
        cargarUsuarios(); // Cargar usuarios desde Firestore

        // Botón regresar al AdminActivity
        btnRegresar.setOnClickListener(v -> finish());
    }

    private void cargarUsuarios() {
        // Obtener todos los usuarios
        db.collection("usuarios").get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    listaUsuarios.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        AdminUsuario usuario = doc.toObject(AdminUsuario.class);
                        if (usuario != null) {
                            usuario.uid = doc.getId(); // Asignar UID
                            listaUsuarios.add(usuario);
                        }
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error al cargar usuarios: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
    }
}
