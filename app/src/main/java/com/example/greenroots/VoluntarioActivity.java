package com.example.greenroots;

import androidx.appcompat.app.AppCompatActivity;
import android.Manifest;
import android.animation.ValueAnimator;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;

import org.osmdroid.config.Configuration;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.api.IMapController;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class VoluntarioActivity extends AppCompatActivity {

    private TextInputEditText edtNombre, edtEmail, edtTelefono, edtEdad, edtDisponibilidad, edtExperiencia, edtDias;
    private CheckBox chkTerminos;
    private Button btnUnirme, btnAdjuntarFoto, btnCrearAlerta;
    private MapView mapView;
    private MyLocationNewOverlay myLocationOverlay;
    private LinearLayout layoutPreferencias;

    private Uri imagenAdjunta = null;
    private static final int REQUEST_PERMISSIONS_REQUEST_CODE = 1;
    private static final int REQUEST_IMAGE_PICK = 100;

    private Button btnSuscribirseBoletin;
    private TextInputEditText edtBoletinEmail;


    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Configuration.getInstance().load(getApplicationContext(),
                getSharedPreferences("osmdroid", MODE_PRIVATE));

        setContentView(R.layout.activity_voluntario);

        userEmail = getIntent().getStringExtra("userEmail");

        edtNombre = findViewById(R.id.edtNombre);
        edtEmail = findViewById(R.id.edtEmail);
        edtTelefono = findViewById(R.id.edtTelefono);
        edtEdad = findViewById(R.id.edtEdad);
        edtDisponibilidad = findViewById(R.id.edtDisponibilidad);
        edtExperiencia = findViewById(R.id.edtExperiencia);
        edtDias = findViewById(R.id.edtDias);
        chkTerminos = findViewById(R.id.chkTerminos);
        btnUnirme = findViewById(R.id.btnUnirme);
        btnAdjuntarFoto = findViewById(R.id.btnAdjuntarFoto);
        btnCrearAlerta = findViewById(R.id.btnCrearAlerta);
        layoutPreferencias = findViewById(R.id.layoutPreferencias);
        mapView = findViewById(R.id.mapView);


        // =========================
        // SELECTOR DE FECHA Y HORA
        // =========================
        edtDisponibilidad.setFocusable(false);
        edtDisponibilidad.setClickable(true);
        edtDisponibilidad.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePicker = new DatePickerDialog(this, (view, y, m, d) -> {
                int hour = calendar.get(Calendar.HOUR_OF_DAY);
                int minute = calendar.get(Calendar.MINUTE);
                TimePickerDialog timePicker = new TimePickerDialog(this, (tpView, h, min) -> {
                    edtDisponibilidad.setText(String.format("%02d/%02d/%04d %02d:%02d", d, m+1, y, h, min));
                }, hour, minute, true);
                timePicker.show();
            }, year, month, day);
            datePicker.show();
        });

        // =========================
        // CONFIGURAR MAPA
        // =========================
        mapView.setMultiTouchControls(true);
        IMapController mapController = mapView.getController();
        GeoPoint startPoint = new GeoPoint(25.6615, -100.3090);
        mapController.setZoom(12.0);
        mapController.animateTo(startPoint);
        mapController.setZoom(14.5);

        requestPermissionsIfNecessary(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        });

        myLocationOverlay = new MyLocationNewOverlay(new GpsMyLocationProvider(this), mapView);
        myLocationOverlay.enableMyLocation();
        myLocationOverlay.enableFollowLocation();
        mapView.getOverlays().add(myLocationOverlay);

        // =========================
        // PUNTOS VERDES FIJOS
        // =========================
        GeoPoint[] areasVerdes = {
                new GeoPoint(25.6751, -100.3180),
                new GeoPoint(25.6400, -100.3000),
                new GeoPoint(25.6845, -100.3210),
                new GeoPoint(25.7030, -100.3390),
                new GeoPoint(25.6600, -100.3300),
                new GeoPoint(25.6700, -100.3100),
                new GeoPoint(25.6500, -100.3200),
                new GeoPoint(25.6900, -100.3000)
        };

        for (GeoPoint area : areasVerdes) {
            Marker marker = new Marker(mapView);
            marker.setPosition(area);
            marker.setTitle("Área verde para plantar 🌱");
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            marker.setIcon(getResources().getDrawable(R.drawable.ic_verde, null));

            marker.setAlpha(0f);
            mapView.getOverlays().add(marker);
            ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
            animator.setDuration(800);
            animator.addUpdateListener(animation -> marker.setAlpha((float) animation.getAnimatedValue()));
            animator.start();
        }

        // =========================
        // BOTÓN ADJUNTAR FOTO
        // =========================
        btnAdjuntarFoto.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            startActivityForResult(intent, REQUEST_IMAGE_PICK);
        });

        // =========================
        // BOTÓN UNIRSE
        // =========================
        btnUnirme.setOnClickListener(v -> {
            if (validarFormulario()) {
                guardarVoluntario();
            }
        });

        // =========================
        // BOTÓN CREAR ALERTA
        // =========================
        btnCrearAlerta.setOnClickListener(v -> mostrarDialogoAlerta());
    }

    // =========================
    // GUARDAR VOLUNTARIO
    // =========================
    private void guardarVoluntario() {
        String nombre = edtNombre.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String telefono = edtTelefono.getText().toString().trim();
        String edad = edtEdad.getText().toString().trim();
        String disponibilidad = edtDisponibilidad.getText().toString().trim();
        String experiencia = edtExperiencia.getText().toString().trim();
        String dias = edtDias.getText().toString().trim();

        StringBuilder preferencias = new StringBuilder();
        for (int i = 0; i < layoutPreferencias.getChildCount(); i++) {
            View child = layoutPreferencias.getChildAt(i);
            if (child instanceof CheckBox) {
                CheckBox cb = (CheckBox) child;
                if (cb.isChecked()) {
                    if (preferencias.length() > 0) preferencias.append(", ");
                    preferencias.append(cb.getText());
                }
            }
        }

        Map<String, Object> voluntario = new HashMap<>();
        voluntario.put("nombre", nombre);
        voluntario.put("email", email);
        voluntario.put("telefono", telefono);
        voluntario.put("edad", edad);
        voluntario.put("disponibilidad", disponibilidad);
        voluntario.put("experiencia", experiencia);
        voluntario.put("dias", dias);
        voluntario.put("preferencias", preferencias.toString());

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("voluntarios")
                .add(voluntario)
                .addOnSuccessListener(documentReference ->
                        Toast.makeText(this, "✅ Voluntariado Correctamente", Toast.LENGTH_SHORT).show()
                )
                .addOnFailureListener(e ->
                        Toast.makeText(this, "❌ Error al guardar: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );

        limpiarFormulario();
    }

    private void limpiarFormulario() {
        edtNombre.setText("");
        edtEmail.setText("");
        edtTelefono.setText("");
        edtEdad.setText("");
        edtDisponibilidad.setText("");
        edtExperiencia.setText("");
        edtDias.setText("");
        chkTerminos.setChecked(false);
        imagenAdjunta = null;
        for (int i = 0; i < layoutPreferencias.getChildCount(); i++) {
            View child = layoutPreferencias.getChildAt(i);
            if (child instanceof CheckBox) ((CheckBox) child).setChecked(false);
        }
        edtNombre.requestFocus();
    }

    // =========================
    // CREAR ALERTA CON OPCIÓN ANÓNIMA
    // =========================
    private void mostrarDialogoAlerta() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Nueva Alerta");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(padding, padding, padding, padding);

        TextInputEditText edtTipo = new TextInputEditText(this);
        edtTipo.setHint("Tipo de alerta (incendio, basura, contaminación)");
        layout.addView(edtTipo);

        TextInputEditText edtDescripcion = new TextInputEditText(this);
        edtDescripcion.setHint("Descripción");
        layout.addView(edtDescripcion);

        // 🔹 Checkbox anonimato
        CheckBox chkAnonimo = new CheckBox(this);
        chkAnonimo.setText("Enviar de forma anónima");
        layout.addView(chkAnonimo);

        builder.setView(layout);

        builder.setPositiveButton("Enviar", (dialog, which) -> {
            String tipo = edtTipo.getText().toString().trim();
            String descripcion = edtDescripcion.getText().toString().trim();
            boolean esAnonimo = chkAnonimo.isChecked();
            enviarAlerta(tipo, descripcion, esAnonimo);
            dialog.dismiss();
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void enviarAlerta(String tipo, String descripcion, boolean esAnonimo) {
        if(tipo.isEmpty() || descripcion.isEmpty()) {
            Toast.makeText(this, "Debes completar todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        Map<String, Object> alerta = new HashMap<>();
        alerta.put("tipo", tipo);
        alerta.put("descripcion", descripcion);
        alerta.put("fecha", com.google.firebase.Timestamp.now());

        if (esAnonimo || userEmail == null || userEmail.isEmpty()) {
            alerta.put("voluntario", "Anónimo");
        } else {
            alerta.put("voluntario", userEmail);
        }

        db.collection("alertas")
                .add(alerta)
                .addOnSuccessListener(documentReference ->
                        Toast.makeText(this, "Alerta enviada correctamente ✅", Toast.LENGTH_SHORT).show()
                )
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error al enviar alerta: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
    }

    // =========================
    // VALIDACIONES
    // =========================
    private boolean validarFormulario() {
        String nombre = edtNombre.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String telefono = edtTelefono.getText().toString().trim();
        String edadStr = edtEdad.getText().toString().trim();
        String disponibilidad = edtDisponibilidad.getText().toString().trim();

        if (nombre.isEmpty()) { edtNombre.setError("Ingresa tu nombre"); return false; }
        if (email.isEmpty()) { edtEmail.setError("Ingresa tu correo"); return false; }
        else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Correo inválido"); return false;
        }
        if (telefono.isEmpty()) { edtTelefono.setError("Ingresa tu teléfono"); return false; }
        else if (!telefono.matches("\\d{10}")) { edtTelefono.setError("Teléfono inválido (10 dígitos)"); return false; }
        if (edadStr.isEmpty()) { edtEdad.setError("Ingresa tu edad"); return false; }
        else {
            int edad = Integer.parseInt(edadStr);
            if (edad < 18) { edtEdad.setError("Debes ser mayor de 18 años"); return false; }
        }
        if (disponibilidad.isEmpty()) { edtDisponibilidad.setError("Indica tu disponibilidad"); return false; }
        if (!chkTerminos.isChecked()) {
            Toast.makeText(this, "Debes aceptar los términos y condiciones", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_PICK && resultCode == RESULT_OK && data != null) {
            imagenAdjunta = data.getData();
            Toast.makeText(this, "Imagen adjuntada correctamente", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }

    private void requestPermissionsIfNecessary(String[] permissions) {
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, permissions, REQUEST_PERMISSIONS_REQUEST_CODE);
                break;
            }
        }
    }
}
