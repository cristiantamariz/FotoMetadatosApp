package com.example.fotometadatosapp;

import android.content.pm.PackageManager;
import android.graphics.BitmapFactory;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.exifinterface.media.ExifInterface;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CameraActivity extends AppCompatActivity {

    private Uri photoUri;
    private File photoFile;
    private ImageView imageView;

    private final ActivityResultLauncher<Uri> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), result -> {
                if (result) {
                    imageView.setImageBitmap(BitmapFactory.decodeFile(photoFile.getAbsolutePath()));

                    FusedLocationProviderClient fusedLocationClient =
                            LocationServices.getFusedLocationProviderClient(this);

                    if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION)
                            == PackageManager.PERMISSION_GRANTED) {

                        try {
                            fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
                                if (location != null) {
                                    try {
                                        ExifInterface exif = new ExifInterface(photoFile.getAbsolutePath());

                                        String fechaHora = new SimpleDateFormat("yyyy:MM:dd HH:mm:ss",
                                                Locale.getDefault()).format(new Date());
                                        exif.setAttribute(ExifInterface.TAG_DATETIME, fechaHora);

                                        double lat = location.getLatitude();
                                        double lon = location.getLongitude();
                                        exif.setAttribute(ExifInterface.TAG_GPS_LATITUDE, convertToDMS(lat));
                                        exif.setAttribute(ExifInterface.TAG_GPS_LATITUDE_REF, lat >= 0 ? "N" : "S");
                                        exif.setAttribute(ExifInterface.TAG_GPS_LONGITUDE, convertToDMS(lon));
                                        exif.setAttribute(ExifInterface.TAG_GPS_LONGITUDE_REF, lon >= 0 ? "E" : "W");

                                        exif.saveAttributes();
                                    } catch (IOException e) {
                                        e.printStackTrace();
                                    }
                                }

                                finish(); // ✅ Regresa al menú principal
                            });
                        } catch (SecurityException e) {
                            e.printStackTrace();
                            finish(); // ✅ Regresa si ocurre excepción
                        }
                    } else {
                        finish(); // ✅ Regresa si no hay permiso
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_camera);

        // ✅ Activar flecha de retroceso en la barra superior
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Cámara");
        }

        Button btnTomarFoto = findViewById(R.id.btnTomarFoto);
        Button btnRegresar = findViewById(R.id.btnRegresar);
        imageView = findViewById(R.id.imageView);

        btnTomarFoto.setOnClickListener(v -> {
            try {
                tomarFoto();
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        btnRegresar.setOnClickListener(v -> finish());
    }

    // ✅ Acción al tocar la flecha de retroceso
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void tomarFoto() throws IOException {
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.CAMERA}, 100);
            return;
        }

        photoFile = File.createTempFile("foto_", ".jpg", getExternalFilesDir(null));
        photoUri = FileProvider.getUriForFile(this,
                "com.example.fotometadatosapp.fileprovider", photoFile);

        cameraLauncher.launch(photoUri);
    }

    private String convertToDMS(double coord) {
        coord = Math.abs(coord);
        int degrees = (int) coord;
        coord = (coord - degrees) * 60;
        int minutes = (int) coord;
        double seconds = (coord - minutes) * 60;

        return degrees + "/1," + minutes + "/1," + ((int)(seconds * 10000)) + "/10000";
    }
}