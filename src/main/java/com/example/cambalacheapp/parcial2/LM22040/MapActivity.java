package com.example.cambalacheapp.parcial2.LM22040;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MapActivity extends AppCompatActivity implements OnMapReadyCallback, GoogleMap.OnMarkerClickListener {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;
    
    private MapView mapView;
    private GoogleMap googleMap;
    private FusedLocationProviderClient fusedLocationClient;
    
    private double latitud = 14.6349; // San Salvador por defecto
    private double longitud = -90.5069;
    private String ubicacionTitulo = "Ubicación del Cambalache";
    private String descripcionCambalache = "Toca el marcador para ver más detalles";
    
    private TextView textViewUbicacion;
    private TextView textViewCoordenadas;
    private TextView textViewDescripcion;
    private FloatingActionButton fabCenterMap;
    
    private List<Cambalache> cambalaches = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        // Configurar toolbar
        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Mapa de Cambalaches");
        }

        // Inicializar FusedLocationProviderClient
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Obtener datos del intent si los hay
        Intent intent = getIntent();
        if (intent != null) {
            latitud = intent.getDoubleExtra("latitud", 14.6349);
            longitud = intent.getDoubleExtra("longitud", -90.5069);
            ubicacionTitulo = intent.getStringExtra("titulo");
            descripcionCambalache = intent.getStringExtra("descripcion");
            if (ubicacionTitulo == null) {
                ubicacionTitulo = "Ubicación del Cambalache";
            }
            if (descripcionCambalache == null) {
                descripcionCambalache = "Toca el marcador para ver más detalles";
            }
        }

        // Inicializar vistas
        textViewUbicacion = findViewById(R.id.textViewUbicacion);
        textViewCoordenadas = findViewById(R.id.textViewCoordenadas);
        textViewDescripcion = findViewById(R.id.textViewDescripcion);
        fabCenterMap = findViewById(R.id.fabCenterMap);

        // Configurar MapView
        mapView = findViewById(R.id.mapView);
        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);

        // Configurar click listeners
        fabCenterMap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                centerMapOnLocation();
            }
        });

        // Cargar datos de ejemplo
        loadSampleCambalaches();
        
        // Mostrar información de ubicación
        mostrarInformacionUbicacion();
    }

    @Override
    public void onMapReady(GoogleMap map) {
        googleMap = map;
        
        // Configurar el mapa
        googleMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
        googleMap.getUiSettings().setZoomControlsEnabled(true);
        googleMap.getUiSettings().setMyLocationButtonEnabled(true);
        googleMap.getUiSettings().setCompassEnabled(true);
        
        // Configurar click listener para marcadores
        googleMap.setOnMarkerClickListener(this);
        
        // Verificar permisos de ubicación
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            googleMap.setMyLocationEnabled(true);
            getCurrentLocation();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        }
        
        // Agregar marcadores de cambalaches
        addCambalacheMarkers();
        
        // Centrar el mapa en la ubicación principal
        centerMapOnLocation();
    }

    private void loadSampleCambalaches() {
        cambalaches.clear();
        
        // Agregar algunos cambalaches de ejemplo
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
    }

    private void addCambalacheMarkers() {
        if (googleMap == null) return;
        
        for (Cambalache cambalache : cambalaches) {
            LatLng position = new LatLng(cambalache.getLatitud(), cambalache.getLongitud());
            
            MarkerOptions markerOptions = new MarkerOptions()
                    .position(position)
                    .title(cambalache.getTitulo())
                    .snippet(cambalache.getCategoria() + " - " + cambalache.getCondicion())
                    .icon(BitmapDescriptorFactory.defaultMarker(
                            getMarkerColorForCategory(cambalache.getCategoria())
                    ));
            
            Marker marker = googleMap.addMarker(markerOptions);
            if (marker != null) {
                marker.setTag(cambalache);
            }
        }
    }

    private float getMarkerColorForCategory(String categoria) {
        switch (categoria.toLowerCase()) {
            case "libros":
                return BitmapDescriptorFactory.HUE_BLUE;
            case "ropa":
                return BitmapDescriptorFactory.HUE_GREEN;
            case "electrodomésticos":
                return BitmapDescriptorFactory.HUE_RED;
            case "deportes":
                return BitmapDescriptorFactory.HUE_ORANGE;
            case "hogar":
                return BitmapDescriptorFactory.HUE_VIOLET;
            default:
                return BitmapDescriptorFactory.HUE_YELLOW;
        }
    }

    private void centerMapOnLocation() {
        if (googleMap != null) {
            LatLng location = new LatLng(latitud, longitud);
            googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(location, 12));
        }
    }

    private void getCurrentLocation() {
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener(this, location -> {
                        if (location != null) {
                            LatLng currentLocation = new LatLng(location.getLatitude(), location.getLongitude());
                            googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 15));
                        }
                    });
        }
    }

    private void mostrarInformacionUbicacion() {
        textViewUbicacion.setText(ubicacionTitulo);
        textViewCoordenadas.setText(String.format("Coordenadas: %.4f, %.4f", latitud, longitud));
        textViewDescripcion.setText(descripcionCambalache);
    }

    @Override
    public boolean onMarkerClick(Marker marker) {
        Cambalache cambalache = (Cambalache) marker.getTag();
        if (cambalache != null) {
            // Actualizar información en el panel
            textViewUbicacion.setText(cambalache.getTitulo());
            textViewCoordenadas.setText(String.format("Coordenadas: %.4f, %.4f", 
                    cambalache.getLatitud(), cambalache.getLongitud()));
            textViewDescripcion.setText(cambalache.getDescripcion());
            
            // Centrar el mapa en el marcador seleccionado
            googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(
                    new LatLng(cambalache.getLatitud(), cambalache.getLongitud()), 15));
            
            Toast.makeText(this, "Seleccionado: " + cambalache.getTitulo(), Toast.LENGTH_SHORT).show();
        }
        return true; // Consumir el evento
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (googleMap != null) {
                    googleMap.setMyLocationEnabled(true);
                    getCurrentLocation();
                }
            } else {
                Toast.makeText(this, "Permisos de ubicación denegados", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_map, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_center_map) {
            centerMapOnLocation();
            return true;
        } else if (id == R.id.action_show_all) {
            showAllMarkers();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void centerMap() {
        centerMapOnLocation();
        Toast.makeText(this, "Mapa centrado en: " + ubicacionTitulo, Toast.LENGTH_SHORT).show();
    }

    private void showAllMarkers() {
        if (googleMap != null && !cambalaches.isEmpty()) {
            // Calcular bounds para mostrar todos los marcadores
            LatLngBounds.Builder builder = new LatLngBounds.Builder();
            for (Cambalache cambalache : cambalaches) {
                builder.include(new LatLng(cambalache.getLatitud(), cambalache.getLongitud()));
            }
            LatLngBounds bounds = builder.build();
            
            int padding = 100; // padding en pixels
            CameraUpdate cu = CameraUpdateFactory.newLatLngBounds(bounds, padding);
            googleMap.animateCamera(cu);
            
            Toast.makeText(this, "Mostrando todos los cambalaches", Toast.LENGTH_SHORT).show();
        }
    }

    // Métodos del ciclo de vida del MapView
    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mapView.onDestroy();
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        mapView.onLowMemory();
    }
}
