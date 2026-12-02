package com.example.middle.ui.profil;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.middle.R;
import com.example.middle.data.local.DataStasiun;
import com.example.middle.model.Kandidat;
import com.example.middle.model.Orang;
import com.example.middle.util.HasilTerakhir;
import com.example.middle.util.HitungSkor;
import com.example.middle.util.Tepi;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

public class StasiunTerdekatActivity extends AppCompatActivity {

    private static final double RADIUS_KM = 2.0;

    private static class Titik {
        String label, nama;
        double lat, lon;
    }

    private static class Hasil {
        DataStasiun.Stasiun stasiun;
        double jarakKm;
    }

    private final Locale lokal = Locale.forLanguageTag("id-ID");
    private final ArrayList<Titik> daftarTitik = new ArrayList<>();
    private TextView txtTitik, txtRadius, txtHasilJudul, txtCatatan;
    private LinearLayout listStasiun;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_stasiun_terdekat);
        Tepi.terapkan(findViewById(R.id.main));

        ((ImageButton) findViewById(R.id.btnKembali)).setOnClickListener(x -> finish());
        txtTitik = findViewById(R.id.txtTitik);
        txtRadius = findViewById(R.id.txtRadius);
        txtHasilJudul = findViewById(R.id.txtHasilJudul);
        txtCatatan = findViewById(R.id.txtCatatan);
        listStasiun = findViewById(R.id.listStasiun);
        ChipGroup chipTitik = findViewById(R.id.chipTitik);

        siapkanTitik();
        if (daftarTitik.isEmpty()) {
            txtTitik.setText("Belum ada titik");
            txtRadius.setText("Lakukan pencarian di tab Analisis dulu.");
            return;
        }

        for (int i = 0; i < daftarTitik.size(); i++) {
            Chip chip = new Chip(this);
            chip.setText(daftarTitik.get(i).label);
            chip.setCheckable(true);
            chip.setCheckedIconVisible(false);
            chip.setId(View.generateViewId());
            chip.setTag(i);
            chip.setChipBackgroundColor(ContextCompat.getColorStateList(this, R.color.chip_bg));
            chip.setTextColor(ContextCompat.getColorStateList(this, R.color.chip_text));
            chip.setChipStrokeColor(ContextCompat.getColorStateList(this, R.color.stroke));
            chip.setChipStrokeWidth(getResources().getDisplayMetrics().density);
            chipTitik.addView(chip);
        }

        chipTitik.setOnCheckedStateChangeListener((group, ids) -> {
            if (ids.isEmpty()) return;
            View chip = group.findViewById(ids.get(0));
            tampilkan(daftarTitik.get((int) chip.getTag()));
        });
        // Pilih chip pertama
        ((Chip) chipTitik.getChildAt(0)).setChecked(true);
    }

    // Titik asal tiap orang + titik temu dari pencarian terakhir
    private void siapkanTitik() {
        ArrayList<Orang> orang = HasilTerakhir.orang;
        Kandidat k = HasilTerakhir.kandidat;
        if (orang != null) {
            for (Orang o : orang) {
                Titik t = new Titik();
                t.label = o.nama;
                t.nama = o.nama + ", " + o.namaTempat;
                t.lat = o.lat;
                t.lon = o.lon;
                daftarTitik.add(t);
            }
        }
        if (k != null) {
            Titik t = new Titik();
            t.label = "Tempat bertemu";
            t.nama = k.nama + ", " + k.area;
            t.lat = k.lat;
            t.lon = k.lon;
            daftarTitik.add(t);
        }
    }

    private void tampilkan(Titik t) {
        txtTitik.setText(t.nama);
        txtRadius.setText("Mencari stasiun dalam radius 2 km");
        listStasiun.removeAllViews();

        ArrayList<Hasil> hasil = new ArrayList<>();
        for (DataStasiun.Stasiun s : DataStasiun.semua()) {
            double jarak = HitungSkor.jarakKm(t.lat, t.lon, s.lat, s.lon);
            if (jarak <= RADIUS_KM) {
                Hasil h = new Hasil();
                h.stasiun = s;
                h.jarakKm = jarak;
                hasil.add(h);
            }
        }
        Collections.sort(hasil, (a, b) -> Double.compare(a.jarakKm, b.jarakKm));

        if (hasil.isEmpty()) {
            txtHasilJudul.setText("2. Stasiun di sekitar titik (0 ditemukan)");
            txtCatatan.setText("Tidak ada stasiun di sekitar titik ini.");
            return;
        }
        txtHasilJudul.setText("2. Stasiun di sekitar titik (" + hasil.size() + " ditemukan)");
        txtCatatan.setText("Urut dari yang terdekat. Jarak dihitung garis lurus (rumus Haversine), "
                + "bukan jarak jalan kaki. Jika tidak ada stasiun dalam 2 km, tampil pesan "
                + "\"Tidak ada stasiun di sekitar titik ini\".");

        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < hasil.size(); i++) {
            Hasil h = hasil.get(i);
            View kartu = inflater.inflate(R.layout.item_stasiun, listStasiun, false);
            ((TextView) kartu.findViewById(R.id.txtNomor)).setText(String.valueOf(i + 1));
            ((TextView) kartu.findViewById(R.id.txtNama)).setText("Stasiun " + h.stasiun.nama);

            TextView txtTipe = kartu.findViewById(R.id.txtTipe);
            txtTipe.setText(h.stasiun.tipe);
            txtTipe.setBackgroundTintList(ColorStateList.valueOf(warnaTipe(h.stasiun.tipe)));

            if (i == 0) {
                TextView terdekat = kartu.findViewById(R.id.txtTerdekat);
                terdekat.setVisibility(View.VISIBLE);
                terdekat.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(this, R.color.primary_soft)));
            }

            ((TextView) kartu.findViewById(R.id.txtJarak))
                    .setText(String.format(lokal, "%.1f km", h.jarakKm));
            ProgressBar bar = kartu.findViewById(R.id.barJarak);
            bar.setProgress((int) Math.round(h.jarakKm / RADIUS_KM * 100));
            listStasiun.addView(kartu);
        }
    }

    private int warnaTipe(String tipe) {
        if ("MRT".equals(tipe)) return Color.parseColor("#0F766E");
        if ("LRT".equals(tipe)) return Color.parseColor("#BE185D");
        return Color.parseColor("#4338CA");   // KRL
    }
}