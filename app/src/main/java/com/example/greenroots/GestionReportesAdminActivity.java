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

public class GestionReportesAdminActivity extends AppCompatActivity {

    private Button btnRegresar;
    private TextView tvTitulo;
    private RecyclerView recyclerReportes;
    private AdminReporteAdapter adapter;
    private List<AdminReporte> listaReportes;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion_reportes_admin);

        tvTitulo = findViewById(R.id.tvTitulo);
        btnRegresar = findViewById(R.id.btnRegresar);
        recyclerReportes = findViewById(R.id.recyclerReportes);

        listaReportes = new ArrayList<>();
        adapter = new AdminReporteAdapter(this, listaReportes);
        recyclerReportes.setLayoutManager(new LinearLayoutManager(this));
        recyclerReportes.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        cargarReportes();

        btnRegresar.setOnClickListener(v -> finish());
    }

    private void cargarReportes() {
        db.collection("reportes").get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    listaReportes.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        AdminReporte reporte = doc.toObject(AdminReporte.class);
                        if (reporte != null) {
                            reporte.id = doc.getId();
                            listaReportes.add(reporte);
                        }
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error al cargar reportes: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }
}
