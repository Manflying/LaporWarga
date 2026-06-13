package com.laporwarga.smartcity;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import com.laporwarga.smartcity.R;
import java.io.ByteArrayOutputStream;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

public class HomeFragment extends Fragment implements LocationListener {

    private MapView map;
    private Button btnFoto, btnLogout;
    private LocationManager locationManager;
    private String currentCoordinates = "0.0, 0.0";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Context ctx = requireActivity().getApplicationContext();
        Configuration.getInstance().setUserAgentValue(ctx.getPackageName());
        Configuration.getInstance().load(ctx, ctx.getSharedPreferences("osm", Context.MODE_PRIVATE));

        View view = inflater.inflate(R.layout.fragment_home, container, false);

        map = view.findViewById(R.id.map);
        btnFoto = view.findViewById(R.id.btn_foto);
        btnLogout = view.findViewById(R.id.btn_logout);

        // ==========================================
        // 🌟 UPGRADE VISUAL OSM BIAR GAK KALAH SAMA GOOGLE MAPS
        // ==========================================
        map.setTileSource(TileSourceFactory.MAPNIK); // Set visual peta tajam dan modern
        map.setBuiltInZoomControls(true);           // Munculin tombol tombol (+ / -) interaktif
        map.setMultiTouchControls(true);            // Bisa di-zoom pake dua jari (pinch)
        map.getController().setZoom(15.0);          // Set zoom default biar pas fokus langsung keliatan jalannya

        setupGPS();

        // TOMBOL AMBIL FOTO + PROTEKSI JARINGAN
        btnFoto.setOnClickListener(v -> {
            if (!MainActivity.isNetworkConnected) {
                Toast.makeText(getContext(), "kamu harus terhubung internet", Toast.LENGTH_SHORT).show();
                return;
            }
            if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(requireActivity(), new String[]{Manifest.permission.CAMERA}, 101);
            } else {
                Intent cameraIntent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
                startActivityForResult(cameraIntent, 102);
            }
        });

        // TOMBOL LOGOUT + PROTEKSI JARINGAN + HAPUS SESI AUTO-LOGIN
        btnLogout.setOnClickListener(v -> {
            if (!MainActivity.isNetworkConnected) {
                Toast.makeText(getContext(), "kamu harus terhubung internet", Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences pref = requireActivity().getSharedPreferences("UserAuth", Context.MODE_PRIVATE);
            pref.edit().putBoolean("is_logged_in", false).apply();

            Toast.makeText(getContext(), "Berhasil Logout!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            startActivity(intent);
            requireActivity().finish();
        });

        return view;
    }

    // FIX ANTI-FC: Pengaman try-catch ketat biar pas offline lama ga mental aplikasinya
    private void setupGPS() {
        try {
            if (getActivity() == null || getContext() == null) return;

            locationManager = (LocationManager) requireActivity().getSystemService(Context.LOCATION_SERVICE);
            if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(requireActivity(), new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
            } else {
                if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 5000, 5, this);
                } else if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 5000, 5, this);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onLocationChanged(@NonNull Location location) {
        currentCoordinates = location.getLatitude() + ", " + location.getLongitude();
        GeoPoint startPoint = new GeoPoint(location.getLatitude(), location.getLongitude());
        map.getController().setCenter(startPoint);

        map.getOverlays().clear();
        Marker marker = new Marker(map);
        marker.setPosition(startPoint);
        marker.setTitle("Posisi Anda");
        map.getOverlays().add(marker);
        map.invalidate();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 102 && resultCode == requireActivity().RESULT_OK && data != null) {
            Bitmap bitmap = (Bitmap) data.getExtras().get("data");
            if (bitmap != null) {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                // Kualitas 40% biar string Base64 enteng & ga jebolin RAM Cursor Room DB
                bitmap.compress(Bitmap.CompressFormat.JPEG, 40, baos);
                byte[] b = baos.toByteArray();
                String encodedImage = Base64.encodeToString(b, Base64.DEFAULT);

                Intent intent = new Intent(getContext(), IsiLaporanActivity.class);
                intent.putExtra("EXTRA_GPS", currentCoordinates);
                intent.putExtra("EXTRA_FOTO", encodedImage);
                startActivity(intent);
            }
        }
    }

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {}
    @Override
    public void onProviderEnabled(@NonNull String provider) {}
    @Override
    public void onProviderDisabled(@NonNull String provider) {}
}