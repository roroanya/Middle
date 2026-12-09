package com.example.middle.ui.hasil;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.middle.R;
import com.example.middle.model.Kandidat;
import com.example.middle.model.Orang;
import com.example.middle.util.HasilTerakhir;
import com.example.middle.data.local.RiwayatRepository;
import com.example.middle.util.Bunyi;
import com.example.middle.util.Sesi;
import com.example.middle.data.local.PencarianRepository;
import com.example.middle.util.BukaAnalisis;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.HashSet;

public class HasilActivity extends AppCompatActivity {

    private static final int[] WARNA_ORANG = {
            R.color.orang_1, R.color.orang_2, R.color.orang_3, R.color.orang_4, R.color.orang_5};

    private ArrayList<Kandidat> semua;
    private ArrayList<Orang> orang;
    private String tanggal, jam;
    private String tipeAktif = "Kafe";
    private LinearLayout listSaran;
    private final HashSet<String> tersimpan = new HashSet<>();

    @SuppressWarnings({"unchecked", "deprecation"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_hasil);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            float d = getResources().getDisplayMetrics().density;
            int samping = (int) (20 * d);
            int vertikal = (int) (16 * d);
            v.setPadding(systemBars.left + samping, systemBars.top + vertikal,
                    systemBars.right + samping, systemBars.bottom + vertikal);
            return insets;
        });

        semua = HasilTerakhir.semua;
        orang = (ArrayList<Orang>) getIntent().getSerializableExtra("orang");
        tanggal = getIntent().getStringExtra("tanggal");
        jam = getIntent().getStringExtra("jam");
        if (semua == null || orang == null) {
            finish();
            return;
        }

        ImageButton btnKembali = findViewById(R.id.btnKembali);
        btnKembali.setOnClickListener(x -> finish());   // balik ke Home (Analisis)

        simpanKeHasilTerakhir();   // dipakai tab Peta

        // Hitung pencarian dan bunyikan notifikasi (hanya saat halaman baru dibuka, bukan saat rotasi)
        if (savedInstanceState == null) {
            simpanPencarian();
            if (Sesi.bunyi(this)) Bunyi.putar(this);
        }

        listSaran = findViewById(R.id.listSaran);
        ChipGroup chipTipe = findViewById(R.id.chipTipe);
        Button btnBagikan = findViewById(R.id.btnBagikan);

        chipTipe.setOnCheckedStateChangeListener((group, ids) -> {
            if (ids.isEmpty()) return;
            int id = ids.get(0);
            if (id == R.id.chipKafe) {
                tipeAktif = "Kafe";
            } else if (id == R.id.chipRestoran) {
                tipeAktif = "Restoran";
            } else if (id == R.id.chipMall) {
                tipeAktif = "Mall";
            } else if (id == R.id.chipTaman) {
                tipeAktif = "Taman";
            }
            tampilkan();
        });

        btnBagikan.setOnClickListener(x -> bagikan());
        tampilkan();
    }

    // Menyimpan hasil terbaik untuk ditampilkan di tab Peta
    private void simpanKeHasilTerakhir() {
        Kandidat terbaik = semua.get(0);
        for (Kandidat k : semua) if (k.skor > terbaik.skor) terbaik = k;
        HasilTerakhir.orang = orang;
        HasilTerakhir.kandidat = terbaik;
    }

    // Menampilkan 3 saran terbaik untuk jenis tempat yang dipilih
    private void tampilkan() {
        listSaran.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        int urutan = 0;

        for (Kandidat k : semua) {
            if (!k.tipe.equals(tipeAktif)) continue;
            urutan++;
            if (urutan > 3) break;

            View kartu = inflater.inflate(R.layout.item_saran, listSaran, false);
            TextView txtJudul = kartu.findViewById(R.id.txtJudul);
            TextView txtSkor = kartu.findViewById(R.id.txtSkor);
            TextView txtBadge = kartu.findViewById(R.id.txtBadge);
            LinearLayout listWaktu = kartu.findViewById(R.id.listWaktu);
            TextView txtRingkasan = kartu.findViewById(R.id.txtRingkasan);

            txtJudul.setText(urutan + ". " + k.nama + ", " + k.area);
            txtSkor.setText(String.valueOf(k.skor));
            txtRingkasan.setText("Selisih " + k.selisih + " mnt · rata-rata "
                    + Math.round(k.rata) + " mnt");

            if (urutan == 1) {
                txtBadge.setVisibility(View.VISIBLE);
                MaterialCardView card = (MaterialCardView) kartu;
                card.setStrokeColor(ContextCompat.getColor(this, R.color.primary));
                card.setStrokeWidth((int) (2 * getResources().getDisplayMetrics().density));
            }

            for (int i = 0; i < orang.size(); i++) {
                View baris = inflater.inflate(R.layout.item_waktu_orang, listWaktu, false);
                View titik = baris.findViewById(R.id.titik);
                ((GradientDrawable) titik.getBackground().mutate())
                        .setColor(ContextCompat.getColor(this, WARNA_ORANG[i]));
                ((TextView) baris.findViewById(R.id.txtNamaOrang)).setText(orang.get(i).nama);
                ((TextView) baris.findViewById(R.id.txtMenit)).setText(k.menit[i] + " mnt");
                listWaktu.addView(baris);
            }

            kartu.setOnClickListener(x -> {
                Intent in = new Intent(HasilActivity.this, DetailAreaActivity.class);
                in.putExtra("kandidat", k);
                in.putExtra("orang", orang);
                startActivity(in);
            });
            listSaran.addView(kartu);
        }
    }
    // Simpan saran terbaik jenis yang aktif ke Riwayat (SQLite), sekali per jenis
    private void simpanRiwayat() {
        if (!tersimpan.add(tipeAktif)) return;
        for (Kandidat k : semua) {
            if (k.tipe.equals(tipeAktif)) {
                RiwayatRepository repo = new RiwayatRepository(this);
                repo.simpan(Sesi.email(this), k, orang.size(),
                        BukaAnalisis.serialisasi(k), BukaAnalisis.serialisasi(orang));
                repo.close();
                Toast.makeText(this, "Tersimpan ke Riwayat", Toast.LENGTH_SHORT).show();
                break;
            }
        }
    }

    // Bagikan ringkasan lewat aplikasi lain (Intent implisit)
    private void bagikan() {
        simpanRiwayat();
        StringBuilder sb = new StringBuilder();
        sb.append("Middle - saran ").append(tipeAktif.toLowerCase()).append(" untuk bertemu\n");
        sb.append(tanggal).append(", ").append(jam).append("\n\n");

        int urutan = 0;
        for (Kandidat k : semua) {
            if (!k.tipe.equals(tipeAktif)) continue;
            urutan++;
            if (urutan > 3) break;
            sb.append(urutan).append(". ").append(k.nama).append(", ").append(k.area)
                    .append(" (skor ").append(k.skor).append(")\n");
        }
        sb.append("\nKetemu di tengah, adil untuk semua.");

        Intent in = new Intent(Intent.ACTION_SEND);
        in.setType("text/plain");
        in.putExtra(Intent.EXTRA_TEXT, sb.toString());
        startActivity(Intent.createChooser(in, "Bagikan lewat"));
    }

    // Catat pencarian ke riwayat pencarian (SQLite)
    private void simpanPencarian() {
        StringBuilder asal = new StringBuilder();
        for (int i = 0; i < orang.size(); i++) {
            if (i > 0) asal.append(", ");
            asal.append(orang.get(i).namaTempat);
        }
        Kandidat k = HasilTerakhir.kandidat;
        String rencana = (tanggal != null ? tanggal : "") + ", " + (jam != null ? jam : "");

        PencarianRepository repo = new PencarianRepository(this);
        repo.simpan(Sesi.email(this), orang.size(), asal.toString(), rencana,
                k != null ? k.nama + ", " + k.area : "",
                k != null ? (int) Math.round(k.skor) : 0,
                BukaAnalisis.serialisasi(k), BukaAnalisis.serialisasi(orang));
        repo.close();
    }
}