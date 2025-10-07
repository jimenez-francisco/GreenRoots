package com.example.greenroots;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.SetOptions;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.HashMap;

public class AlertasActivity extends AppCompatActivity {

    private ListView listViewAlertas;
    private List<Alerta> listaAlertas = new ArrayList<>();
    private AlertaAdapter adapter;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alertas);

        listViewAlertas = findViewById(R.id.lvAlertas);
        db = FirebaseFirestore.getInstance();

        adapter = new AlertaAdapter(this, listaAlertas);
        listViewAlertas.setAdapter(adapter);

        cargarAlertas();
    }

    private void cargarAlertas() {
        db.collection("alertas")
                .orderBy("fecha")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    listaAlertas.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        String tipo = doc.getString("tipo");
                        String descripcion = doc.getString("descripcion");
                        String voluntario = doc.getString("voluntario");
                        Boolean cumplido = doc.getBoolean("cumplido");
                        Object fechaObj = doc.get("fecha");

                        String fechaStr = "Sin fecha";
                        if (fechaObj != null) {
                            Date fecha = fechaObj instanceof Long ? new Date((Long) fechaObj) : new Date();
                            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
                            fechaStr = sdf.format(fecha);
                        }

                        String texto = "Tipo: " + tipo + "\n"
                                + "Descripción: " + descripcion + "\n"
                                + "Voluntario: " + voluntario + "\n"
                                + "Fecha: " + fechaStr;

                        listaAlertas.add(new Alerta(doc.getId(), texto, cumplido != null && cumplido));
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error al cargar alertas: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
    }
}
