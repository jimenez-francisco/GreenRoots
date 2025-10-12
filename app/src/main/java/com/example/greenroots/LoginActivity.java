package com.example.greenroots;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    EditText edtEmail, edtPassword;
    Button btnLogin;
    TextView txtGoRegister;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        txtGoRegister = findViewById(R.id.txtGoRegister);

        txtGoRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class))
        );

        btnLogin.setOnClickListener(v -> {
            if (validarCamposLogin()) {
                String email = edtEmail.getText().toString().trim();
                String password = edtPassword.getText().toString().trim();

                mAuth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener(LoginActivity.this, task -> {
                            if (task.isSuccessful()) {
                                String userId = mAuth.getCurrentUser().getUid();

                                // Revisar rol en Firestore
                                db.collection("usuarios").document(userId).get()
                                        .addOnSuccessListener(documentSnapshot -> {
                                            if (documentSnapshot.exists()) {
                                                String rol = documentSnapshot.getString("rol");
                                                if (rol != null) {
                                                    Intent intent;
                                                    switch (rol.toLowerCase()) {
                                                        case "voluntario":
                                                            intent = new Intent(LoginActivity.this, VoluntarioActivity.class);
                                                            intent.putExtra("userId", userId);
                                                            startActivity(intent);
                                                            break;
                                                        case "gobierno":
                                                            intent = new Intent(LoginActivity.this, GobiernoActivity.class);
                                                            intent.putExtra("userId", userId);
                                                            startActivity(intent);
                                                            break;
                                                        case "administrador":
                                                            intent = new Intent(LoginActivity.this, AdminActivity.class);
                                                            intent.putExtra("userId", userId);
                                                            startActivity(intent);
                                                            break;
                                                        default:
                                                            Toast.makeText(LoginActivity.this, "Usuario sin rol válido", Toast.LENGTH_SHORT).show();
                                                            return;
                                                    }
                                                    finish();
                                                } else {
                                                    Toast.makeText(LoginActivity.this, "Usuario sin rol asignado", Toast.LENGTH_SHORT).show();
                                                }
                                            } else {
                                                Toast.makeText(LoginActivity.this, "Usuario sin rol asignado", Toast.LENGTH_SHORT).show();
                                            }
                                        })
                                        .addOnFailureListener(e ->
                                                Toast.makeText(LoginActivity.this, "Error al obtener rol", Toast.LENGTH_SHORT).show()
                                        );

                            } else {
                                Exception e = task.getException();
                                String errorMessage = "Contraseña o Correo incorrecto";

                                if (e != null) {
                                    if (e instanceof FirebaseAuthInvalidCredentialsException) {
                                        errorMessage = "Contraseña incorrecta";
                                        edtPassword.setError(errorMessage);
                                        edtPassword.requestFocus();
                                    } else if (e instanceof FirebaseAuthInvalidUserException) {
                                        errorMessage = "Usuario no registrado";
                                        edtEmail.setError(errorMessage);
                                        edtEmail.requestFocus();
                                    }
                                }

                                Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });
    }

    private boolean validarCamposLogin() {
        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();

        if (email.isEmpty()) {
            edtEmail.setError("Ingresa tu correo");
            edtEmail.requestFocus();
            return false;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Correo no válido");
            edtEmail.requestFocus();
            return false;
        }
        if (password.isEmpty()) {
            edtPassword.setError("Ingresa tu contraseña");
            edtPassword.requestFocus();
            return false;
        }
        if (password.length() < 6) {
            edtPassword.setError("Contraseña demasiado corta");
            edtPassword.requestFocus();
            return false;
        }
        return true;
    }
}
