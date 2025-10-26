package com.example.cambalacheapp.parcial2.LM22040;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText editTextEmail;
    private EditText editTextPassword;
    private Button buttonLogin;
    private Button buttonRegister;
    private CheckBox checkBoxRemember;
    private TextView textViewForgotPassword;
    
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "CambalachePrefs";
    private static final String KEY_EMAIL = "saved_email";
    private static final String KEY_REMEMBER = "remember_user";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Inicializar vistas
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonLogin = findViewById(R.id.buttonLogin);
        buttonRegister = findViewById(R.id.buttonRegister);
        checkBoxRemember = findViewById(R.id.checkBoxRemember);
        textViewForgotPassword = findViewById(R.id.textViewForgotPassword);
        
        // Inicializar SharedPreferences
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        
        // Cargar datos guardados
        loadSavedCredentials();
        
        // Verificar si viene de registro
        String registeredEmail = getIntent().getStringExtra("registered_email");
        if (registeredEmail != null) {
            editTextEmail.setText(registeredEmail);
            Toast.makeText(this, "¡Registro exitoso! Ya puedes iniciar sesión", Toast.LENGTH_LONG).show();
        }

        // Configurar click listeners
        buttonLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performLogin();
            }
        });

        buttonRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navegar a la pantalla de registro
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });
        
        textViewForgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(LoginActivity.this, "Funcionalidad de recuperación próximamente", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void performLogin() {
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        // Validaciones
        if (!isValidEmail(email)) {
            editTextEmail.setError("Ingresa un email válido");
            editTextEmail.requestFocus();
            return;
        }

        if (!isValidPassword(password)) {
            editTextPassword.setError("La contraseña debe tener al menos 8 caracteres alfanuméricos");
            editTextPassword.requestFocus();
            return;
        }

        // Guardar credenciales si está marcado "Recordar usuario"
        if (checkBoxRemember.isChecked()) {
            saveCredentials(email);
        } else {
            clearSavedCredentials();
        }

        // Validar credenciales
        if (validateCredentials(email, password)) {
            // Login exitoso - ir a HomeActivity
            Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Credenciales incorrectas. Verifica tu email y contraseña", Toast.LENGTH_LONG).show();
        }
    }

    private boolean isValidEmail(String email) {
        return !TextUtils.isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    private boolean isValidPassword(String password) {
        if (TextUtils.isEmpty(password) || password.length() < 8) {
            return false;
        }
        // Verificar que contenga al menos una letra y un número
        boolean hasLetter = password.matches(".*[a-zA-Z].*");
        boolean hasDigit = password.matches(".*\\d.*");
        return hasLetter && hasDigit;
    }

    private void loadSavedCredentials() {
        boolean rememberUser = sharedPreferences.getBoolean(KEY_REMEMBER, false);
        if (rememberUser) {
            String savedEmail = sharedPreferences.getString(KEY_EMAIL, "");
            editTextEmail.setText(savedEmail);
            checkBoxRemember.setChecked(true);
        }
    }

    private void saveCredentials(String email) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_EMAIL, email);
        editor.putBoolean(KEY_REMEMBER, true);
        editor.apply();
    }

    private void clearSavedCredentials() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove(KEY_EMAIL);
        editor.putBoolean(KEY_REMEMBER, false);
        editor.apply();
    }

    private boolean validateCredentials(String email, String password) {
        // Validar credenciales de admin (para demo)
        if (email.equals("admin@cambalache.com") && password.equals("123456")) {
            return true;
        }
        
        // Validar credenciales de usuarios registrados
        String userKey = "user_" + email.replace("@", "_").replace(".", "_");
        String savedPassword = sharedPreferences.getString(userKey + "_password", "");
        boolean isRegistered = sharedPreferences.getBoolean("user_registered_" + email, false);
        
        if (isRegistered && password.equals(savedPassword)) {
            // Guardar datos del usuario actual para usar en otras actividades
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("current_user_email", email);
            editor.putString("current_user_name", sharedPreferences.getString(userKey + "_fullname", "Usuario"));
            editor.apply();
            return true;
        }
        
        return false;
    }
}
