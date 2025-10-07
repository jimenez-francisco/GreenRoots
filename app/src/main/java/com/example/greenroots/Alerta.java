package com.example.greenroots;

public class Alerta {
    private String id;
    private String texto;
    private boolean cumplido;

    public Alerta(String id, String texto, boolean cumplido) {
        this.id = id;
        this.texto = texto;
        this.cumplido = cumplido;
    }

    public String getId() {
        return id;
    }

    public String getTexto() {
        return texto;
    }

    public boolean isCumplido() {
        return cumplido;
    }

    public void setCumplido(boolean cumplido) {
        this.cumplido = cumplido;
    }
}
