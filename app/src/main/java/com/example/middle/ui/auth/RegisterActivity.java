package com.example.middle.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.middle.data.local.AkunRepository;
import com.example.middle.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends AppCompatActivity {

    TextInputLayout tilNama, tilEmail, tilSandi, tilUlangi;
    TextInputEditText edtNama, edtEmail, edtSandi, edtUlangi;
    Button btnDaftar;
    ImageButton btnKembali;
    AkunRepository akunRepo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            akunRepo = new AkunRepository(this);
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tilNama = findViewById(R.id.tilNama);
        tilEmail = findViewById(R.id.tilEmail);
        tilSandi = findViewById(R.id.tilSandi);
        tilUlangi = findViewById(R.id.tilUlangi);
        edtNama = findViewById(R.id.edtNama);
        edtEmail = findViewById(R.id.edtEmail);
        edtSandi = findViewById(R.id.edtSandi);
        edtUlangi = findViewById(R.id.edtUlangi);
        btnDaftar = findViewById(R.id.btnDaftar);
        btnKembali = findViewById(R.id.btnKembali);

        btnKembali.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnDaftar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                prosesDaftar();
            }
        });
    }

    private void prosesDaftar() {
        String nama = edtNama.getText().toString().trim();
        String email = edtEmail.getText().toString().trim().toLowerCase();
        String sandi = edtSandi.getText().toString();
        String ulangi = edtUlangi.getText().toString();

        // Hapus pesan error sebelumnya
        tilNama.setError(null);
        tilEmail.setError(null);
        tilSandi.setError(null);
        tilUlangi.setError(null);

        boolean valid = true;

        if (nama.isEmpty()) {
            tilNama.setError("Nama lengkap tidak boleh kosong");
            valid = false;
        }

        if (email.isEmpty()) {
            tilEmail.setError("Email tidak boleh kosong");
            valid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Format email tidak valid");
            valid = false;
        } else if (akunRepo.emailAda(email)) {
            tilEmail.setError("Email sudah terdaftar");
            valid = false;
        }

        if (sandi.length() < 6) {
            tilSandi.setError("Kata sandi minimal 6 karakter");
            valid = false;
        }

        if (!ulangi.equals(sandi)) {
            tilUlangi.setError("Kata sandi tidak sama");
            valid = false;
        }

        if (!valid) {
            return;
        }

        // Simpan akun ke database, lalu kirim balik email ke Login
        if (!akunRepo.daftar(nama, email, sandi)) {
            Toast.makeText(this, "Gagal menyimpan akun", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent hasil = new Intent();
        hasil.putExtra("email", email);
        setResult(RESULT_OK, hasil);
        Toast.makeText(this, "Akun berhasil dibuat", Toast.LENGTH_SHORT).show();
        finish();


    }
    @Override
    protected void onDestroy() {
        akunRepo.close();
        super.onDestroy();
    }
}