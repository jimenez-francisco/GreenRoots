package com.example.greenroots;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Random;

import org.osmdroid.api.IMapController;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.config.Configuration;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

public class GobiernoActivity extends AppCompatActivity {

    Button btnEventos, btnCerrarSesionGob;
    TextView tvBienvenida, tvVoluntariosInfo, tvAlertasInfo, tvReportesInfo;
    TextView tvSensorHumedad, tvEstadoSuelo;
    LinearLayout layoutEventos;
    TextView tvEventosTitulo;
    FirebaseFirestore db;

    MapView mapViewSensores;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gobierno);

        db = FirebaseFirestore.getInstance();

        tvBienvenida = findViewById(R.id.tvBienvenida);
        tvVoluntariosInfo = findViewById(R.id.tvVoluntariosInfo);
        tvAlertasInfo = findViewById(R.id.tvAlertasInfo);
        tvReportesInfo = findViewById(R.id.tvReportesInfo);
        tvSensorHumedad = findViewById(R.id.tvSensorHumedad);
        tvEstadoSuelo = findViewById(R.id.tvEstadoSuelo);
        btnCerrarSesionGob = findViewById(R.id.btnCerrarSesionGob);
        layoutEventos = findViewById(R.id.layoutEventos);
        tvEventosTitulo = findViewById(R.id.tvEventosTitulo);

        tvBienvenida.setText("Bienvenido, Gobierno");

        mapViewSensores = findViewById(R.id.mapViewSensores);
        Configuration.getInstance().load(getApplicationContext(),
                getSharedPreferences("osmdroid", MODE_PRIVATE));
        mapViewSensores.setMultiTouchControls(true);
        IMapController mapController = mapViewSensores.getController();
        mapController.setZoom(14.5);
        mapController.setCenter(new GeoPoint(25.6615, -100.3090));

        actualizarContadores();

        // Simulación de humedad inicial
        Random random = new Random();
        int humedad = random.nextInt(101);
        tvSensorHumedad.setText("Humedad: " + humedad + "%");
        if (humedad > 60) tvEstadoSuelo.setText("Estado: Tierra fértil ✅");
        else if (humedad > 30) tvEstadoSuelo.setText("Estado: Humedad baja ⚠️");
        else tvEstadoSuelo.setText("Estado: No apta ❌");

        cargarSensores();

        tvVoluntariosInfo.setOnClickListener(v -> startActivity(new Intent(this, ListaVoluntariosActivity.class)));
        tvAlertasInfo.setOnClickListener(v -> startActivity(new Intent(this, AlertasActivity.class)));
        tvReportesInfo.setOnClickListener(v -> startActivity(new Intent(this, ReportesActivity.class)));

        btnCerrarSesionGob.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        layoutEventos.setOnClickListener(v -> startActivity(new Intent(this, EventosActivity.class)));
    }

    private void actualizarContadores() {
        // Voluntarios
        db.collection("voluntarios").addSnapshotListener((value, error) -> {
            if (error != null) tvVoluntariosInfo.setText("Voluntarios: Error");
            else if (value != null) tvVoluntariosInfo.setText("Voluntarios: " + value.size());
        });

        // Alertas
        db.collection("alertas").addSnapshotListener((value, error) -> {
            if (error != null) tvAlertasInfo.setText("Alertas: Error");
            else if (value != null) tvAlertasInfo.setText("Alertas: " + value.size());
        });
    }

    private void cargarSensores() {
        mapViewSensores.getOverlays().clear();

        // 🌳 Áreas verdes (parques)
        GeoPoint[] areasVerdes = {
                new GeoPoint(25.6720, -100.4580),
                new GeoPoint(25.6780, -100.4630),
                new GeoPoint(25.6700, -100.4620),
                new GeoPoint(25.6740, -100.4655)
        };

        // 🚧 Zonas construcción / amarillos
        GeoPoint[] construccion = {
                new GeoPoint(25.6708, -100.4505),
                new GeoPoint(25.6760, -100.4660),
                new GeoPoint(25.6680, -100.4530)
        };

        // 🏜️ Zonas rojas / panteones
        GeoPoint[] panteones = {
                new GeoPoint(25.6655, -100.4688),
                new GeoPoint(25.6732, -100.4725),
                new GeoPoint(25.6620, -100.4760)
        };

        agregarMarcadores(areasVerdes, "Parque / Área verde 🌱", "verde");
        agregarMarcadores(construccion, "Zona en construcción ⚠️", "amarillo");
        agregarMarcadores(panteones, "Panteón / Tierra no fértil ❌", "rojo");

        try {
            GpsMyLocationProvider locationProvider = new GpsMyLocationProvider(this);
            MyLocationNewOverlay myLocationOverlay = new MyLocationNewOverlay(locationProvider, mapViewSensores);
            myLocationOverlay.enableMyLocation();
            myLocationOverlay.setDrawAccuracyEnabled(true);
            mapViewSensores.getOverlays().add(myLocationOverlay);

            myLocationOverlay.runOnFirstFix(() -> runOnUiThread(() -> {
                GeoPoint miPos = myLocationOverlay.getMyLocation();
                if (miPos != null) {
                    mapViewSensores.getController().animateTo(miPos);
                    mapViewSensores.getController().setZoom(16.0);
                }
            }));
        } catch (Exception e) {
            Toast.makeText(this, "No se pudo obtener la ubicación actual", Toast.LENGTH_SHORT).show();
        }

        mapViewSensores.invalidate();
    }

    private void agregarMarcadores(GeoPoint[] puntos, String tituloBase, String color) {
        for (GeoPoint punto : puntos) {
            Marker marker = new Marker(mapViewSensores);
            marker.setPosition(punto);
            marker.setTitle(tituloBase);

            switch (color) {
                case "verde":
                    marker.setIcon(getResources().getDrawable(R.drawable.ic_marker_verde, null));
                    break;
                case "amarillo":
                    marker.setIcon(getResources().getDrawable(R.drawable.ic_marker_amarillo, null));
                    break;
                case "rojo":
                    marker.setIcon(getResources().getDrawable(R.drawable.ic_marker_rojo, null));
                    break;
            }

            marker.setOnMarkerClickListener((m, mapView) -> {
                // Actualizar TextViews
                if (color.equals("verde")) {
                    tvSensorHumedad.setText("Humedad: >60%");
                    tvEstadoSuelo.setText("Estado: " + m.getTitle());
                } else if (color.equals("amarillo")) {
                    tvSensorHumedad.setText("Humedad: 31-60%");
                    tvEstadoSuelo.setText("Estado: " + m.getTitle());
                } else {
                    tvSensorHumedad.setText("Humedad: <30%");
                    tvEstadoSuelo.setText("Estado: " + m.getTitle());
                }

                // Mostrar Toast al tocar
                Toast.makeText(this, tvEstadoSuelo.getText().toString(), Toast.LENGTH_SHORT).show();
                return true;
            });

            mapViewSensores.getOverlays().add(marker);
        }
    }
}
