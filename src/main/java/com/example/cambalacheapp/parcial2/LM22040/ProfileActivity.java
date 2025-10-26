package com.example.cambalacheapp.parcial2.LM22040;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private TextView textViewEmail;
    private EditText editTextFullName;
    private Button buttonSave;
    private Button buttonCancel;
    private boolean isEditing = false;

    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "CambalachePrefs";
    private static final String KEY_EMAIL = "saved_email";
    private static final String KEY_FULL_NAME = "user_full_name";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Configurar toolbar
        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Mi Perfil");
        }

        // Inicializar vistas
        textViewEmail = findViewById(R.id.textViewEmail);
        editTextFullName = findViewById(R.id.editTextFullName);
        buttonSave = findViewById(R.id.buttonSave);
        buttonCancel = findViewById(R.id.buttonCancel);

        // Inicializar SharedPreferences
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Cargar datos del usuario
        loadUserData();

        // Configurar click listeners
        buttonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveProfile();
            }
        });

        buttonCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cancelEdit();
            }
        });

        // Hacer editText clickeable para editar
        editTextFullName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                enableEditing();
            }
        });
    }

    private void loadUserData() {
        // Cargar datos del usuario actual
        String email = sharedPreferences.getString("current_user_email", "usuario@ejemplo.com");
        String fullName = sharedPreferences.getString("current_user_name", "Usuario Demo");

        textViewEmail.setText(email);
        editTextFullName.setText(fullName);
        
        // Inicialmente en modo lectura
        setEditingMode(false);
    }

    private void enableEditing() {
        setEditingMode(true);
    }

    private void setEditingMode(boolean editing) {
        isEditing = editing;
        editTextFullName.setEnabled(editing);
        editTextFullName.setFocusable(editing);
        editTextFullName.setFocusableInTouchMode(editing);
        
        if (editing) {
            editTextFullName.requestFocus();
            editTextFullName.setSelection(editTextFullName.getText().length());
        }
        
        buttonSave.setVisibility(editing ? View.VISIBLE : View.GONE);
        buttonCancel.setVisibility(editing ? View.VISIBLE : View.GONE);
    }

    private void saveProfile() {
        String newFullName = editTextFullName.getText().toString().trim();

        // Validar nombre
        if (TextUtils.isEmpty(newFullName)) {
            editTextFullName.setError("El nombre no puede estar vacío");
            editTextFullName.requestFocus();
            return;
        }

        if (newFullName.length() < 7) {
            editTextFullName.setError("El nombre debe tener al menos 7 caracteres");
            editTextFullName.requestFocus();
            return;
        }

        // Guardar en SharedPreferences
        String currentEmail = sharedPreferences.getString("current_user_email", "");
        String userKey = "user_" + currentEmail.replace("@", "_").replace(".", "_");
        
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(userKey + "_fullname", newFullName);
        editor.putString("current_user_name", newFullName);
        editor.apply();

        // Aquí también se guardaría en Firebase y SQLite
        // Por ahora solo mostramos mensaje de éxito
        Toast.makeText(this, "Perfil actualizado exitosamente", Toast.LENGTH_SHORT).show();

        // Volver al modo lectura
        setEditingMode(false);
    }

    private void cancelEdit() {
        // Recargar datos originales
        loadUserData();
        setEditingMode(false);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_profile, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            // Botón de regreso
            onBackPressed();
            return true;
        } else if (id == R.id.action_edit_profile) {
            enableEditing();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        if (isEditing) {
            cancelEdit();
        } else {
            super.onBackPressed();
        }
    }
}
