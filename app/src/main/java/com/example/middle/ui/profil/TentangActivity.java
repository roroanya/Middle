package com.example.middle.ui.profil;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.middle.R;
import com.example.middle.util.Tepi;

public class TentangActivity extends AppCompatActivity {

    private static final String[][] ARTIKEL = {
            {"Apa itu Middle?",
                    "Middle membantu beberapa orang yang berangkat dari tempat berbeda menemukan tempat bertemu dengan waktu tempuh yang seimbang. Titik tengah hanya menjadi pusat pencarian kandidat, bukan otomatis lokasi terbaik."},
            {"Mengapa dibuat?",
                    "Saat teman-teman di kota besar dengan lokasi berbeda ingin bertemu, biasanya satu pihak harus menempuh perjalanan jauh karena lokasi dipilih tanpa dihitung. Middle menghitungnya lebih dulu supaya adil untuk semua."},
            {"Cara menilai tempat",
                    "Setiap tempat diberi skor 0–100: skor = 100 − 0,4 × rata-rata waktu − 0,6 × selisih waktu. Selisih (waktu terlama dikurangi tersingkat) diberi bobot lebih besar agar hasilnya adil, bukan sekadar dekat. Tiga skor tertinggi ditampilkan."},
            {"Data yang dipakai",
                    "Peta dan data tempat berasal dari OpenStreetMap, ditampilkan dengan Leaflet. Jaringan KRL, MRT, dan LRT disusun dari data stasiun di dalam aplikasi."},
            {"Batasan",
                    "Waktu tempuh dihitung berdasarkan perkiraan kecepatan dan jarak, bukan jadwal KRL, MRT, atau LRT, sehingga hanya berupa perkiraan."},
            {"Inspirasi",
                    "Ide dasar terinspirasi dari fitur \"Cari Tempat Bertemu\" pada ModaHub. Nama, tampilan, dan data Middle dibuat sendiri oleh kelompok."}
    };

    private static final String[][] TIM = {
            {"Anastasya Geovani Manurung", "202404560037"},
            {"Linda Wati Purba", "202404560033"},
            {"Oda Kartika Nuring Tyasanti", "202404560028"},
            {"Raden Roro Anindya Anggito Putri", "202404560036"},
            {"Shandy Hatandi", "202404560004"}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tentang);
        Tepi.terapkan(findViewById(R.id.main));
        ((ImageButton) findViewById(R.id.btnKembali)).setOnClickListener(x -> finish());

        LinearLayout isi = findViewById(R.id.isi);
        for (String[] a : ARTIKEL) {
            isi.addView(teks(a[0], 15, R.color.text_primary, true, 16));
            isi.addView(teks(a[1], 13, R.color.text_secondary, false, 4));
        }

        isi.addView(teks("Tim penyusun", 15, R.color.text_primary, true, 16));
        for (String[] t : TIM) {
            LinearLayout baris = new LinearLayout(this);
            baris.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(6);
            baris.setLayoutParams(lp);

            TextView nama = teks(t[0], 13, R.color.text_primary, false, 0);
            nama.setLayoutParams(new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            TextView nim = teks(t[1], 12, R.color.text_secondary, false, 0);
            nim.setGravity(Gravity.END);
            baris.addView(nama);
            baris.addView(nim);
            isi.addView(baris);
        }
        isi.addView(teks("UAS Pemrograman Aplikasi Bergerak · Unika Atma Jaya 2026",
                11, R.color.text_secondary, false, 16));
    }

    private TextView teks(String s, int sp, int warna, boolean tebal, int marginAtasDp) {
        TextView tv = new TextView(this);
        tv.setText(s);
        tv.setTextSize(sp);
        tv.setTextColor(ContextCompat.getColor(this, warna));
        if (tebal) tv.setTypeface(tv.getTypeface(), android.graphics.Typeface.BOLD);
        tv.setLineSpacing(dp(2), 1f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(marginAtasDp);
        tv.setLayoutParams(lp);
        return tv;
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}