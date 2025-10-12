package com.example.greenroots;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    EditText edtNombre, edtEmailRegister, edtPasswordRegister;
    Button btnRegister;
    TextView txtGoLogin;
    RadioGroup radioGroupTipo;
    RadioButton radioVoluntario, radioGobierno, radioAdministrador;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        edtNombre = findViewById(R.id.edtNombre);
        edtEmailRegister = findViewById(R.id.edtEmailRegister);
        edtPasswordRegister = findViewById(R.id.edtPasswordRegister);
        btnRegister = findViewById(R.id.btnRegister);
        txtGoLogin = findViewById(R.id.txtGoLogin);
        radioGroupTipo = findViewById(R.id.radioGroupTipo);
        radioVoluntario = findViewById(R.id.radioVoluntario);
        radioGobierno = findViewById(R.id.radioGobierno);
        radioAdministrador = findViewById(R.id.radioAdministrador);

        txtGoLogin.setOnClickListener(v ->
                startActivity(new Intent(RegisterActivity.this, LoginActivity.class))
        );

        btnRegister.setOnClickListener(v -> {
            if (validarCamposRegistro()) {
                String nombre = edtNombre.getText().toString().trim();
                String correo = edtEmailRegister.getText().toString().trim();
                String password = edtPasswordRegister.getText().toString().trim();

                String tipo;

                // Validación de correo según rol
                if (radioVoluntario.isChecked()) {
                    tipo = "Voluntario";
                    if (!correo.matches("^[\\w.-]+@(gmail\\.com|hotmail\\.com)$")) {
                        edtEmailRegister.setError("Solo se permiten correos @gmail.com o @hotmail.com para Voluntarios");
                        edtEmailRegister.requestFocus();
                        return;
                    }
                } else if (radioGobierno.isChecked()) {
                    tipo = "Gobierno";
                    if (!correo.endsWith("@gob.ut.com") && !correo.endsWith("@gobtest.com")) {
                        edtEmailRegister.setError("Correo no válido para Gobierno");
                        edtEmailRegister.requestFocus();
                        return;
                    }
                } else { // Administrador
                    tipo = "Administrador";
                    if (!correo.endsWith("@admin.ut.com")) {
                        edtEmailRegister.setError("Correo no válido para Administrador");
                        edtEmailRegister.requestFocus();
                        return;
                    }
                }

                // Registro en FirebaseAuth
                mAuth.createUserWithEmailAndPassword(correo, password)
                        .addOnCompleteListener(RegisterActivity.this, task -> {
                            if (task.isSuccessful()) {
                                String uid = mAuth.getCurrentUser().getUid();

                                // Guardar datos en Firestore
                                Map<String, Object> usuario = new HashMap<>();
                                usuario.put("nombre", nombre);
                                usuario.put("email", correo);
                                usuario.put("rol", tipo);

                                db.collection("usuarios").document(uid).set(usuario)
                                        .addOnCompleteListener(task1 -> {
                                            Toast.makeText(RegisterActivity.this, "Registro exitoso", Toast.LENGTH_SHORT).show();
                                            edtNombre.postDelayed(() -> {
                                                startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                                                finish();
                                            }, 1000);
                                        });

                            } else {
                                // Verificar si el correo ya está en uso
                                if (task.getException() instanceof FirebaseAuthUserCollisionException) {
                                    edtEmailRegister.setError("El correo ya está en uso. Inicia sesión o usa otro.");
                                    edtEmailRegister.requestFocus();
                                } else {
                                    Toast.makeText(RegisterActivity.this,
                                            "Error: " + task.getException().getMessage(),
                                            Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
            }
        });
    }

    private boolean validarCamposRegistro() {
        String nombre = edtNombre.getText().toString().trim();
        String email = edtEmailRegister.getText().toString().trim();
        String password = edtPasswordRegister.getText().toString().trim();

        // Validación del nombre
        if (nombre.isEmpty()) {
            edtNombre.setError("Ingresa tu nombre");
            edtNombre.requestFocus();
            return false;
        }
        if (nombre.length() < 3) {
            edtNombre.setError("El nombre debe tener al menos 3 letras");
            edtNombre.requestFocus();
            return false;
        }
        if (!nombre.matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+")) {
            edtNombre.setError("Solo letras y espacios permitidos");
            edtNombre.requestFocus();
            return false;
        }

        // Validación del correo
        if (email.isEmpty()) {
            edtEmailRegister.setError("Ingresa tu correo");
            edtEmailRegister.requestFocus();
            return false;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmailRegister.setError("Correo no válido");
            edtEmailRegister.requestFocus();
            return false;
        }
        if (email.length() > 40) {
            edtEmailRegister.setError("Correo demasiado largo");
            edtEmailRegister.requestFocus();
            return false;
        }

        // Validación de la contraseña
        if (password.isEmpty()) {
            edtPasswordRegister.setError("Ingresa tu contraseña");
            edtPasswordRegister.requestFocus();
            return false;
        }
        if (password.length() < 6) {
            edtPasswordRegister.setError("Contraseña demasiado corta");
            edtPasswordRegister.requestFocus();
            return false;
        }
        if (password.length() > 16) {
            edtPasswordRegister.setError("Contraseña demasiado larga");
            edtPasswordRegister.requestFocus();
            return false;
        }

        // Validación del rol
        if (!radioVoluntario.isChecked() && !radioGobierno.isChecked() && !radioAdministrador.isChecked()) {
            Toast.makeText(this, "Selecciona un rol", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }
}
