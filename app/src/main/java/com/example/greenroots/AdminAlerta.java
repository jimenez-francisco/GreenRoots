package com.example.greenroots;

import com.google.firebase.Timestamp;

public class AdminAlerta {
    public String id;
    public String titulo;
    public String descripcion;
    public Timestamp fecha; // Timestamp de Firestore
    public String voluntario; // Quién envió la alerta

    public AdminAlerta() {}

    public AdminAlerta(String id, String titulo, String descripcion, Timestamp fecha, String voluntario) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.fecha = fecha;
        this.voluntario = voluntario;
    }
}
