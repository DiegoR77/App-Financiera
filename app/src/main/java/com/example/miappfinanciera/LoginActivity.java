package com.example.miappfinanciera;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class LoginActivity extends AppCompatActivity {

    private EditText et1,et2;
    private TextView tv1;
    private LinearLayout splash,login;
    private ImageButton btnMostrarContraseña;
    private boolean contraseñaVisible;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        et1 = findViewById(R.id.et1);
        et2 = findViewById(R.id.et2);

        vistasLogin();
        addFocusAnimation(et1);
        addFocusAnimation(et2);
        vistaRegistro();
        onClick();
    }

    public void onClick (){
        btnMostrarContraseña = findViewById(R.id.btn_contraseña);
        btnMostrarContraseña.setOnClickListener(v -> toggleVisibilidadContraseña());
    }

    private void toggleVisibilidadContraseña() {
        if (contraseñaVisible) {
            et2.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            btnMostrarContraseña.setImageResource(R.drawable.ic_eye_close);
        } else {
            et2.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            btnMostrarContraseña.setImageResource(R.drawable.ic_eye);
        }

        et2.setSelection(et2.getText().length());
        contraseñaVisible = !contraseñaVisible;
    }

    public void vistaRegistro(){
        tv1 = findViewById(R.id.tv1);
        tv1.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegistroActivity.class);
            startActivity(intent);
        });
    }

    public void vistasLogin() {
        vistaRegistro();
        splash = findViewById(R.id.splash);
        login = findViewById(R.id.login);

        boolean desdeRegistro = getIntent().getBooleanExtra("desdeRegistro", false);
        boolean skipSplash = getIntent().getBooleanExtra("skip_splash", false);

        if (desdeRegistro || skipSplash) {
            splash.setVisibility(View.GONE);
            login.setVisibility(View.VISIBLE);
        } else {
            new android.os.Handler().postDelayed(() -> {
                splash.setVisibility(View.GONE);
                login.setVisibility(View.VISIBLE);
            }, 3000);
        }
    }

    private void addFocusAnimation(EditText editText) {
        editText.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                Animation anim = AnimationUtils.loadAnimation(this, R.anim.edit_focus_anim);
                v.startAnimation(anim);
            }
        });
    }

    public void iniciarSesion(View view){
        String email = et1.getText().toString();
        String contraseña = et2.getText().toString();
        AdminSQLiteOpenHelper bd = new AdminSQLiteOpenHelper(this);
        if (bd.validarUsuario(email, contraseña)) {
            SharedPreferences prefs = getSharedPreferences("Sesion", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("sesionActiva", true);
            editor.putString("email", email);
            editor.apply();
            Intent intent = new Intent(this,MainActivity.class);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Credenciales incorrectas", Toast.LENGTH_SHORT).show();
        }
    }
}