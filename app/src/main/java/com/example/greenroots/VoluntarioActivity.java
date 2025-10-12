package com.example.greenroots;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.animation.ValueAnimator;

import com.bumptech.glide.Glide;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class VoluntarioActivity extends AppCompatActivity {

    private TextView txtBienvenida;
    private TextInputEditText edtNombre, edtEmail, edtTelefono, edtEdad, edtDisponibilidad, edtExperiencia;
    private CheckBox chkTerminos;
    private Button btnUnirme, btnCrearAlerta;
    private MapView mapView;
    private MyLocationNewOverlay myLocationOverlay;
    private LinearLayout layoutPreferencias;
    private ImageView imgPerfil;
    private Button btnCerrarSesion;

    // NUEVO: contenedor de eventos
    private LinearLayout layoutEventos;

    private static final int REQUEST_PERMISSIONS_REQUEST_CODE = 1;
    private static final int PICK_IMAGE_REQUEST = 100;

    private String userId;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Configuration.getInstance().load(getApplicationContext(),
                getSharedPreferences("osmdroid", MODE_PRIVATE));

        setContentView(R.layout.activity_voluntario);

        db = FirebaseFirestore.getInstance();

        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        } else {
            Toast.makeText(this, "Usuario no autenticado", Toast.LENGTH_LONG).show();
            finish();
        }

        txtBienvenida = findViewById(R.id.txtBienvenida);
        edtNombre = findViewById(R.id.edtNombre);
        edtEmail = findViewById(R.id.edtEmail);
        edtTelefono = findViewById(R.id.edtTelefono);
        edtEdad = findViewById(R.id.edtEdad);
        edtDisponibilidad = findViewById(R.id.edtDisponibilidad);
        edtExperiencia = findViewById(R.id.edtExperiencia);
        chkTerminos = findViewById(R.id.chkTerminos);
        btnUnirme = findViewById(R.id.btnUnirme);
        btnCrearAlerta = findViewById(R.id.btnCrearAlerta);
        layoutPreferencias = findViewById(R.id.layoutPreferencias);
        mapView = findViewById(R.id.mapView);
        imgPerfil = findViewById(R.id.imgPerfil);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);

        // NUEVO: inicializar contenedor de eventos
        layoutEventos = findViewById(R.id.layoutEventos);
        cargarEventosProximos();

        // Centrar el checkbox de términos
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) chkTerminos.getLayoutParams();
        params.gravity = Gravity.CENTER_HORIZONTAL;
        chkTerminos.setLayoutParams(params);

        cargarDatosUsuario();

        // CLICK EN IMAGEN DE PERFIL PARA SELECCIONAR FOTO
        imgPerfil.setOnClickListener(v -> seleccionarImagen());

        btnCerrarSesion.setOnClickListener(v -> cerrarSesion());

        edtDisponibilidad.setFocusable(false);
        edtDisponibilidad.setClickable(true);
        edtDisponibilidad.setOnClickListener(v -> seleccionarFechaHora());

        configurarMapa();

        btnUnirme.setOnClickListener(v -> {
            if (validarFormulario()) {
                guardarVoluntario();
            }
        });

        btnCrearAlerta.setOnClickListener(v -> mostrarDialogoAlerta());
    }

    private void cargarDatosUsuario() {
        if (userId != null && !userId.isEmpty()) {
            db.collection("usuarios").document(userId).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String nombre = documentSnapshot.getString("nombre");
                            if (nombre != null) txtBienvenida.setText("Bienvenido, " + nombre + " 👋");
                        }
                    });
        }
    }

    private void cerrarSesion() {
        Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show();
        FirebaseAuth.getInstance().signOut();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void seleccionarFechaHora() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePicker = new DatePickerDialog(this, (view, y, m, d) -> {
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);
            TimePickerDialog timePicker = new TimePickerDialog(this, (tpView, h, min) -> {
                edtDisponibilidad.setText(String.format("%02d/%02d/%04d %02d:%02d", d, m + 1, y, h, min));
            }, hour, minute, true);
            timePicker.show();
        }, year, month, day);
        datePicker.show();
    }

    private void configurarMapa() {
        mapView.setMultiTouchControls(true);
        IMapController mapController = mapView.getController();
        GeoPoint startPoint = new GeoPoint(25.6615, -100.3090);
        mapController.setZoom(14.5);
        mapController.animateTo(startPoint);

        requestPermissionsIfNecessary(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        });

        myLocationOverlay = new MyLocationNewOverlay(new GpsMyLocationProvider(this), mapView);
        myLocationOverlay.enableMyLocation();
        myLocationOverlay.enableFollowLocation();
        mapView.getOverlays().add(myLocationOverlay);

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
    }

    // =============================================
    // SELECCIÓN DE FOTO DE PERFIL LOCAL
    // =============================================
    private void seleccionarImagen() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Selecciona una imagen"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            Uri imagenUri = data.getData();
            imgPerfil.setImageURI(imagenUri); // Solo muestra la imagen local
        }
    }

    private void guardarVoluntario() {
        String nombre = edtNombre.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String telefono = edtTelefono.getText().toString().trim();
        String edad = edtEdad.getText().toString().trim();
        String disponibilidad = edtDisponibilidad.getText().toString().trim();
        String experiencia = edtExperiencia.getText().toString().trim();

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
        voluntario.put("preferencias", preferencias.toString());

        db.collection("voluntarios").document(email)
                .set(voluntario)
                .addOnSuccessListener(v -> {
                    Toast.makeText(this, "✅ Voluntario guardado correctamente", Toast.LENGTH_SHORT).show();
                    limpiarFormulario();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "❌ Error al guardar voluntario: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void limpiarFormulario() {
        edtNombre.setText("");
        edtEmail.setText("");
        edtTelefono.setText("");
        edtEdad.setText("");
        edtDisponibilidad.setText("");
        edtExperiencia.setText("");
        chkTerminos.setChecked(false);
        for (int i = 0; i < layoutPreferencias.getChildCount(); i++) {
            View child = layoutPreferencias.getChildAt(i);
            if (child instanceof CheckBox) ((CheckBox) child).setChecked(false);
        }
        edtNombre.requestFocus();
    }

    private boolean validarFormulario() {
        String nombre = edtNombre.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String telefono = edtTelefono.getText().toString().trim();
        String edadStr = edtEdad.getText().toString().trim();
        String disponibilidad = edtDisponibilidad.getText().toString().trim();

        if (nombre.isEmpty()) { edtNombre.setError("Ingresa tu nombre"); return false; }
        if (email.isEmpty()) { edtEmail.setError("Ingresa tu correo"); return false; }
        else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) { edtEmail.setError("Correo inválido"); return false; }
        if (telefono.isEmpty()) { edtTelefono.setError("Ingresa tu teléfono"); return false; }
        else if (!telefono.matches("\\d{10}")) { edtTelefono.setError("Teléfono inválido (10 dígitos)"); return false; }
        if (edadStr.isEmpty()) { edtEdad.setError("Ingresa tu edad"); return false; }
        else if (Integer.parseInt(edadStr) < 18) { edtEdad.setError("Debes ser mayor de 18 años"); return false; }
        if (disponibilidad.isEmpty()) { edtDisponibilidad.setError("Indica tu disponibilidad"); return false; }
        if (!chkTerminos.isChecked()) { Toast.makeText(this, "Debes aceptar los términos y condiciones", Toast.LENGTH_SHORT).show(); return false; }
        return true;
    }

    @Override
    protected void onResume() { super.onResume(); mapView.onResume(); }
    @Override
    protected void onPause() { super.onPause(); mapView.onPause(); }

    private void requestPermissionsIfNecessary(String[] permissions) {
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, permissions, REQUEST_PERMISSIONS_REQUEST_CODE);
                break;
            }
        }
    }

    // =============================================
    // ALERTAS
    // =============================================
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

        builder.setView(layout);
        builder.setPositiveButton("Enviar", (dialog, which) -> {
            String tipo = edtTipo.getText().toString().trim();
            String descripcion = edtDescripcion.getText().toString().trim();

            if(!tipo.matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+")) {
                Toast.makeText(this, "Tipo de alerta solo puede contener letras", Toast.LENGTH_SHORT).show();
                return;
            }
            if(!descripcion.matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+")) {
                Toast.makeText(this, "Descripción solo puede contener letras", Toast.LENGTH_SHORT).show();
                return;
            }

            enviarAlerta(tipo, descripcion);
            dialog.dismiss();
        });
        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void enviarAlerta(String tipo, String descripcion) {
        if(tipo.isEmpty() || descripcion.isEmpty()) {
            Toast.makeText(this, "Debes completar todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        // Obtener nombre del voluntario antes de enviar
        db.collection("usuarios").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    String nombreVoluntario = "Desconocido";
                    if(documentSnapshot.exists()) {
                        String nombre = documentSnapshot.getString("nombre");
                        if(nombre != null && !nombre.isEmpty()) {
                            nombreVoluntario = nombre;
                        }
                    }

                    Map<String, Object> alerta = new HashMap<>();
                    alerta.put("tipo", tipo);
                    alerta.put("descripcion", descripcion);
                    alerta.put("fecha", Timestamp.now());
                    alerta.put("voluntario", nombreVoluntario); // Guardamos nombre en lugar de UID

                    db.collection("alertas")
                            .add(alerta)
                            .addOnSuccessListener(doc -> Toast.makeText(this, "Alerta enviada correctamente ✅", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> Toast.makeText(this, "Error al enviar alerta: " + e.getMessage(), Toast.LENGTH_LONG).show());
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error al obtener nombre del usuario: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    // =============================================
// NUEVO: CARGAR PRÓXIMOS EVENTOS
// =============================================
    private void cargarEventosProximos() {
        db.collection("eventos")
                .orderBy("fecha")
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;

                    layoutEventos.removeAllViews(); // Limpiar antes de agregar

                    if (value != null) {
                        for (QueryDocumentSnapshot doc : value) {
                            String titulo = doc.getString("titulo");
                            String descripcion = doc.getString("descripcion");

                            if (titulo != null && descripcion != null) {
                                // Contenedor para evento individual
                                LinearLayout eventoLayout = new LinearLayout(this);
                                eventoLayout.setOrientation(LinearLayout.VERTICAL);
                                LinearLayout.LayoutParams layoutParamsEvento = new LinearLayout.LayoutParams(
                                        LinearLayout.LayoutParams.MATCH_PARENT,
                                        LinearLayout.LayoutParams.WRAP_CONTENT
                                );
                                int margin = (int) (12 * getResources().getDisplayMetrics().density);
                                layoutParamsEvento.setMargins(0, margin, 0, margin);
                                eventoLayout.setLayoutParams(layoutParamsEvento);
                                eventoLayout.setPadding(margin, margin, margin, margin);
                                eventoLayout.setBackgroundResource(R.drawable.bg_evento); // Opcional: fondo con borde o color

                                // Título del evento
                                TextView tvTitulo = new TextView(this);
                                tvTitulo.setText("📢 " + titulo);
                                tvTitulo.setTextSize(17f);
                                tvTitulo.setTextColor(getResources().getColor(R.color.verde_oscuro, null));
                                tvTitulo.setTypeface(null, android.graphics.Typeface.BOLD);
                                tvTitulo.setPadding(0, 0, 0, 4);

                                // Descripción del evento
                                TextView tvDescripcion = new TextView(this);
                                tvDescripcion.setText(descripcion);
                                tvDescripcion.setTextSize(15f);
                                tvDescripcion.setTextColor(getResources().getColor(android.R.color.black, null));

                                // Agregar título y descripción al contenedor
                                eventoLayout.addView(tvTitulo);
                                eventoLayout.addView(tvDescripcion);

                                // Agregar contenedor al layout principal
                                layoutEventos.addView(eventoLayout);
                            }
                        }
                    }
                });
    }

}

