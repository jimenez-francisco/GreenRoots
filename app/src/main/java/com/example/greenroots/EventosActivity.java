package com.example.greenroots;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.ViewGroup;
import android.graphics.Typeface;
import android.view.Gravity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.Locale;

import javax.annotation.Nullable;

public class EventosActivity extends AppCompatActivity {

    LinearLayout layoutEventos;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_eventos);

        layoutEventos = findViewById(R.id.layoutEventosList);
        db = FirebaseFirestore.getInstance();

        cargarEventos();
    }

    private void cargarEventos() {
        // Limpiar antes de agregar
        layoutEventos.removeAllViews();

        db.collection("eventos")
                .orderBy("fecha") // opcional: ordenar por fecha
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                        // En caso de error, solo loguearlo sin mostrar Toast
                        if (error != null) {
                            error.printStackTrace();
                            return;
                        }

                        layoutEventos.removeAllViews(); // Evitar duplicados

                        // Si no hay eventos, mostrar mensaje amigable
                        if (value == null || value.isEmpty()) {
                            TextView tvVacio = new TextView(EventosActivity.this);
                            tvVacio.setText("No hay eventos disponibles por el momento.");
                            tvVacio.setTextSize(16f);
                            tvVacio.setGravity(Gravity.CENTER);
                            tvVacio.setPadding(0, 50, 0, 50);
                            layoutEventos.addView(tvVacio);
                            return;
                        }

                        for (QueryDocumentSnapshot doc : value) {
                            String titulo = doc.getString("titulo");
                            String descripcion = doc.getString("descripcion");
                            String autor = doc.getString("autor");
                            Timestamp fecha = doc.getTimestamp("fecha");

                            // Layout contenedor
                            LinearLayout eventoLayout = new LinearLayout(EventosActivity.this);
                            eventoLayout.setOrientation(LinearLayout.VERTICAL);
                            eventoLayout.setPadding(24, 24, 24, 24);
                            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.WRAP_CONTENT
                            );
                            params.setMargins(0, 0, 0, 24);
                            eventoLayout.setLayoutParams(params);
                            eventoLayout.setBackgroundResource(R.drawable.card_background);
                            eventoLayout.setElevation(8f);

                            // Título
                            TextView tvTitulo = new TextView(EventosActivity.this);
                            tvTitulo.setText(titulo != null ? titulo : "Sin título");
                            tvTitulo.setTextSize(18f);
                            tvTitulo.setTypeface(null, Typeface.BOLD);
                            tvTitulo.setPadding(0, 0, 0, 8);
                            tvTitulo.setTextColor(getResources().getColor(android.R.color.holo_blue_dark));

                            // Descripción
                            TextView tvDescripcion = new TextView(EventosActivity.this);
                            tvDescripcion.setText(descripcion != null ? descripcion : "Sin descripción");
                            tvDescripcion.setTextSize(16f);
                            tvDescripcion.setTextColor(getResources().getColor(android.R.color.black));
                            tvDescripcion.setPadding(0, 4, 0, 4);

                            // Autor y fecha
                            TextView tvAutorFecha = new TextView(EventosActivity.this);
                            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                            String fechaStr = (fecha != null) ? sdf.format(fecha.toDate()) : "Sin fecha";
                            tvAutorFecha.setText((autor != null ? autor : "Administrador") + " | " + fechaStr);
                            tvAutorFecha.setTextSize(14f);
                            tvAutorFecha.setTypeface(null, Typeface.ITALIC);
                            tvAutorFecha.setTextColor(getResources().getColor(android.R.color.darker_gray));
                            tvAutorFecha.setGravity(Gravity.END);

                            // Agregar al layout
                            eventoLayout.addView(tvTitulo);
                            eventoLayout.addView(tvDescripcion);
                            eventoLayout.addView(tvAutorFecha);

                            layoutEventos.addView(eventoLayout);
                        }
                    }
                });
    }
}
