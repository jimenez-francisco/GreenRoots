package com.example.greenroots;

import com.google.firebase.Timestamp;

public class AdminEvento {
    public String id;
    public String titulo;
    public String descripcion;
    public Timestamp fecha;
    public String autor;

    public AdminEvento() {}

    public AdminEvento(String id, String titulo, String descripcion, Timestamp fecha, String autor) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.fecha = fecha;
        this.autor = autor;
    }
}
