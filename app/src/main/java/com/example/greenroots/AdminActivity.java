package com.example.greenroots;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;

public class AdminActivity extends AppCompatActivity {

    TextView tvBienvenida;
    Button btnGestionUsuarios, btnVerAlertas, btnVerReportes, btnGestionarEventos, btnCerrarSesionAdmin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        // Referencias
        tvBienvenida = findViewById(R.id.tvBienvenida);
        btnGestionUsuarios = findViewById(R.id.btnGestionUsuarios);
        btnVerAlertas = findViewById(R.id.btnVerAlertas);
        btnVerReportes = findViewById(R.id.btnVerReportes);
        btnGestionarEventos = findViewById(R.id.btnGestionarEventos);
        btnCerrarSesionAdmin = findViewById(R.id.btnCerrarSesionAdmin);

        // Mensaje de bienvenida
        tvBienvenida.setText("Bienvenido, Administrador");

        // Botones para abrir pantallas
        btnGestionUsuarios.setOnClickListener(v -> {
            startActivity(new Intent(AdminActivity.this, GestionUsuariosActivity.class));
        });

        btnVerAlertas.setOnClickListener(v -> {
            startActivity(new Intent(AdminActivity.this, GestionAlertasAdminActivity.class));
        });

        btnVerReportes.setOnClickListener(v -> {
            startActivity(new Intent(AdminActivity.this, GestionReportesAdminActivity.class));
        });

        btnGestionarEventos.setOnClickListener(v -> {
            startActivity(new Intent(AdminActivity.this, GestionEventosActivity.class));
        });

        // Cerrar sesión
        btnCerrarSesionAdmin.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(AdminActivity.this, LoginActivity.class));
            finish();
        });
    }
}
