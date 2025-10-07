package com.example.greenroots;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.List;
import java.util.HashMap;

public class AlertaAdapter extends BaseAdapter {

    private Context context;
    private List<Alerta> listaAlertas;
    private FirebaseFirestore db;

    public AlertaAdapter(Context context, List<Alerta> listaAlertas) {
        this.context = context;
        this.listaAlertas = listaAlertas;
        this.db = FirebaseFirestore.getInstance();
    }

    @Override
    public int getCount() {
        return listaAlertas.size();
    }

    @Override
    public Object getItem(int position) {
        return listaAlertas.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_alerta, parent, false);
        }

        TextView tvAlertaInfo = convertView.findViewById(R.id.tvAlertaInfo);
        Button btnCumplido = convertView.findViewById(R.id.btnCumplido);

        Alerta alerta = listaAlertas.get(position);

        tvAlertaInfo.setText(alerta.getTexto());

        // Actualizar texto y color del botón según estado
        actualizarBoton(btnCumplido, alerta.isCumplido());

        btnCumplido.setOnClickListener(v -> {
            boolean nuevoEstado = !alerta.isCumplido();
            alerta.setCumplido(nuevoEstado);

            // Actualizar en Firebase
            HashMap<String, Object> update = new HashMap<>();
            update.put("cumplido", nuevoEstado);
            db.collection("alertas").document(alerta.getId())
                    .set(update, SetOptions.merge())
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(context, "Estado actualizado", Toast.LENGTH_SHORT).show();
                        actualizarBoton(btnCumplido, nuevoEstado);
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        });

        return convertView;
    }

    // Función para cambiar texto y color del botón
    private void actualizarBoton(Button boton, boolean cumplido) {
        if (cumplido) {
            boton.setText("Cumplido");
            boton.setBackgroundTintList(context.getResources().getColorStateList(android.R.color.holo_green_dark));
        } else {
            boton.setText("Pendiente");
            boton.setBackgroundTintList(context.getResources().getColorStateList(android.R.color.holo_red_dark));
        }
    }
}
