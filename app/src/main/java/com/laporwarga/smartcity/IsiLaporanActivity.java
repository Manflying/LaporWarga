package com.laporwarga.smartcity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.laporwarga.smartcity.R;

public class IsiLaporanActivity extends AppCompatActivity {

    private ImageView imgPreview;
    private EditText etKategori, etKeterangan;
    private Button btnKirim;
    private String gpsKoordinat = "0.0, 0.0";
    private String base64Foto = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTheme(androidx.appcompat.R.style.Theme_AppCompat_Light_NoActionBar);
        setContentView(R.layout.activity_isi_laporan);

        imgPreview = findViewById(R.id.img_preview_laporan);
        etKategori = findViewById(R.id.et_kategori_baru);
        etKeterangan = findViewById(R.id.et_keterangan_baru);
        btnKirim = findViewById(R.id.btn_kirim_laporan_baru);

        // Tangkap data lemparan dari HomeFragment
        gpsKoordinat = getIntent().getStringExtra("EXTRA_GPS");
        base64Foto = getIntent().getStringExtra("EXTRA_FOTO");

        // Tampilkan preview foto Base64 ke layar
        if (base64Foto != null && !base64Foto.isEmpty()) {
            try {
                byte[] decodedString = Base64.decode(base64Foto, Base64.DEFAULT);
                Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                imgPreview.setImageBitmap(decodedByte);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // Proses Simpan ke Room DB saat klik Kirim
        btnKirim.setOnClickListener(v -> {
            // PROTEKSI BROADCAST RECEIVER
            if (!MainActivity.isNetworkConnected) {
                Toast.makeText(this, "kamu harus terhubung internet", Toast.LENGTH_SHORT).show();
                return; // Blokir! Data gagal disimpan/diupload
            }

            String kategori = etKategori.getText().toString().trim();
            String keterangan = etKeterangan.getText().toString().trim();

            if (kategori.isEmpty() || keterangan.isEmpty()) {
                Toast.makeText(this, "Harap lengkapi kategori dan keterangan!", Toast.LENGTH_SHORT).show();
                return;
            }

            // ... (sisa kode insert DB ke bawah biarkan tetap sama)

            Laporan laporan = new Laporan(gpsKoordinat, kategori, keterangan, base64Foto);

            new Thread(() -> {
                AppDatabase.getInstance(this).laporanDao().insertLaporan(laporan);
                runOnUiThread(() -> {
                    Toast.makeText(this, "Laporan disimpan! Memulai upload...", Toast.LENGTH_SHORT).show();

                    // Trigger background service upload
                    Intent serviceIntent = new Intent(this, UploadService.class);
                    startService(serviceIntent);

                    finish(); // Tutup page ini, otomatis balik ke HomeFragment halaman awal
                });
            }).start();
        });
    }
}