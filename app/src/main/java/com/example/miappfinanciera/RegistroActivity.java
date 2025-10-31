package com.example.miappfinanciera;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class RegistroActivity extends AppCompatActivity {

    private EditText et1,et2,et3,et4,et5;
    private CheckBox checkBox;
    private Button botonCuenta;
    private ImageButton btnMostrarContraseña;
    private boolean contraseñaVisible;
    private LinearLayout terminos,registro;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registro);
        et1 = findViewById(R.id.et1);
        et2 = findViewById(R.id.et2);
        et3 = findViewById(R.id.et3);
        et4 = findViewById(R.id.et4);
        et5 = findViewById(R.id.et5);
        checkBox = findViewById(R.id.check);
        botonCuenta = findViewById(R.id.btn1);
        onClick();
        addFocusAnimation(et1);
        addFocusAnimation(et2);
        addFocusAnimation(et3);
        addFocusAnimation(et4);
        addFocusAnimation(et5);


        validarCampos(et2,"email");
        validarCampos(et1,"nombre");
        validarCampos(et3,"celular");

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }



    public void termino(View view){
        terminos = findViewById(R.id.terminos);
        registro = findViewById(R.id.registro);
        terminos.setVisibility(View.VISIBLE);
        registro.setVisibility(View.GONE);
    }

    public void validarCampos(EditText editText, String tipo){
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                if (tipo.equalsIgnoreCase("email")){
                    if (!s.toString().contains("@")){
                        editText.setError("Debe tener el @");
                        return;
                    }else if (!s.toString().contains(".com")){
                        editText.setError("Debe tener .com");
                    }
                }

                if (tipo.equalsIgnoreCase("nombre")){
                    if (!s.toString().matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ ]*")) {
                        et1.setError("Solo letras permitidas");
                    }
                }

                if (tipo.equalsIgnoreCase("celular")){
                    if (!s.toString().matches("\\d*")) {
                        et4.setError("Solo números permitidos");
                    }
                }
            }
        });
    }

    private void addFocusAnimation(EditText editText) {
        editText.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                Animation anim = AnimationUtils.loadAnimation(this, R.anim.edit_focus_anim);
                v.startAnimation(anim);
            }
        });
    }
    public void crearCuenta(View view) {
        String nombre = et1.getText().toString().trim();
        String correo = et2.getText().toString().trim();
        String celular = et3.getText().toString().trim();
        String documento = et4.getText().toString().trim();
        String contraseña = et5.getText().toString().trim();

        if (nombre.isEmpty() || correo.isEmpty() || contraseña.isEmpty() || celular.isEmpty() || documento.isEmpty()) {
            Toast.makeText(this, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show();
            botonCuenta.setEnabled(true);
            return;
        }

        if (nombre.length() < 3 || nombre.length() > 30) {
            Toast.makeText(this, "El nombre debe tener entre 3 y 30 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }

        if (correo.length() < 11 || correo.length() > 40) {
            Toast.makeText(this, "El correo debe tener entre 11 y 50 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }

        if (contraseña.length() < 6 || contraseña.length() > 20) {
            Toast.makeText(this, "La contraseña debe tener entre 6 y 20 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }

        if (celular.length() < 10 || celular.length() > 15) {
            Toast.makeText(this, "El celular debe tener entre 10 y 15 dígitos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (documento.length() < 10) {
            Toast.makeText(this, "El documento debe tener 10 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!checkBox.isChecked()){
            Toast.makeText(this,"Debe aceptar terminos y condiciones",Toast.LENGTH_SHORT).show();
            return;
        }

        AdminSQLiteOpenHelper bd = new AdminSQLiteOpenHelper(this);
        boolean insertado = bd.insertarUsuario(nombre, correo, celular, documento, contraseña);

        if (insertado) {
            Toast.makeText(this, "Usuario registrado correctamente", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.putExtra("desdeRegistro", true);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Error al registrar usuario", Toast.LENGTH_SHORT).show();
        }

    }

    public void onClick (){
        btnMostrarContraseña = findViewById(R.id.btn_contraseña);
        btnMostrarContraseña.setOnClickListener(v -> toggleVisibilidadContraseña());
    }

    private void toggleVisibilidadContraseña() {
        if (contraseñaVisible) {
            et5.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            btnMostrarContraseña.setImageResource(R.drawable.ic_eye_close);
        } else {
            et5.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            btnMostrarContraseña.setImageResource(R.drawable.ic_eye);
        }

        et5.setSelection(et5.getText().length());
        contraseñaVisible = !contraseñaVisible;
    }


    public void volverLogin(View view){
        Intent intent = new Intent(this, LoginActivity.class);
        intent.putExtra("desdeRegistro", true);
        startActivity(intent);
        finish();
    }

    public void volverRegistro(View view){
        terminos = findViewById(R.id.terminos);
        registro = findViewById(R.id.registro);
        terminos.setVisibility(View.GONE);
        registro.setVisibility(View.VISIBLE);
    }

    private void hideSystemUI() {
        View decorView = getWindow().getDecorView();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController controller = decorView.getWindowInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.systemBars());
                controller.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                );
            }
        } else {
            decorView.setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
                            View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
                            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                            View.SYSTEM_UI_FLAG_FULLSCREEN
            );
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            hideSystemUI();
        }
    }

    @SuppressLint({"GestureBackNavigation", "MissingSuperCall"})
    @Override
    public void onBackPressed(){
    }
}