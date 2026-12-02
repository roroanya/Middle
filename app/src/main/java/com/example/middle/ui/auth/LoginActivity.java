package com.example.middle.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.middle.R;
import com.example.middle.data.local.AkunRepository;
import com.example.middle.ui.main.MainActivity;
import com.example.middle.util.Sesi;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    TextInputLayout tilEmail, tilSandi;
    TextInputEditText edtEmail, edtSandi;
    Button btnMasuk;
    TextView txtDaftar;
    AkunRepository akunRepo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        akunRepo = new AkunRepository(this);

        tilEmail = findViewById(R.id.tilEmail);
        tilSandi = findViewById(R.id.tilSandi);
        edtEmail = findViewById(R.id.edtEmail);
        edtSandi = findViewById(R.id.edtSandi);
        btnMasuk = findViewById(R.id.btnMasuk);
        txtDaftar = findViewById(R.id.txtDaftar);

        btnMasuk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Pindah halaman hanya kalau login valid
                if (prosesLogin()) {
                    Intent in = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(in);
                    finish();
                }
            }
        });

        txtDaftar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent in = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivityForResult(in, 1000);
            }
        });
    }

    // Mengembalikan true kalau email dan kata sandi benar
    private boolean prosesLogin() {
        String email = edtEmail.getText().toString().trim().toLowerCase();
        String sandi = edtSandi.getText().toString();

        tilEmail.setError(null);
        tilSandi.setError(null);

        boolean valid = true;
        if (email.isEmpty()) {
            tilEmail.setError("Email tidak boleh kosong");
            valid = false;
        }
        if (sandi.isEmpty()) {
            tilSandi.setError("Kata sandi tidak boleh kosong");
            valid = false;
        }
        if (!valid) {
            return false;
        }

        // Cek ke database SQLite
        String nama = akunRepo.masuk(email, sandi);
        if (nama == null) {
            tilSandi.setError("Email atau kata sandi salah");
            return false;
        }

        Sesi.masuk(this, email, nama);   // simpan akun yang sedang login
        Toast.makeText(this, "Selamat datang, " + nama, Toast.LENGTH_SHORT).show();
        return true;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1000 && resultCode == RESULT_OK && data != null) {
            // Akun baru dari Register: isi email otomatis, lalu minta kata sandi
            edtEmail.setText(data.getStringExtra("email"));
            edtSandi.setText("");
            edtSandi.requestFocus();
            Toast.makeText(this, "Akun dibuat, silakan masuk", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        akunRepo.close();
        super.onDestroy();
    }
}