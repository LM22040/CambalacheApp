package com.example.cambalacheapp.parcial2.LM22040;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private EditText editTextEmail;
    private EditText editTextFullName;
    private EditText editTextPassword;
    private EditText editTextConfirmPassword;
    private Button buttonRegister;
    private Button buttonBackToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Inicializar vistas
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextFullName = findViewById(R.id.editTextFullName);
        editTextPassword = findViewById(R.id.editTextPassword);
        editTextConfirmPassword = findViewById(R.id.editTextConfirmPassword);
        buttonRegister = findViewById(R.id.buttonRegister);
        buttonBackToLogin = findViewById(R.id.buttonBackToLogin);

        // Configurar click listeners
        buttonRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performRegistration();
            }
        });

        buttonBackToLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Volver al login
                Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    private void performRegistration() {
        String email = editTextEmail.getText().toString().trim();
        String fullName = editTextFullName.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();
        String confirmPassword = editTextConfirmPassword.getText().toString().trim();

        // Validaciones
        if (!isValidEmail(email)) {
            editTextEmail.setError("Ingresa un email válido");
            editTextEmail.requestFocus();
            return;
        }

        if (!isValidFullName(fullName)) {
            editTextFullName.setError("El nombre debe tener al menos 7 caracteres");
            editTextFullName.requestFocus();
            return;
        }

        if (!isValidPassword(password)) {
            editTextPassword.setError("La contraseña debe tener al menos 8 caracteres alfanuméricos");
            editTextPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            editTextConfirmPassword.setError("Las contraseñas no coinciden");
            editTextConfirmPassword.requestFocus();
            return;
        }

        // Si todas las validaciones pasan, proceder con el registro
        registerUser(email, fullName, password);
    }

    private boolean isValidEmail(String email) {
        return !TextUtils.isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    private boolean isValidFullName(String fullName) {
        return !TextUtils.isEmpty(fullName) && fullName.length() >= 7;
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

    private void registerUser(String email, String fullName, String password) {
        // Guardar credenciales en SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("CambalachePrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        
        // Crear clave única para el usuario
        String userKey = "user_" + email.replace("@", "_").replace(".", "_");
        
        // Guardar datos del usuario
        editor.putString(userKey + "_email", email);
        editor.putString(userKey + "_password", password);
        editor.putString(userKey + "_fullname", fullName);
        editor.putBoolean("user_registered_" + email, true);
        
        // Guardar lista de usuarios registrados
        String registeredUsers = sharedPreferences.getString("registered_users", "");
        if (!registeredUsers.contains(email)) {
            if (registeredUsers.isEmpty()) {
                registeredUsers = email;
            } else {
                registeredUsers += "," + email;
            }
            editor.putString("registered_users", registeredUsers);
        }
        
        editor.apply();
        
        // Mostrar mensaje de éxito
        Toast.makeText(this, "Usuario registrado exitosamente: " + fullName, Toast.LENGTH_LONG).show();
        
        // Volver al login
        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
        intent.putExtra("registered_email", email);
        startActivity(intent);
        finish();
    }
}
