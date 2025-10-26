package com.example.cambalacheapp.parcial2.LM22040;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 2500; // 2.5 segundos

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Configurar el handler para redirigir después del delay
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Crear intent para ir a LoginActivity
            Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
            startActivity(intent);
            finish(); // Cerrar la splash activity para que no se pueda volver atrás
        }, SPLASH_DELAY);
    }

    @Override
    public void onBackPressed() {
        // Prevenir que el usuario pueda volver atrás desde la splash screen
        // No hacer nada, o mostrar un mensaje si es necesario
    }
}
