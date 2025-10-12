package com.example.greenroots;

public class AdminUsuario {
    public String uid, nombre, email, telefono, rol;  // <-- agregamos rol

    public AdminUsuario() {}

    public AdminUsuario(String uid, String nombre, String email, String telefono, String rol) {
        this.uid = uid;
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.rol = rol;
    }
}
