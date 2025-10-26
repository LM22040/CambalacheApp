package com.example.cambalacheapp.parcial2.LM22040;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity implements CambalacheAdapter.OnCambalacheClickListener {

    private RecyclerView recyclerViewCambalaches;
    private CambalacheAdapter cambalacheAdapter;
    private ExtendedFloatingActionButton fabNuevoCambalache;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Configurar toolbar
        setSupportActionBar(findViewById(R.id.toolbar));

        // Inicializar vistas
        recyclerViewCambalaches = findViewById(R.id.recyclerViewCambalaches);
        fabNuevoCambalache = findViewById(R.id.fabNuevoCambalache);

        // Inicializar SharedPreferences
        sharedPreferences = getSharedPreferences("CambalachePrefs", MODE_PRIVATE);

        // Configurar RecyclerView
        setupRecyclerView();

        // Cargar datos de ejemplo
        loadCambalaches();

        // Configurar FAB
        fabNuevoCambalache.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Ir a crear cambalache
                Intent intent = new Intent(HomeActivity.this, CreateCambalacheActivity.class);
                startActivity(intent);
            }
        });
    }

    private void setupRecyclerView() {
        cambalacheAdapter = new CambalacheAdapter(new ArrayList<>(), this);
        recyclerViewCambalaches.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewCambalaches.setAdapter(cambalacheAdapter);
    }

    private void loadCambalaches() {
        // Por ahora cargar datos de ejemplo
        List<Cambalache> cambalaches = getSampleCambalaches();
        cambalacheAdapter.updateCambalaches(cambalaches);
    }

    private List<Cambalache> getSampleCambalaches() {
        List<Cambalache> cambalaches = new ArrayList<>();
        
        cambalaches.add(new Cambalache(
            "1", 
            "Intercambio de Libros", 
            "Tengo varios libros de programación que ya no uso, busco intercambiar por libros de diseño o marketing.",
            "Libros",
            "Buen estado",
            "San Salvador, El Salvador",
            "Libros de diseño o marketing",
            "Disponible",
            "user1",
            "Juan Pérez",
            "Hoy",
            "",
            14.6349,
            -90.5069
        ));

        cambalaches.add(new Cambalache(
            "2",
            "Ropa de Temporada",
            "Cambio ropa de invierno por ropa de verano. Todo en buen estado.",
            "Ropa",
            "Como nuevo",
            "Santa Ana, El Salvador",
            "Ropa de verano",
            "Disponible",
            "user2",
            "María García",
            "Ayer",
            "",
            13.9942,
            -89.5592
        ));

        cambalaches.add(new Cambalache(
            "3",
            "Electrodomésticos",
            "Tengo una cafetera que no uso, busco intercambiar por una licuadora.",
            "Electrodomésticos",
            "Usado",
            "San Miguel, El Salvador",
            "Licuadora en buen estado",
            "Disponible",
            "user3",
            "Carlos López",
            "Hace 2 días",
            "",
            13.4833,
            -88.1833
        ));

        return cambalaches;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_profile) {
            // Ir a perfil
            Intent intent = new Intent(this, ProfileActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_map) {
            // Ir a mapa
            Intent intent = new Intent(this, MapActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_logout) {
            // Cerrar sesión
            logout();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        // Limpiar SharedPreferences
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();

        // Ir al login
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onCambalacheClick(Cambalache cambalache) {
        // Por ahora mostrar detalles, después implementaremos pantalla de detalles
        Toast.makeText(this, "Detalles de: " + cambalache.getTitulo(), Toast.LENGTH_SHORT).show();
    }
}
