package com.laporwarga.smartcity;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.laporwarga.smartcity.R;

public class DetailActivity extends AppCompatActivity {

    private TextView tvKategori, tvKoordinat, tvKeterangan;
    private ImageView imgFoto;
    private Button btnHapus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTheme(androidx.appcompat.R.style.Theme_AppCompat_Light_NoActionBar);
        setContentView(R.layout.activity_detail);

        tvKategori = findViewById(R.id.tv_detail_kategori);
        tvKoordinat = findViewById(R.id.tv_detail_koordinat);
        tvKeterangan = findViewById(R.id.tv_detail_keterangan);
        imgFoto = findViewById(R.id.img_detail_foto);
        btnHapus = findViewById(R.id.btn_hapus_laporan);

        Laporan laporan = getIntent().getParcelableExtra("DATA_LAPORAN");

        if (laporan != null) {
            tvKategori.setText(laporan.getKategori());
            tvKoordinat.setText("GPS: " + laporan.getKoordinat());
            tvKeterangan.setText(laporan.getKeterangan());

            String base64String = laporan.getImageUri();
            if (base64String != null && !base64String.isEmpty()) {
                try {
                    byte[] decodedString = Base64.decode(base64String, Base64.DEFAULT);
                    Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    imgFoto.setImageBitmap(decodedByte);
                } catch (Exception e) {
                    e.printStackTrace();
                    imgFoto.setImageResource(android.R.drawable.ic_menu_gallery);
                }
            } else {
                imgFoto.setImageResource(android.R.drawable.ic_menu_gallery);
            }

            // TOMBOL HAPUS + PROTEKSI INTERNET MUTLAK
            btnHapus.setOnClickListener(v -> {
                if (!MainActivity.isNetworkConnected) {
                    Toast.makeText(DetailActivity.this, "kamu harus terhubung internet", Toast.LENGTH_SHORT).show();
                    return;
                }

                new Thread(() -> {
                    AppDatabase.getInstance(DetailActivity.this).laporanDao().deleteLaporan(laporan);
                    runOnUiThread(() -> {
                        Toast.makeText(DetailActivity.this, "Laporan berhasil dihapus!", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                }).start();
            });
        }
    }
}