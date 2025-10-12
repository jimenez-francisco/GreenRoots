package com.example.greenroots;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class GestionAlertasAdminActivity extends AppCompatActivity {

    private Button btnRegresar;
    private TextView tvTitulo;
    private RecyclerView recyclerAlertas;
    private AdminAlertaAdapter adapter;
    private List<AdminAlerta> listaAlertas;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion_alerta_admin);

        tvTitulo = findViewById(R.id.tvTitulo);
        btnRegresar = findViewById(R.id.btnRegresar);
        recyclerAlertas = findViewById(R.id.recyclerAlertas);

        listaAlertas = new ArrayList<>();
        adapter = new AdminAlertaAdapter(this, listaAlertas);
        recyclerAlertas.setLayoutManager(new LinearLayoutManager(this));
        recyclerAlertas.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        cargarAlertas();

        btnRegresar.setOnClickListener(v -> finish()); // Regresa al AdminActivity
    }

    private void cargarAlertas() {
        db.collection("alertas").get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    listaAlertas.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        AdminAlerta alerta = doc.toObject(AdminAlerta.class);
                        if (alerta != null) {
                            alerta.id = doc.getId();
                            listaAlertas.add(alerta);
                        }
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error al cargar alertas: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }
}
