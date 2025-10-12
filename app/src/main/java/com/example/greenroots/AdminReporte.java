package com.example.greenroots;

import com.google.firebase.Timestamp;

public class AdminReporte {
    public String id;
    public String titulo;
    public String contenido;
    public Timestamp fecha; // Timestamp de Firestore
    public String usuario;

    public AdminReporte() {}

    public AdminReporte(String id, String titulo, String contenido, Timestamp fecha, String usuario) {
        this.id = id;
        this.titulo = titulo;
        this.contenido = contenido;
        this.fecha = fecha;
        this.usuario = usuario;
    }
}
