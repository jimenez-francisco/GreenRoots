package com.example.greenroots;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class GestionEventosActivity extends AppCompatActivity {

    EditText etTitulo, etDescripcion;
    Button btnAgregar;
    RecyclerView rvEventos;
    FirebaseFirestore db;
    AdminEventoAdapter adapter;
    List<AdminEvento> listaEventos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion_eventos);

        etTitulo = findViewById(R.id.etTituloEvento);
        etDescripcion = findViewById(R.id.etDescripcionEvento);
        btnAgregar = findViewById(R.id.btnAgregarEvento);
        rvEventos = findViewById(R.id.rvEventos);

        db = FirebaseFirestore.getInstance();
        listaEventos = new ArrayList<>();
        adapter = new AdminEventoAdapter(this, listaEventos);
        rvEventos.setLayoutManager(new LinearLayoutManager(this));
        rvEventos.setAdapter(adapter);

        cargarEventos();

        btnAgregar.setOnClickListener(v -> {
            String titulo = etTitulo.getText().toString().trim();
            String descripcion = etDescripcion.getText().toString().trim();

            if (titulo.isEmpty() || descripcion.isEmpty()) {
                Toast.makeText(this, "Debe ingresar título y descripción", Toast.LENGTH_SHORT).show();
                return;
            }

            // Crear ID único para Firestore
            String id = db.collection("eventos").document().getId();
            AdminEvento evento = new AdminEvento(id, titulo, descripcion, new Timestamp(new Date()), "Administrador");

            db.collection("eventos").document(id)
                    .set(evento)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Evento agregado", Toast.LENGTH_SHORT).show();
                        // Eliminamos la línea que agregaba manualmente para evitar duplicados
                        etTitulo.setText("");
                        etDescripcion.setText("");
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
        });
    }

    private void cargarEventos() {
        db.collection("eventos")
                .orderBy("fecha")
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;

                    listaEventos.clear(); // Limpiar lista antes de agregar
                    for (QueryDocumentSnapshot doc : value) {
                        AdminEvento evento = doc.toObject(AdminEvento.class);
                        evento.id = doc.getId();
                        listaEventos.add(evento);
                    }
                    adapter.notifyDataSetChanged();
                });
    }
}
