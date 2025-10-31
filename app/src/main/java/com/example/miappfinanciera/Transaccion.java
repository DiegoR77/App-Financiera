package com.example.miappfinanciera;

public class Transaccion {
    private String panOrigen;
    private String panDestino;
    private double monto;
    private String fecha;
    private String estado;

    public Transaccion(String panOrigen, String panDestino, double monto, String fecha, String estado) {
        this.panOrigen = panOrigen;
        this.panDestino = panDestino;
        this.monto = monto;
        this.fecha = fecha;
        this.estado = estado;
    }

    public String getPanOrigen() { return panOrigen; }
    public String getPanDestino() { return panDestino; }
    public double getMonto() { return monto; }
    public String getFecha() { return fecha; }
    public String getEstado() { return estado; }
}