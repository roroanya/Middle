package com.example.middle.ui.profil;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.middle.R;
import com.example.middle.data.local.AkunRepository;
import com.example.middle.data.local.FavoritRepository;
import com.example.middle.data.local.PencarianRepository;
import com.example.middle.data.local.RiwayatRepository;
import com.example.middle.util.Bunyi;
import com.example.middle.util.Sesi;
import com.example.middle.util.Tepi;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;

public class PengaturanActivity extends AppCompatActivity {

    private View panelProfil, panelAkun, panelNotifikasi;
    private TextInputEditText inputNama, inputEmail, inputSandiLama, inputSandiBaru, inputSandiUlang;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pengaturan);
        Tepi.terapkan(findViewById(R.id.main));

        findViewById(R.id.btnKembali).setOnClickListener(v -> finish());

        panelProfil = findViewById(R.id.panelProfil);
        panelAkun = findViewById(R.id.panelAkun);
        panelNotifikasi = findViewById(R.id.panelNotifikasi);
        inputNama = findViewById(R.id.inputNama);
        inputEmail = findViewById(R.id.inputEmail);
        inputSandiLama = findViewById(R.id.inputSandiLama);
        inputSandiBaru = findViewById(R.id.inputSandiBaru);
        inputSandiUlang = findViewById(R.id.inputSandiUlang);

        TabLayout tab = findViewById(R.id.tabPengaturan);
        tab.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab t) { tampilkan(t.getPosition()); }
            @Override public void onTabUnselected(TabLayout.Tab t) {}
            @Override public void onTabReselected(TabLayout.Tab t) {}
        });

        // Tab Profil
        isiProfil();
        findViewById(R.id.btnUlangProfil).setOnClickListener(v -> isiProfil());
        findViewById(R.id.btnSimpanProfil).setOnClickListener(v -> simpanProfil());

        // Tab Akun
        findViewById(R.id.btnUlangAkun).setOnClickListener(v -> kosongkanSandi());
        findViewById(R.id.btnSimpanAkun).setOnClickListener(v -> simpanSandi());

        // Tab Notifikasi
        MaterialSwitch sw = findViewById(R.id.switchBunyi);
        sw.setChecked(Sesi.bunyi(this));
        sw.setOnCheckedChangeListener((b, aktif) -> {
            Sesi.setBunyi(this, aktif);
            if (aktif) Bunyi.putar(this);
        });
    }

    private void tampilkan(int posisi) {
        panelProfil.setVisibility(posisi == 0 ? View.VISIBLE : View.GONE);
        panelAkun.setVisibility(posisi == 1 ? View.VISIBLE : View.GONE);
        panelNotifikasi.setVisibility(posisi == 2 ? View.VISIBLE : View.GONE);
    }

    private String teks(TextInputEditText e) {
        return e.getText() == null ? "" : e.getText().toString();
    }

    // ---------- Profil ----------
    private void isiProfil() {
        inputNama.setText(Sesi.nama(this));
        inputEmail.setText(Sesi.email(this));
        inputNama.setError(null);
        inputEmail.setError(null);
    }

    private void simpanProfil() {
        String nama = teks(inputNama).trim();
        String email = teks(inputEmail).trim().toLowerCase();
        String emailLama = Sesi.email(this);

        if (nama.isEmpty()) {
            inputNama.setError("Username wajib diisi");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            inputEmail.setError("Format email tidak valid");
            return;
        }

        AkunRepository akun = new AkunRepository(this);
        boolean ok = akun.ubah(emailLama, nama, email, null);   // null = kata sandi tidak berubah
        akun.close();
        if (!ok) {
            inputEmail.setError("Email sudah dipakai akun lain");
            return;
        }

        if (!email.equals(emailLama)) pindahkanData(emailLama, email);
        Sesi.masuk(this, email, nama);
        Toast.makeText(this, "Profil disimpan", Toast.LENGTH_SHORT).show();
    }

    // Data riwayat, favorit, dan pencarian mengikuti email baru
    private void pindahkanData(String lama, String baru) {
        RiwayatRepository r = new RiwayatRepository(this);
        r.ubahEmail(lama, baru);
        r.close();
        FavoritRepository f = new FavoritRepository(this);
        f.ubahEmail(lama, baru);
        f.close();
        PencarianRepository p = new PencarianRepository(this);
        p.ubahEmail(lama, baru);
        p.close();
    }

    // ---------- Akun (kata sandi) ----------
    private void kosongkanSandi() {
        inputSandiLama.setText("");
        inputSandiBaru.setText("");
        inputSandiUlang.setText("");
        inputSandiLama.setError(null);
        inputSandiBaru.setError(null);
        inputSandiUlang.setError(null);
    }

    private void simpanSandi() {
        String lama = teks(inputSandiLama);
        String baru = teks(inputSandiBaru);
        String ulang = teks(inputSandiUlang);
        String email = Sesi.email(this);
        String nama = Sesi.nama(this);

        if (lama.isEmpty()) {
            inputSandiLama.setError("Isi kata sandi sekarang");
            return;
        }
        if (baru.length() < 6) {
            inputSandiBaru.setError("Minimal 6 karakter");
            return;
        }
        if (!baru.equals(ulang)) {
            inputSandiUlang.setError("Kata sandi tidak sama");
            return;
        }

        AkunRepository akun = new AkunRepository(this);
        if (akun.masuk(email, lama) == null) {      // cek hash kata sandi lama
            akun.close();
            inputSandiLama.setError("Kata sandi sekarang salah");
            return;
        }
        boolean ok = akun.ubah(email, nama, email, baru);   // disimpan sebagai hash + garam baru
        akun.close();

        if (ok) {
            kosongkanSandi();
            Toast.makeText(this, "Kata sandi diubah", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Gagal mengubah kata sandi", Toast.LENGTH_SHORT).show();
        }
    }
}