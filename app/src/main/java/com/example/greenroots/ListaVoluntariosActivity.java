package com.example.greenroots;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.widget.Toast;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ListaVoluntariosActivity extends AppCompatActivity {

    RecyclerView rvVoluntarios;
    FirebaseFirestore db;
    List<Map<String, String>> listaVoluntarios;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_voluntarios);

        rvVoluntarios = findViewById(R.id.rvVoluntarios);
        rvVoluntarios.setLayoutManager(new LinearLayoutManager(this));

        db = FirebaseFirestore.getInstance();
        listaVoluntarios = new ArrayList<>();

        db.collection("voluntarios")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            Map<String, String> voluntario = new HashMap<>();
                            voluntario.put("nombre", doc.getString("nombre"));
                            voluntario.put("email", doc.getString("email"));
                            voluntario.put("telefono", doc.getString("telefono"));
                            voluntario.put("edad", doc.getString("edad"));
                            voluntario.put("disponibilidad", doc.getString("disponibilidad"));
                            voluntario.put("experiencia", doc.getString("experiencia"));
                            listaVoluntarios.add(voluntario);
                        }

                        if (!listaVoluntarios.isEmpty()) {
                            VoluntarioAdapter adapter = new VoluntarioAdapter(listaVoluntarios);
                            rvVoluntarios.setAdapter(adapter);
                        } else {
                            Toast.makeText(this, "No hay voluntarios registrados", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "Error al cargar voluntarios: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
