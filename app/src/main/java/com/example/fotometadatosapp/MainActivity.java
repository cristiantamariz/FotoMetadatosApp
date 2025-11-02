package com.example.fotometadatosapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerFotos;
    private FotoAdapter fotoAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // ✅ Sin EdgeToEdge ni Insets

        // ✅ Botón para abrir la cámara
        Button btnAbrirCamara = findViewById(R.id.btnAbrirCamara);
        if (btnAbrirCamara != null) {
            btnAbrirCamara.setOnClickListener(v -> {
                Log.d("MainActivity", "Botón Abrir Cámara presionado");
                try {
                    Intent intent = new Intent(MainActivity.this, CameraActivity.class);
                    startActivity(intent);
                } catch (Exception e) {
                    Log.e("MainActivity", "Error al abrir CameraActivity", e);
                }
            });
        } else {
            Log.e("MainActivity", "btnAbrirCamara no encontrado en el layout");
        }

        // ✅ Configurar RecyclerView
        recyclerFotos = findViewById(R.id.recyclerFotos);
        recyclerFotos.setLayoutManager(new LinearLayoutManager(this));

        fotoAdapter = new FotoAdapter(getFotosGuardadas(), () -> {
            // Se ejecuta cuando se borra una foto
            fotoAdapter.setFotos(getFotosGuardadas());
            fotoAdapter.notifyDataSetChanged();
        });
        recyclerFotos.setAdapter(fotoAdapter);
    }

    // ✅ Obtener fotos guardadas
    private List<File> getFotosGuardadas() {
        List<File> fotos = new ArrayList<>();
        File directorio = getExternalFilesDir(null);
        if (directorio != null && directorio.exists()) {
            File[] archivos = directorio.listFiles();
            if (archivos != null) {
                for (File archivo : archivos) {
                    if (archivo.getName().endsWith(".jpg")) {
                        fotos.add(archivo);
                    }
                }
            }
        }
        return fotos;
    }

    // ✅ Actualizar galería al volver de CameraActivity
    @Override
    protected void onResume() {
        super.onResume();
        if (fotoAdapter != null) {
            fotoAdapter.setFotos(getFotosGuardadas());
            fotoAdapter.notifyDataSetChanged();
        }
    }
}