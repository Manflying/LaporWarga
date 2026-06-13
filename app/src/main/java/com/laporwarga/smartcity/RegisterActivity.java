package com.laporwarga.smartcity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private EditText etRegUsername, etRegPassword;
    private Button btnRegDaftar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTheme(androidx.appcompat.R.style.Theme_AppCompat_Light_NoActionBar);
        setContentView(R.layout.activity_register);

        etRegUsername = findViewById(R.id.et_reg_username);
        etRegPassword = findViewById(R.id.et_reg_password);
        btnRegDaftar = findViewById(R.id.btn_reg_daftar);

        btnRegDaftar.setOnClickListener(v -> {
            String user = etRegUsername.getText().toString().trim();
            String pass = etRegPassword.getText().toString().trim();

            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Data tidak boleh kosong!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Simpan akun ke SharedPreferences HP
            SharedPreferences pref = getSharedPreferences("UserAuth", MODE_PRIVATE);
            SharedPreferences.Editor editor = pref.edit();
            editor.putString("saved_username", user);
            editor.putString("saved_password", pass);
            editor.apply();

            Toast.makeText(this, "Akun Berhasil Dibuat!", Toast.LENGTH_SHORT).show();
            finish(); // Kembali ke halaman Login
        });
    }
}