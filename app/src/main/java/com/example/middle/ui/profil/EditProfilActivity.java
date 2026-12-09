package com.example.middle.ui.profil;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.middle.R;
import com.example.middle.data.local.AkunRepository;
import com.example.middle.data.local.FavoritRepository;
import com.example.middle.data.local.PencarianRepository;
import com.example.middle.data.local.RiwayatRepository;
import com.example.middle.util.Sesi;
import com.example.middle.util.Tepi;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class EditProfilActivity extends AppCompatActivity {

    private TextInputLayout tilNama, tilEmail, tilSandiBaru, tilSandiLama;
    private TextInputEditText edtNama, edtEmail, edtSandiBaru, edtSandiLama;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_profil);
        Tepi.terapkan(findViewById(R.id.main));

        ((ImageButton) findViewById(R.id.btnKembali)).setOnClickListener(x -> finish());
        tilNama = findViewById(R.id.tilNama);
        tilEmail = findViewById(R.id.tilEmail);
        tilSandiBaru = findViewById(R.id.tilSandiBaru);
        tilSandiLama = findViewById(R.id.tilSandiLama);
        edtNama = findViewById(R.id.edtNama);
        edtEmail = findViewById(R.id.edtEmail);
        edtSandiBaru = findViewById(R.id.edtSandiBaru);
        edtSandiLama = findViewById(R.id.edtSandiLama);

        edtNama.setText(Sesi.nama(this));
        edtEmail.setText(Sesi.email(this));

        findViewById(R.id.btnSimpan).setOnClickListener(x -> simpan());
    }

    private void simpan() {
        String emailLama = Sesi.email(this);
        if (emailLama.isEmpty()) {
            Toast.makeText(this, "Sesi lama. Silakan keluar lalu masuk lagi.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        String nama = edtNama.getText().toString().trim();
        String emailBaru = edtEmail.getText().toString().trim().toLowerCase();
        String sandiBaru = edtSandiBaru.getText().toString();
        String sandiLama = edtSandiLama.getText().toString();

        tilNama.setError(null);
        tilEmail.setError(null);
        tilSandiBaru.setError(null);
        tilSandiLama.setError(null);

        AkunRepository akun = new AkunRepository(this);
        try {
            boolean valid = true;
            if (nama.isEmpty()) {
                tilNama.setError("Nama tidak boleh kosong");
                valid = false;
            }
            if (emailBaru.isEmpty()) {
                tilEmail.setError("Email tidak boleh kosong");
                valid = false;
            } else if (!Patterns.EMAIL_ADDRESS.matcher(emailBaru).matches()) {
                tilEmail.setError("Format email tidak valid");
                valid = false;
            } else if (!emailBaru.equals(emailLama) && akun.emailAda(emailBaru)) {
                tilEmail.setError("Email sudah dipakai akun lain");
                valid = false;
            }
            if (!sandiBaru.isEmpty() && sandiBaru.length() < 6) {
                tilSandiBaru.setError("Kata sandi minimal 6 karakter");
                valid = false;
            }
            if (sandiLama.isEmpty()) {
                tilSandiLama.setError("Masukkan kata sandi saat ini");
                valid = false;
            } else if (akun.masuk(emailLama, sandiLama) == null) {
                tilSandiLama.setError("Kata sandi saat ini salah");
                valid = false;
            }
            if (!valid) return;

            boolean ok = akun.ubah(emailLama, nama, emailBaru,
                    sandiBaru.isEmpty() ? null : sandiBaru);
            if (!ok) {
                Toast.makeText(this, "Gagal menyimpan perubahan", Toast.LENGTH_SHORT).show();
                return;
            }
        } finally {
            akun.close();
        }

        // Email berubah: pindahkan riwayat, favorit, dan pencarian ke email baru
        if (!emailBaru.equals(emailLama)) {
            RiwayatRepository r = new RiwayatRepository(this);
            r.ubahEmail(emailLama, emailBaru);
            r.close();
            FavoritRepository f = new FavoritRepository(this);
            f.ubahEmail(emailLama, emailBaru);
            f.close();
            PencarianRepository p = new PencarianRepository(this);
            p.ubahEmail(emailLama, emailBaru);
            p.close();
        }

        Sesi.masuk(this, emailBaru, nama);
        Toast.makeText(this, "Profil disimpan", Toast.LENGTH_SHORT).show();
        finish();
    }
}