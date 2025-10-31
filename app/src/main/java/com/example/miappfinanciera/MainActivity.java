package com.example.miappfinanciera;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.airbnb.lottie.LottieAnimationView;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private ImageButton botonTarjeta, volverTarjeta;
    private RecyclerView rv,rv2,rv3;
    private CardView saldo;
    private TextView tv1,tv_Nombre_tarjeta, tv_saldo, saldoTotal,tarjeta1,tarjeta2;
    private EditText etDinero;
    private TarjetaAdapter adapterEnviar, adapterInicio;
    private List<ListElement> tarjetas;
    private BottomNavigationView navView;
    private LinearLayout contentInicio, contentHistorial, contentPago, contentDinero;
    private HistorialAdapter adapterHistorial;
    private List<Transaccion> transaccionesHistorial;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        inicializarRecicleViewInicio();
        inicializarRecicleViewEnviar();
        inicializarBoton();
        navView();
        sesionActiva();
        cargarTarjetasDesdeBD();
        usuarioTarjeta();
        transaccionesHistorial = new ArrayList<>();
        inicializarRecicleViewHistorial();
        restaurarSaldoPrincipal();
    }

    @Override
    protected void onResume() {
        super.onResume();
        restaurarSaldoPrincipal();
    }

    public void sesionActiva() {
        tv1 = findViewById(R.id.tv1);
        SharedPreferences prefs = getSharedPreferences("Sesion", MODE_PRIVATE);


        if (!prefs.contains("sesionActiva")) {

            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        boolean sesionActiva = prefs.getBoolean("sesionActiva", false);
        String email = prefs.getString("email", "Usuario");
        String nombre = obtenerNombrePorEmail(email);

        tv1.setText("Hola, " + nombre);

        if (!sesionActiva) {

            Intent intent = new Intent(this, LoginActivity.class);
            intent.putExtra("skip_splash", true);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        }
    }

    private String obtenerNombrePorEmail(String email) {
        AdminSQLiteOpenHelper dbHelper = new AdminSQLiteOpenHelper(this);
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String nombre = "";
        Cursor cursor = db.rawQuery("SELECT nombre FROM usuarios WHERE email = ?", new String[]{email});

        if (cursor.moveToFirst()) {
            nombre = cursor.getString(0);
        }

        cursor.close();
        db.close();
        return nombre;
    }

    public void navView(){
        navView = findViewById(R.id.nav_view);
        ViewCompat.setOnApplyWindowInsetsListener(navView, (v, insets) -> {
            v.setPadding(0, 0, 0, 0);
            return insets;
        });

        contentInicio = findViewById(R.id.contentInicio);
        contentHistorial = findViewById(R.id.contentHistorial);
        contentPago = findViewById(R.id.contentPago);

        navView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.navigation_enviar) {
                contentInicio.setVisibility(View.GONE);
                contentHistorial.setVisibility(View.GONE);
                contentPago.setVisibility(View.VISIBLE);
                return true;
            } else if (item.getItemId() == R.id.navigation_historial) {
                contentInicio.setVisibility(View.GONE);
                contentHistorial.setVisibility(View.VISIBLE);
                contentPago.setVisibility(View.GONE);
                return true;
            } else {
                contentInicio.setVisibility(View.VISIBLE);
                contentHistorial.setVisibility(View.GONE);
                contentPago.setVisibility(View.GONE);
                return true;
            }
        });
    }

    public void actualizarSaldo(){
        saldoTotal = findViewById(R.id.saldo_total);

        double total = 0;

        if(tarjetas != null && !tarjetas.isEmpty()){
            for (ListElement tarjeta: tarjetas){
                total += tarjeta.getSaldo();
            }
        }

        NumberFormat nf = NumberFormat.getInstance(Locale.getDefault());
        nf.setGroupingUsed(true);
        nf.setMaximumFractionDigits(2);
        String saldoNuevo = nf.format(total);
        saldoTotal.setText(saldoNuevo);
    }

    public void inicializarRecicleViewHistorial(){
        rv3 = findViewById(R.id.rv3);
        rv3.setLayoutManager(new LinearLayoutManager(this));

        adapterHistorial = new HistorialAdapter(transaccionesHistorial, this);
        rv3.setAdapter(adapterHistorial);

        cargarHistorialDesdeBD();
    }

    @SuppressLint("NotifyDataSetChanged")
    private void cargarHistorialDesdeBD() {
        SharedPreferences prefs = getSharedPreferences("Sesion", MODE_PRIVATE);
        String email = prefs.getString("email", "");

        AdminSQLiteOpenHelper dbHelper = new AdminSQLiteOpenHelper(this);
        List<Transaccion> nuevoHistorial = dbHelper.obtenerHistorial(email);

        transaccionesHistorial.clear();
        transaccionesHistorial.addAll(nuevoHistorial);
        adapterHistorial.notifyDataSetChanged();
    }

    public void inicializarRecicleViewEnviar(){
        rv2 = findViewById(R.id.rv2);
        tarjeta1 = findViewById(R.id.tarjeta_1);
        tarjeta2 = findViewById(R.id.tarjeta_2);
        contentDinero = findViewById(R.id.layout_dinero);
        etDinero = findViewById(R.id.et_dinero);

        rv2.setLayoutManager(new LinearLayoutManager(this));

        tarjetas = new ArrayList<>();
        adapterEnviar = new TarjetaAdapter(tarjetas,tarjeta -> {
            if (adapterEnviar.getTarjetasSeleccionadas().contains(tarjeta)){
                adapterEnviar.deseleccionarTarjeta(tarjeta);
                tarjeta1.setVisibility(View.VISIBLE);
                tarjeta2.setVisibility(View.GONE);
            }else{
                adapterEnviar.seleccionarTarjeta(tarjeta);
                if (adapterEnviar.getTarjetasSeleccionadas().size() == 2){
                    tarjeta1.setVisibility(View.GONE);
                    tarjeta2.setVisibility(View.GONE);
                    etDinero.setVisibility(View.VISIBLE);
                    contentDinero.setVisibility(View.VISIBLE);
                    rv2.setVisibility(View.GONE);
                }else if (adapterEnviar.getTarjetasSeleccionadas().size() == 1){
                    tarjeta1.setVisibility(View.GONE);
                    tarjeta2.setVisibility(View.VISIBLE);
                }
            }
        });

        rv2.setAdapter(adapterEnviar);
        cargarTarjetasDesdeBD();
    }

    public void botonEnviar(View view){
        etDinero = findViewById(R.id.et_dinero);
        List<ListElement> tarjetasSeleccionadas = adapterEnviar.getTarjetasSeleccionadas();

        String montoDinero = etDinero.getText().toString();
        if (montoDinero.isEmpty()){
            Toast.makeText(this,"Campo de dinero vacio",Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double monto = Double.parseDouble(montoDinero);
            if (monto <= 0){
                Toast.makeText(this,"El monto debe ser mayor a cero",Toast.LENGTH_SHORT).show();
                return;
            }
            ListElement tarjetaOrigen = tarjetasSeleccionadas.get(0);
            ListElement tarjetaDestino = tarjetasSeleccionadas.get(1);

            AdminSQLiteOpenHelper bdHelper = new AdminSQLiteOpenHelper(this);
            double montoOrigen = bdHelper.obtenerSaldoTarjeta(tarjetaOrigen.getNumero());
            double montoDestino = bdHelper.obtenerSaldoTarjeta(tarjetaDestino.getNumero());

            if (montoOrigen < monto){
                Toast.makeText(this,"No tienes fondos suficientes",Toast.LENGTH_SHORT).show();
                return;
            }

            double nuevoMontoOrigen = montoOrigen - monto;
            double nuevoMontoDestino = montoDestino + monto;

            boolean exitoOrigen = bdHelper.actualizarSaldoTarjeta(tarjetaOrigen.getNumero(),nuevoMontoOrigen);
            boolean exitoDestino = bdHelper.actualizarSaldoTarjeta(tarjetaDestino.getNumero(),nuevoMontoDestino);

            if (exitoOrigen && exitoDestino) {

                SharedPreferences prefs = getSharedPreferences("Sesion", MODE_PRIVATE);
                String email = prefs.getString("email", "");

                AdminSQLiteOpenHelper dbHelper = new AdminSQLiteOpenHelper(this);
                dbHelper.registrarTransaccion(
                        tarjetaOrigen.getNumero(),
                        tarjetaDestino.getNumero(),
                        monto,
                        "EXITOSA",
                        email
                );
                etDinero.setText("");
                mostrarAnimacion("exitosa.json");
                cargarTarjetasDesdeBD();
                cargarHistorialDesdeBD();
                noEnviar(view);
            } else {

                SharedPreferences prefs = getSharedPreferences("Sesion", MODE_PRIVATE);
                String email = prefs.getString("email", "");

                AdminSQLiteOpenHelper dbHelper = new AdminSQLiteOpenHelper(this);
                dbHelper.registrarTransaccion(
                        tarjetaOrigen.getNumero(),
                        tarjetaDestino.getNumero(),
                        monto,
                        "RECHAZADA",
                        email
                );

                mostrarAnimacion("rechazada.json");
                cargarHistorialDesdeBD();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Ingresa un monto válido", Toast.LENGTH_SHORT).show();
        }
    }

    public void noEnviar(View view){
        rv2 = findViewById(R.id.rv2);
        tarjeta1 = findViewById(R.id.tarjeta_1);
        tarjeta2 = findViewById(R.id.tarjeta_2);
        contentDinero = findViewById(R.id.layout_dinero);
        etDinero = findViewById(R.id.et_dinero);

        adapterEnviar.limpiarSeleccion();

        rv2.setVisibility(View.VISIBLE);
        tarjeta1.setVisibility(View.VISIBLE);
        tarjeta2.setVisibility(View.GONE);
        contentDinero.setVisibility(View.GONE);
        etDinero.setVisibility(View.GONE);
    }

    public void inicializarRecicleViewInicio() {
        rv = findViewById(R.id.rv);
        volverTarjeta = findViewById(R.id.volver_tarjeta);
        saldo = findViewById(R.id.rv1);
        botonTarjeta = findViewById(R.id.btnImg);
        tv_Nombre_tarjeta = findViewById(R.id.tv_nombre);
        tv_saldo = findViewById(R.id.tv_saldo);

        rv.setLayoutManager(new LinearLayoutManager(this));

        tarjetas = new ArrayList<>();
        adapterInicio = new TarjetaAdapter(tarjetas, tarjeta -> {
            adapterInicio.mostrarSolo(tarjeta);
            volverTarjeta.setVisibility(View.VISIBLE);
            saldo.setVisibility(View.VISIBLE);
            botonTarjeta.setVisibility(View.GONE);
            NumberFormat nf = NumberFormat.getInstance(Locale.getDefault());
            nf.setGroupingUsed(true);
            nf.setMaximumFractionDigits(2);
            String saldoFormateado = nf.format(tarjeta.getSaldo());

            tv_saldo.setText(saldoFormateado);
            tv_Nombre_tarjeta.setText(tarjeta.getNombreTarjeta());

            ImageButton btnEditar = saldo.findViewById(R.id.btn_editar_nombre);
            if (!"Principal".equals(tarjeta.getNombreTarjeta())) {
                btnEditar.setVisibility(View.VISIBLE);
                btnEditar.setOnClickListener(v -> mostrarDialogoEditarNombre(tarjeta));
            } else {
                btnEditar.setVisibility(View.GONE);
            }
        });

        rv.setAdapter(adapterInicio);

        volverTarjeta.setOnClickListener(v -> {
            adapterInicio.restaurarLista();
            volverTarjeta.setVisibility(View.GONE);
            saldo.setVisibility(View.GONE);
            botonTarjeta.setVisibility(View.VISIBLE);
        });

        cargarTarjetasDesdeBD();
    }

    private void mostrarDialogoEditarNombre(ListElement tarjeta) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Editar nombre de tarjeta");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        input.setText(tarjeta.getNombreTarjeta());
        InputFilter[] filters = new InputFilter[] {
                new InputFilter.LengthFilter(18)
        };
        input.setFilters(filters);
        builder.setView(input);

        builder.setPositiveButton("Guardar", (dialog, which) -> {
            String nuevoNombre = input.getText().toString().trim();
            if (nuevoNombre.isEmpty()) {
                Toast.makeText(this,"no puede estar vacio",Toast.LENGTH_SHORT).show();
                return;
            }
            actualizarNombreTarjeta(tarjeta.getNumero(), nuevoNombre);
        });
        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private void actualizarNombreTarjeta(String numeroTarjeta, String nuevoNombre) {
        AdminSQLiteOpenHelper dbHelper = new AdminSQLiteOpenHelper(this);
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("nombre_tarjeta", nuevoNombre);

        int rowsAffected = db.update("tarjetas", values, "pan = ?", new String[]{numeroTarjeta});
        db.close();

        if (rowsAffected > 0) {
            cargarTarjetasDesdeBD();
            Toast.makeText(this, "Nombre actualizado", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Error al actualizar", Toast.LENGTH_SHORT).show();
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private void cargarTarjetasDesdeBD() {
        SharedPreferences prefs = getSharedPreferences("Sesion", MODE_PRIVATE);
        String email = prefs.getString("email", "");

        AdminSQLiteOpenHelper dbHelper = new AdminSQLiteOpenHelper(this);
        List<ListElement> nuevasTarjetas = dbHelper.obtenerTarjetasPorEmail(email);

        runOnUiThread(() -> {
            tarjetas.clear();
            tarjetas.addAll(nuevasTarjetas);

            if (adapterInicio != null) {
                adapterInicio.actualizarDatosCompletos(nuevasTarjetas);
                adapterInicio.notifyDataSetChanged();
            }

            if (adapterEnviar != null) {
                adapterEnviar.actualizarDatosCompletos(nuevasTarjetas);
                adapterEnviar.notifyDataSetChanged();
            }

            actualizarSaldo();
        });
    }

    public void usuarioTarjeta() {
        SharedPreferences prefs = getSharedPreferences("Sesion", MODE_PRIVATE);
        String email = prefs.getString("email", "");

        AdminSQLiteOpenHelper dbHelper = new AdminSQLiteOpenHelper(this);
        if (!dbHelper.tieneTarjetas(email)) {
            añadirTarjetaAutomatica();

            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("tarjetaInicialCreada", true);
            editor.apply();
        }
    }

    private void añadirTarjetaAutomatica() {
        SharedPreferences prefs = getSharedPreferences("Sesion", MODE_PRIVATE);
        String email = prefs.getString("email", "");
        String nombre = obtenerNombrePorEmail(email);

        String pan = generarPAN();
        String vencimiento = generarFechaVencimiento();
        double saldo = 5000000;
        String nombreTarjeta = "Principal";

        AdminSQLiteOpenHelper dbHelper = new AdminSQLiteOpenHelper(this);
        boolean insertada = dbHelper.insertarTarjeta(pan, nombre.toUpperCase(), vencimiento, saldo, email,nombreTarjeta);

        if (insertada) {
            runOnUiThread(() -> {
                cargarTarjetasDesdeBD();
                Toast.makeText(this, "¡Tarjeta principal creada!", Toast.LENGTH_SHORT).show();
            });
        } else {
            runOnUiThread(() -> {
                Toast.makeText(this, "Error al crear tarjeta automática", Toast.LENGTH_SHORT).show();
            });
        }
    }

    public void restaurarSaldoPrincipal(){
        SharedPreferences pref = getSharedPreferences("Sesion",MODE_PRIVATE);
        String email = pref.getString("email","");

        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd", Locale.getDefault());
        String hoy = sdf.format(new Date());

        String ultimaVerificacion = pref.getString("ultimaVerificacion","");

        if (!hoy.equalsIgnoreCase(ultimaVerificacion)){
            AdminSQLiteOpenHelper bdHelper = new AdminSQLiteOpenHelper(this);
            List<ListElement> tarjetas = bdHelper.obtenerTarjetasPorEmail(email);

            for (ListElement tarjeta: tarjetas){
                if ("Principal".equalsIgnoreCase(tarjeta.getNombreTarjeta())){
                    if (tarjeta.getSaldo() < 2000000){
                        boolean exito = bdHelper.actualizarSaldoTarjeta(tarjeta.getNumero(),5000000);
                        if (exito){
                            runOnUiThread(() -> {
                                cargarTarjetasDesdeBD();
                            });
                        }
                    }
                    break;
                }
            }
            SharedPreferences.Editor editor = pref.edit();
            editor.putString("ultimaVerificacion", hoy);
            editor.apply();
        }
    }
    public void inicializarBoton(){
        botonTarjeta = findViewById(R.id.btnImg);
        botonTarjeta.setOnClickListener(v -> añadirTarjeta());
    }

    public void cerrarSesion(View view) {
        SharedPreferences prefs = getSharedPreferences("Sesion", MODE_PRIVATE);

        String ultimaVerificacion = prefs.getString("ultimaVerificacion", "");

        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();

        if(!ultimaVerificacion.isEmpty()) {
            editor.putString("ultimaVerificacion", ultimaVerificacion);
        }
        editor.apply();

        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
    
    public String generarPAN() {
        StringBuilder pan = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            pan.append((int) (Math.random() * 10));
            if ((i + 1) % 4 == 0 && i != 15) {
                pan.append(" ");
            }
        }
        return pan.toString();
    }

    @SuppressLint("DefaultLocale")
    public String generarFechaVencimiento() {
        int mes = (int) (Math.random() * 12) + 1;
        int año = (int) (Math.random() * 5) + 26;
        return String.format("%02d/%02d", mes, año);
    }


    public void añadirTarjeta() {
        SharedPreferences prefs = getSharedPreferences("Sesion", MODE_PRIVATE);
        String email = prefs.getString("email", "");

        AdminSQLiteOpenHelper dbHelper = new AdminSQLiteOpenHelper(this);
        if (dbHelper.tieneTarjetas(email)) {
            String nombre = obtenerNombrePorEmail(email);
            String pan = generarPAN();
            String vencimiento = generarFechaVencimiento();
            double saldo = 1000000;
            String nombreTarjeta = "";

            boolean insertada = dbHelper.insertarTarjeta(pan, nombre.toUpperCase(), vencimiento, saldo, email,nombreTarjeta);

            if (insertada) {
                cargarTarjetasDesdeBD();
                Toast.makeText(this, "Tarjeta añadida correctamente", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Error al añadir tarjeta", Toast.LENGTH_SHORT).show();
            }
        } else {
            añadirTarjetaAutomatica();
        }
    }


    @SuppressLint({"GestureBackNavigation", "MissingSuperCall"})
    @Override
    public void onBackPressed(){
        Toast.makeText(MainActivity.this, "Debes cerrar sesión desde el botón", Toast.LENGTH_SHORT).show();
    }

    private void mostrarAnimacion(String nombreAnimacion) {
        LottieAnimationView lottieView = findViewById(R.id.lottieAnim);
        lottieView.setAnimation(nombreAnimacion);
        lottieView.setVisibility(View.VISIBLE);
        lottieView.playAnimation();

        lottieView.addAnimatorListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationEnd(Animator animation) {
                lottieView.setVisibility(View.GONE);
            }

            @Override public void onAnimationStart(Animator animation) {}
            @Override public void onAnimationCancel(Animator animation) {}
            @Override public void onAnimationRepeat(Animator animation) {}
        });
    }
}