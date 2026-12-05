package com.example.middle.ui.hasil;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.middle.R;
import com.example.middle.data.local.DataTempat;
import com.example.middle.model.Kandidat;
import com.example.middle.model.Orang;
import com.example.middle.util.HitungSkor;
import com.example.middle.model.Langkah;
import com.example.middle.model.RuteOrang;
import com.google.android.material.chip.ChipGroup;
import com.example.middle.util.HasilTerakhir;
import com.example.middle.data.local.FavoritRepository;
import com.example.middle.util.Sesi;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

import org.json.JSONObject;

public class DetailAreaActivity extends AppCompatActivity {

    private static final int[] WARNA_ORANG = {
            R.color.orang_1, R.color.orang_2, R.color.orang_3, R.color.orang_4, R.color.orang_5};
    private static final String[] WARNA_HEX = {
            "#0F766E", "#BE185D", "#B45309", "#1D4ED8", "#7E22CE"};

    private static class TempatDekat {
        DataTempat.Tempat tempat;
        double jarakKm;
        boolean disimpan;
    }

    private Kandidat tujuan;
    private ArrayList<Orang> orang;
    private final ArrayList<TempatDekat> daftar = new ArrayList<>();
    private LinearLayout listTempat;
    private LinearLayout listRincian;
    private WebView webRute;
    private boolean petaSiap = false;

