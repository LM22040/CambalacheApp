package com.example.cambalacheapp.parcial2.LM22040;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CreateCambalacheActivity extends AppCompatActivity {

    private EditText editTextTitulo;
    private EditText editTextDescripcion;
    private Spinner spinnerCategoria;
    private Spinner spinnerCondicion;
    private EditText editTextUbicacion;
    private EditText editTextInteresPor;
    private Button buttonCrear;
    private Button buttonCancelar;

    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_cambalache);

        // Configurar toolbar
        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Crear Cambalache");
        }

        // Inicializar vistas
        editTextTitulo = findViewById(R.id.editTextTitulo);
        editTextDescripcion = findViewById(R.id.editTextDescripcion);
        spinnerCategoria = findViewById(R.id.spinnerCategoria);
        spinnerCondicion = findViewById(R.id.spinnerCondicion);
        editTextUbicacion = findViewById(R.id.editTextUbicacion);
        editTextInteresPor = findViewById(R.id.editTextInteresPor);
        buttonCrear = findViewById(R.id.buttonCrear);
        buttonCancelar = findViewById(R.id.buttonCancelar);

        // Inicializar SharedPreferences
        sharedPreferences = getSharedPreferences("CambalachePrefs", MODE_PRIVATE);

        // Configurar spinners
        setupSpinners();

        // Configurar click listeners
        buttonCrear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                crearCambalache();
            }
        });

        buttonCancelar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void setupSpinners() {
        // Categorías
        String[] categorias = {"Electrónicos", "Ropa", "Libros", "Hogar", "Deportes", "Otros"};
        ArrayAdapter<String> categoriaAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categorias);
        categoriaAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategoria.setAdapter(categoriaAdapter);

        // Condiciones
        String[] condiciones = {"Nuevo", "Como nuevo", "Buen estado", "Usado", "Necesita reparación"};
        ArrayAdapter<String> condicionAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, condiciones);
        condicionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCondicion.setAdapter(condicionAdapter);
    }

    private void crearCambalache() {
        String titulo = editTextTitulo.getText().toString().trim();
        String descripcion = editTextDescripcion.getText().toString().trim();
        String categoria = spinnerCategoria.getSelectedItem().toString();
        String condicion = spinnerCondicion.getSelectedItem().toString();
        String ubicacion = editTextUbicacion.getText().toString().trim();
        String interesPor = editTextInteresPor.getText().toString().trim();

        // Validaciones
        if (!isValidTitulo(titulo)) {
            editTextTitulo.setError("El título debe tener al menos 5 caracteres");
            editTextTitulo.requestFocus();
            return;
        }

        if (!isValidDescripcion(descripcion)) {
            editTextDescripcion.setError("La descripción debe tener al menos 10 caracteres");
            editTextDescripcion.requestFocus();
            return;
        }

        if (!isValidUbicacion(ubicacion)) {
            editTextUbicacion.setError("La ubicación es requerida");
            editTextUbicacion.requestFocus();
            return;
        }

        if (!isValidInteresPor(interesPor)) {
            editTextInteresPor.setError("Especifica por qué estás interesado");
            editTextInteresPor.requestFocus();
            return;
        }

        // Crear cambalache
        Cambalache cambalache = new Cambalache();
        cambalache.setId(generateId());
        cambalache.setTitulo(titulo);
        cambalache.setDescripcion(descripcion);
        cambalache.setCategoria(categoria);
        cambalache.setCondicion(condicion);
        cambalache.setUbicacion(ubicacion);
        cambalache.setInteresPor(interesPor);
        cambalache.setEstado("Disponible");
        cambalache.setUsuarioId(sharedPreferences.getString("current_user_email", "usuario@demo.com"));
        cambalache.setUsuarioNombre(sharedPreferences.getString("current_user_name", "Usuario Demo"));
        cambalache.setFechaCreacion(getCurrentDate());
        cambalache.setLatitud(14.6349); // Coordenadas de ejemplo (San Salvador)
        cambalache.setLongitud(-90.5069);

        // Aquí se guardaría en Firebase y SQLite
        // Por ahora solo mostrar mensaje de éxito
        Toast.makeText(this, "Cambalache creado exitosamente", Toast.LENGTH_LONG).show();

        // Volver a HomeActivity
        Intent intent = new Intent(this, HomeActivity.class);
        intent.putExtra("cambalache_created", true);
        startActivity(intent);
        finish();
    }

    private boolean isValidTitulo(String titulo) {
        return !TextUtils.isEmpty(titulo) && titulo.length() >= 5;
    }

    private boolean isValidDescripcion(String descripcion) {
        return !TextUtils.isEmpty(descripcion) && descripcion.length() >= 10;
    }

    private boolean isValidUbicacion(String ubicacion) {
        return !TextUtils.isEmpty(ubicacion) && ubicacion.length() >= 5;
    }

    private boolean isValidInteresPor(String interesPor) {
        return !TextUtils.isEmpty(interesPor) && interesPor.length() >= 5;
    }

    private String generateId() {
        return "camb_" + System.currentTimeMillis();
    }

    private String getCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        return sdf.format(new Date());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_create_cambalache, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_save) {
            crearCambalache();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
