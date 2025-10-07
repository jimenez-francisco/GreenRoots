package com.example.greenroots;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Random;

public class GobiernoActivity extends AppCompatActivity {

    Button btnReportes, btnEventos, btnCerrarSesionGob;
    TextView tvBienvenida, tvVoluntariosInfo, tvEventosInfo, tvAlertasInfo, tvReportesInfo;
    TextView tvSensorHumedad, tvEstadoSuelo;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gobierno);

        db = FirebaseFirestore.getInstance();

        // Referencias UI
        tvBienvenida = findViewById(R.id.tvBienvenida);
        tvVoluntariosInfo = findViewById(R.id.tvVoluntariosInfo);
        tvEventosInfo = findViewById(R.id.tvEventosInfo);
        tvAlertasInfo = findViewById(R.id.tvAlertasInfo);
        tvReportesInfo = findViewById(R.id.tvReportesInfo);
        tvSensorHumedad = findViewById(R.id.tvSensorHumedad);
        tvEstadoSuelo = findViewById(R.id.tvEstadoSuelo);
        btnReportes = findViewById(R.id.btnReportes);
        btnEventos = findViewById(R.id.btnEventos);
        btnCerrarSesionGob = findViewById(R.id.btnCerrarSesionGob);

        tvBienvenida.setText("Bienvenido, Gobierno");

        // Actualizar número de voluntarios desde Firestore
        db.collection("voluntarios")
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        tvVoluntariosInfo.setText("Voluntarios: Error");
                        return;
                    }
                    if (value != null) {
                        int total = value.size();
                        tvVoluntariosInfo.setText("Voluntarios: " + total);
                    }
                });

        // Actualizar número de alertas desde Firestore
        db.collection("alertas")
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        tvAlertasInfo.setText("Alertas: Error");
                        return;
                    }
                    if (value != null) {
                        int totalAlertas = value.size();
                        tvAlertasInfo.setText("Alertas: " + totalAlertas);
                    }
                });

        // Simular humedad del suelo
        Random random = new Random();
        int humedad = random.nextInt(101);
        tvSensorHumedad.setText("Humedad: " + humedad + "%");

        if (humedad > 60) {
            tvEstadoSuelo.setText("Estado: Tierra fértil ✅");
        } else if (humedad > 30) {
            tvEstadoSuelo.setText("Estado: Humedad baja ⚠️");
        } else {
            tvEstadoSuelo.setText("Estado: No apta ❌");
        }

        // Botones y acciones
        btnReportes.setOnClickListener(v ->
                Toast.makeText(this, "Ir a Reportes / Estadísticas", Toast.LENGTH_SHORT).show()
        );

        btnEventos.setOnClickListener(v ->
                Toast.makeText(this, "Ir a Gestión de Eventos", Toast.LENGTH_SHORT).show()
        );

        tvVoluntariosInfo.setOnClickListener(v -> {
            startActivity(new Intent(GobiernoActivity.this, ListaVoluntariosActivity.class));
        });

        tvAlertasInfo.setOnClickListener(v -> {
            startActivity(new Intent(GobiernoActivity.this, AlertasActivity.class));
        });

        btnCerrarSesionGob.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(GobiernoActivity.this, LoginActivity.class));
            finish();
        });
    }
}
