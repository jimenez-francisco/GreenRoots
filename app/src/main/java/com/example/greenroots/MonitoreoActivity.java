package com.example.greenroots;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

public class MonitoreoActivity extends AppCompatActivity {

    Button btnRegresar;
    TextView tvTitulo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_monitoreo);

        tvTitulo = findViewById(R.id.tvTitulo);
        btnRegresar = findViewById(R.id.btnRegresar);

        tvTitulo.setText("Monitoreo de Sensores / Mapa");

        btnRegresar.setOnClickListener(v -> {
            startActivity(new Intent(MonitoreoActivity.this, AdminActivity.class));
            finish();
        });
    }
}
