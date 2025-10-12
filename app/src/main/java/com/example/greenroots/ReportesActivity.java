package com.example.greenroots;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ReportesActivity extends AppCompatActivity {

    EditText etTituloReporte, etReporte;
    Button btnGuardarReporte;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reportes);

        db = FirebaseFirestore.getInstance();

        // Referencias UI
        etTituloReporte = findViewById(R.id.etTituloReporte); // EditText para título
        etReporte = findViewById(R.id.etReporte);
        btnGuardarReporte = findViewById(R.id.btnGuardarReporte);

        btnGuardarReporte.setOnClickListener(v -> {
            String titulo = etTituloReporte.getText().toString().trim();
            String contenido = etReporte.getText().toString().trim();

            // Validar campos vacíos
            if (titulo.isEmpty() || contenido.isEmpty()) {
                Toast.makeText(this, "Escribe un título y un reporte antes de guardar", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validar que solo tengan letras, espacios y signos básicos
            String regexPermitido = "[a-zA-ZáéíóúÁÉÍÓÚüÜ .,!?]+";
            if (!titulo.matches(regexPermitido)) {
                Toast.makeText(this, "El título solo puede contener letras y signos básicos", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!contenido.matches(regexPermitido)) {
                Toast.makeText(this, "El contenido solo puede contener letras y signos básicos", Toast.LENGTH_SHORT).show();
                return;
            }

            // Crear mapa de datos para Firestore
            Map<String, Object> reporte = new HashMap<>();
            reporte.put("titulo", titulo);
            reporte.put("contenido", contenido);
            reporte.put("fecha", FieldValue.serverTimestamp());
            reporte.put("usuario", FirebaseAuth.getInstance().getCurrentUser() != null ?
                    FirebaseAuth.getInstance().getCurrentUser().getEmail() : "Gobierno");

            // Guardar en Firestore
            db.collection("reportes")
                    .add(reporte)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(this, "Reporte guardado correctamente", Toast.LENGTH_SHORT).show();
                        etTituloReporte.setText("");
                        etReporte.setText("");
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error al guardar reporte: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        });
    }
}
