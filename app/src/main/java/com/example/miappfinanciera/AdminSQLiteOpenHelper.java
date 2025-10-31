package com.example.miappfinanciera;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.widget.Toast;

import androidx.annotation.Nullable;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AdminSQLiteOpenHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "UsuariosDB";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_NAME = "usuarios";
    public AdminSQLiteOpenHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_NAME + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT, " +
                "email TEXT UNIQUE, " +
                "celular TEXT, " +
                "documento TEXT, " +
                "contraseña TEXT)");

        db.execSQL("CREATE TABLE tarjetas (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "pan TEXT, " +
                "nombre TEXT, " +
                "vencimiento TEXT, " +
                "saldo REAL, " +
                "email TEXT, " +
                "nombre_tarjeta TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS historial (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "pan_origen TEXT, " +
                "pan_destino TEXT, " +
                "monto REAL, " +
                "fecha TEXT, " +
                "estado TEXT, " +
                "email_usuario TEXT)");
    }


    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS tarjetas");
        db.execSQL("DROP TABLE IF EXISTS historial");
        onCreate(db);
    }



    public boolean insertarUsuario(String nombre, String email, String celular, String documento, String contraseña) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nombre", nombre.trim());
        values.put("email", email);
        values.put("celular", celular);
        values.put("documento", documento);
        values.put("contraseña", contraseña);

        long resultado = db.insert(TABLE_NAME, null, values);
        db.close();
        return resultado != -1;
    }

    public boolean insertarTarjeta(String pan, String nombre, String vencimiento, double saldo, String email,String nombreTarjeta) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("pan", pan);
        values.put("nombre", nombre);
        values.put("vencimiento", vencimiento);
        values.put("saldo", saldo);
        values.put("email", email);
        values.put("nombre_tarjeta", nombreTarjeta);

        long resultado = db.insert("tarjetas", null, values);
        db.close();
        return resultado != -1;
    }

    public List<ListElement> obtenerTarjetasPorEmail(String email) {
        List<ListElement> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT pan, nombre, vencimiento, saldo, nombre_tarjeta FROM tarjetas WHERE email = ?", new String[]{email});

        if (cursor.moveToFirst()) {
            do {
                String pan = cursor.getString(0);
                String nombre = cursor.getString(1);
                String vencimiento = cursor.getString(2);
                double saldo = cursor.getDouble(3);
                String nombreTarjeta = cursor.getString(4);

                lista.add(new ListElement(pan, nombre, vencimiento, saldo,nombreTarjeta));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return lista;
    }

    public boolean validarUsuario(String email, String contraseña) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM usuarios WHERE email=? AND contraseña=?",
                new String[]{email, contraseña});
        boolean existe = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return existe;
    }

    public boolean tieneTarjetas(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM tarjetas WHERE email = ?", new String[]{email});
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();
        db.close();
        return count > 0;
    }


    public boolean actualizarSaldoTarjeta(String pan, double nuevoSaldo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("saldo", nuevoSaldo);

        int rowsAffected = db.update("tarjetas", values, "pan = ?", new String[]{pan});
        db.close();
        return rowsAffected > 0;
    }

    public double obtenerSaldoTarjeta(String pan) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT saldo FROM tarjetas WHERE pan = ?", new String[]{pan});

        double saldo = 0;
        if (cursor.moveToFirst()) {
            saldo = cursor.getDouble(0);
        }

        cursor.close();
        db.close();
        return saldo;
    }

    public boolean registrarTransaccion(String panOrigen, String panDestino, double monto, String estado, String emailUsuario) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());
        String fecha = sdf.format(new Date());

        values.put("pan_origen", panOrigen);
        values.put("pan_destino", panDestino);
        values.put("monto", monto);
        values.put("fecha", fecha);
        values.put("estado", estado);
        values.put("email_usuario", emailUsuario);

        long resultado = db.insert("historial", null, values);
        db.close();
        return resultado != -1;
    }

    public List<Transaccion> obtenerHistorial(String emailUsuario) {
        List<Transaccion> historial = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT pan_origen, pan_destino, monto, fecha, estado FROM historial " +
                "WHERE email_usuario = ? ORDER BY fecha DESC", new String[]{emailUsuario});

        if (cursor.moveToFirst()) {
            do {
                String panOrigen = cursor.getString(0);
                String panDestino = cursor.getString(1);
                double monto = cursor.getDouble(2);
                String fecha = cursor.getString(3);
                String estado = cursor.getString(4);

                historial.add(new Transaccion(panOrigen, panDestino, monto, fecha, estado));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return historial;
    }
}

