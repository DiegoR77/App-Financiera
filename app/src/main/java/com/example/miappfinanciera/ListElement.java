package com.example.miappfinanciera;

public class ListElement {
    private String numero;
    private String titular;
    private String vencimiento;
    private double saldo;
    private String nombreTarjeta;

    public ListElement(String numero, String titular, String vencimiento, double saldo, String nombreTarjeta) {
        this.numero = numero;
        this.titular = titular;
        this.vencimiento = vencimiento;
        this.saldo = saldo;
        this.nombreTarjeta = nombreTarjeta;
    }


    public String getNumero() { return numero; }
    public String getTitular() { return titular; }
    public String getVencimiento() { return vencimiento; }

    public double getSaldo() { return saldo; }
    public void setSaldo(double saldo) { this.saldo = saldo; }
    public String getNombreTarjeta() { return nombreTarjeta; }
}