    @SuppressWarnings({"unchecked", "deprecation"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail_area);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left + dp(20), systemBars.top + dp(16),
                    systemBars.right + dp(20), systemBars.bottom + dp(16));
            return insets;
        });

        tujuan = (Kandidat) getIntent().getSerializableExtra("kandidat");
        orang = (ArrayList<Orang>) getIntent().getSerializableExtra("orang");
        if (tujuan == null || orang == null) {
            finish();
            return;
        }

        ImageButton btnKembali = findViewById(R.id.btnKembali);
        TextView txtJudul = findViewById(R.id.txtJudul);
        ChipGroup legenda = findViewById(R.id.legenda);
        listTempat = findViewById(R.id.listTempat);
        listRincian = findViewById(R.id.listRincian);
        webRute = findViewById(R.id.webRute);

        btnKembali.setOnClickListener(x -> finish());
        txtJudul.setText(tujuan.nama + ", " + tujuan.area);

        isiLegenda(legenda);
        isiRincian();
        cariTempatSejenis();
        tampilkanDaftar();
        siapkanPeta();
    }

    // Keterangan warna tiap orang beserta waktu tempuhnya
    private void isiLegenda(ChipGroup legenda) {
        for (int i = 0; i < orang.size(); i++) {
            GradientDrawable titik = new GradientDrawable();
            titik.setShape(GradientDrawable.OVAL);
            titik.setSize(dp(10), dp(10));
            titik.setColor(ContextCompat.getColor(this, WARNA_ORANG[i]));

            TextView tv = new TextView(this);
            tv.setText(orang.get(i).nama + " · " + tujuan.menit[i] + " mnt");
            tv.setTextSize(12);
            tv.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            tv.setCompoundDrawablesRelativeWithIntrinsicBounds(titik, null, null, null);
            tv.setCompoundDrawablePadding(dp(6));
            legenda.addView(tv);
        }
    }

    // Rincian perjalanan tiap orang: segmen kereta, jalan kaki, dan waktu tunggu
    private void isiRincian() {
        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < orang.size(); i++) {
            RuteOrang r = tujuan.rute[i];
            View kartu = inflater.inflate(R.layout.item_rincian_orang, listRincian, false);
            View titik = kartu.findViewById(R.id.titik);
            ((GradientDrawable) titik.getBackground().mutate())
                    .setColor(ContextCompat.getColor(this, WARNA_ORANG[i]));
            ((TextView) kartu.findViewById(R.id.txtOrang))
                    .setText(orang.get(i).nama + " · " + orang.get(i).namaTempat);
            ((TextView) kartu.findViewById(R.id.txtTotal)).setText(r.total + " mnt");

            LinearLayout listLangkah = kartu.findViewById(R.id.listLangkah);
            for (Langkah l : r.langkah) {
                View baris = inflater.inflate(R.layout.item_langkah, listLangkah, false);
                ((TextView) baris.findViewById(R.id.txtJudulLangkah)).setText(l.lintas);
                String rute = l.dari + " → " + l.ke;
                if (l.tunggu > 0) {
                    rute += " · tunggu " + l.tunggu + " mnt";
                }
                ((TextView) baris.findViewById(R.id.txtRuteLangkah)).setText(rute);
                ((TextView) baris.findViewById(R.id.txtMenitLangkah)).setText(l.menit + " mnt");
                listLangkah.addView(baris);
            }
            listRincian.addView(kartu);
        }
    }

    // Tempat dengan jenis sama, diurutkan dari yang paling dekat dengan titik temu
    private void cariTempatSejenis() {
        ArrayList<Kandidat> sumber = HasilTerakhir.semua;
        if (sumber == null) return;
        for (Kandidat k : sumber) {
            if (!k.tipe.equals(tujuan.tipe)) continue;
            double jarak = HitungSkor.jarakKm(tujuan.lat, tujuan.lon, k.lat, k.lon);
            if (jarak < 0.02) continue;   // tempat yang sedang dilihat
            TempatDekat td = new TempatDekat();
            td.tempat = DataTempat.buat(k.nama, k.area, k.tipe, k.lat, k.lon);
            td.jarakKm = jarak;
            daftar.add(td);
        }
        Collections.sort(daftar, (a, b) -> Double.compare(a.jarakKm, b.jarakKm));
        while (daftar.size() > 3) {
            daftar.remove(daftar.size() - 1);
        }

        // Tandai tempat yang sudah pernah disimpan sebagai favorit
        FavoritRepository repo = new FavoritRepository(this);
        String email = Sesi.email(this);
        for (TempatDekat td : daftar) {
            td.disimpan = repo.ada(email, td.tempat);
        }
        repo.close();
    }

    private void tampilkanDaftar() {
        listTempat.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (TempatDekat td : daftar) {
            View kartu = inflater.inflate(R.layout.item_tempat_sejenis, listTempat, false);
            TextView txtNama = kartu.findViewById(R.id.txtNama);
            TextView txtJarak = kartu.findViewById(R.id.txtJarak);
            TextView btnBintang = kartu.findViewById(R.id.btnBintang);

            txtNama.setText(td.tempat.nama);
            txtJarak.setText(formatJarak(td.jarakKm) + " dari titik temu");
            aturBintang(btnBintang, td.disimpan);

            btnBintang.setOnClickListener(x -> ubahFavorit(td, btnBintang));
            kartu.setOnClickListener(x -> tampilkanMenu(kartu, td, btnBintang));
            listTempat.addView(kartu);
        }
    }

    // Popup menu saat kartu tempat diketuk (Pertemuan 7)
    private void tampilkanMenu(View jangkar, TempatDekat td, TextView btnBintang) {
        PopupMenu popup = new PopupMenu(this, jangkar);
        popup.getMenuInflater().inflate(R.menu.menu_tempat, popup.getMenu());

        MenuItem itemSimpan = popup.getMenu().findItem(R.id.menu_simpan);
        itemSimpan.setTitle(td.disimpan ? R.string.menu_batal_simpan : R.string.menu_simpan);

        MenuItem itemHapus = popup.getMenu().findItem(R.id.menu_hapus_daftar);
        SpannableString merah = new SpannableString(getString(R.string.menu_hapus_daftar));
        merah.setSpan(new ForegroundColorSpan(ContextCompat.getColor(this, R.color.error)),
                0, merah.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        itemHapus.setTitle(merah);

        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.menu_tampilkan) {
                if (petaSiap) {
                    webRute.evaluateJavascript("fokus(" + td.tempat.lat + "," + td.tempat.lon
                            + "," + JSONObject.quote(td.tempat.nama) + ")", null);
                }
                return true;
            } else if (id == R.id.menu_simpan) {
                ubahFavorit(td, btnBintang);
                Toast.makeText(this, td.disimpan ? "Disimpan" : "Simpanan dibatalkan",
                        Toast.LENGTH_SHORT).show();
                return true;
            } else if (id == R.id.menu_bagikan) {
                bagikan(td);
                return true;
            } else if (id == R.id.menu_hapus_daftar) {
                daftar.remove(td);
                tampilkanDaftar();
                return true;
            }
            return false;
        });
        popup.show();
    }

    private void bagikan(TempatDekat td) {
        String teks = "Middle - alternatif tempat bertemu\n"
                + td.tempat.nama + ", " + td.tempat.area + " ("
                + formatJarak(td.jarakKm) + " dari " + tujuan.nama + ")";
        Intent in = new Intent(Intent.ACTION_SEND);
        in.setType("text/plain");
        in.putExtra(Intent.EXTRA_TEXT, teks);
        startActivity(Intent.createChooser(in, "Bagikan lewat"));
    }

    // Simpan atau batalkan favorit di SQLite, lalu perbarui tampilan bintang
    private void ubahFavorit(TempatDekat td, TextView bintang) {
        FavoritRepository repo = new FavoritRepository(this);
        String email = Sesi.email(this);
        if (td.disimpan) {
            repo.hapus(email, td.tempat);
        } else {
            repo.tambah(email, td.tempat);
        }
        repo.close();
        td.disimpan = !td.disimpan;
        aturBintang(bintang, td.disimpan);
    }

    private void aturBintang(TextView bintang, boolean aktif) {
        if (aktif) {
            bintang.setBackgroundResource(R.drawable.bg_bintang_aktif);
            bintang.setTextColor(ContextCompat.getColor(this, R.color.white));
        } else {
            bintang.setBackgroundResource(R.drawable.bg_back_button);
            bintang.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        }
    }

    private String formatJarak(double km) {
        if (km < 1) {
            return (Math.round(km * 100) * 10) + " m";
        }
        return String.format(Locale.forLanguageTag("id-ID"), "%.1f km", km);
    }

    private void siapkanPeta() {
        WebSettings ws = webRute.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        webRute.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                petaSiap = true;
                webRute.evaluateJavascript("tampilkanRute('" + jsonRute() + "')", null);
            }
        });
        webRute.loadDataWithBaseURL("https://middle.local/", bacaAsset("peta_rute.html"),
                "text/html", "UTF-8", null);
    }

    private String jsonRute() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"tujuan\":{\"nama\":\"").append(tujuan.nama)
                .append("\",\"lat\":").append(tujuan.lat)
                .append(",\"lon\":").append(tujuan.lon).append("},\"orang\":[");
        for (int i = 0; i < orang.size(); i++) {
            RuteOrang r = tujuan.rute[i];
            if (i > 0) sb.append(",");
            sb.append("{\"nama\":\"").append(orang.get(i).nama)
                    .append("\",\"warna\":\"").append(WARNA_HEX[i])
                    .append("\",\"menit\":").append(r.total)
                    .append(",\"langkah\":[");
            for (int j = 0; j < r.langkah.size(); j++) {
                Langkah l = r.langkah.get(j);
                if (j > 0) sb.append(",");
                sb.append("{\"jenis\":\"").append(l.jenis)
                        .append("\",\"dari\":\"").append(l.dari)
                        .append("\",\"ke\":\"").append(l.ke)
                        .append("\",\"titik\":[");
                for (int k = 0; k < l.titik.length; k++) {
                    if (k > 0) sb.append(",");
                    sb.append("[").append(l.titik[k][0]).append(",")
                            .append(l.titik[k][1]).append("]");
                }
                sb.append("]}");
            }
            sb.append("]}");
        }
        sb.append("]}");
        return sb.toString();
    }

    private String bacaAsset(String namaFile) {
        try (InputStream in = getAssets().open(namaFile);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
            return out.toString("UTF-8");
        } catch (IOException e) {
            return "<html><body>Peta gagal dimuat</body></html>";
        }
    }

    private int dp(int nilai) {
        return (int) (nilai * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        if (webRute != null) {
            if (webRute.getParent() instanceof android.view.ViewGroup) {
                ((android.view.ViewGroup) webRute.getParent()).removeView(webRute);
            }
            webRute.destroy();
        }
        super.onDestroy();
    }
}