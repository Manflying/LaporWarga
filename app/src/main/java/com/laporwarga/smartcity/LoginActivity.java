package com.laporwarga.smartcity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.laporwarga.smartcity.R;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvPindahDaftar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // PILAR 1: CEK SESI LOGIN (AUTO-LOGIN)
        SharedPreferences pref = getSharedPreferences("UserAuth", MODE_PRIVATE);
        boolean isLogin = pref.getBoolean("is_logged_in", false);
        if (isLogin) {
            // Kalau sudah pernah login, langsung lompat ke MainActivity tanpa permisi!
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        setTheme(androidx.appcompat.R.style.Theme_AppCompat_Light_NoActionBar);
        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvPindahDaftar = findViewById(R.id.tv_pindah_daftar);

        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            String registeredUser = pref.getString("saved_username", "warga");
            String registeredPass = pref.getString("saved_password", "warga123");

            if (username.equals(registeredUser) && password.equals(registeredPass)) {
                Toast.makeText(this, "Login Berhasil!", Toast.LENGTH_SHORT).show();

                // SIMPAN SESI LOGIN KE SHAREDPREFERENCES
                SharedPreferences.Editor editor = pref.edit();
                editor.putBoolean("is_logged_in", true);
                editor.apply();

                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Username atau Password Salah!", Toast.LENGTH_SHORT).show();
            }
        });

        tvPindahDaftar.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }
}