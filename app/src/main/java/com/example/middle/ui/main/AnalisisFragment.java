package com.example.middle.ui.main;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.app.Activity;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.content.Intent;
import androidx.appcompat.app.AlertDialog;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.middle.R;
import com.example.middle.data.local.DataStasiun;
import com.example.middle.model.Orang;
import com.example.middle.data.local.DataTempat;
import com.example.middle.model.Kandidat;
import com.example.middle.ui.hasil.HasilActivity;
import com.example.middle.util.HitungSkor;
import com.example.middle.util.CariTempatOsm;
import com.example.middle.util.HasilTerakhir;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.function.Consumer;

public class AnalisisFragment extends Fragment {

    private static final int MAKS_ORANG = 5;
    private static final int[] WARNA_ORANG = {
            R.color.orang_1, R.color.orang_2, R.color.orang_3, R.color.orang_4, R.color.orang_5};
    private static final String[] DAFTAR_JAM = buatDaftarJam();

    private final ArrayList<Orang> daftarOrang = new ArrayList<>();
    private final Locale lokal = Locale.forLanguageTag("id-ID");
    private final SimpleDateFormat fmtTanggal = new SimpleDateFormat("EEE, d MMM yyyy", lokal);
    private final SimpleDateFormat fmtBulan = new SimpleDateFormat("MMMM yyyy", lokal);

    private Calendar tanggal = Calendar.getInstance();
    private String jam = "06.00";
    private View kartuDipilih;

    private TextView txtTanggal, txtJam, btnTambahOrang;
    private LinearLayout listOrang;
    private Button btnCari, btnReset;

    private static String[] buatDaftarJam() {
        ArrayList<String> hasil = new ArrayList<>();
        for (int h = 6; h <= 23; h++) {
            hasil.add(String.format(Locale.US, "%02d.00", h));
            hasil.add(String.format(Locale.US, "%02d.30", h));
        }
        return hasil.toArray(new String[0]);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_analisis, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        txtTanggal = view.findViewById(R.id.txtTanggal);
        txtJam = view.findViewById(R.id.txtJam);
        listOrang = view.findViewById(R.id.listOrang);
        btnTambahOrang = view.findViewById(R.id.btnTambahOrang);
        btnReset = view.findViewById(R.id.btnReset);
        btnCari = view.findViewById(R.id.btnCari);

        txtTanggal.setOnClickListener(x -> tampilkanSheetTanggal());
        txtJam.setOnClickListener(x -> tampilkanSheetTanggal());
        btnTambahOrang.setOnClickListener(x -> tampilkanDialogOrang(-1));
        btnReset.setOnClickListener(x -> resetForm());
        btnCari.setOnClickListener(x -> cariTempat());

        perbaruiTanggalJam();
        render();
    }

    private void perbaruiTanggalJam() {
        txtTanggal.setText(fmtTanggal.format(tanggal.getTime()));
        txtJam.setText(jam);
    }

    // Menggambar ulang semua kartu orang dari daftarOrang
    private void render() {
        listOrang.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());

        for (int i = 0; i < daftarOrang.size(); i++) {
            final int posisi = i;
            Orang o = daftarOrang.get(i);

            View kartu = inflater.inflate(R.layout.item_orang, listOrang, false);
            View titik = kartu.findViewById(R.id.titikWarna);
            TextView txtLabel = kartu.findViewById(R.id.txtLabel);
            TextView txtLokasi = kartu.findViewById(R.id.txtLokasi);

            ((GradientDrawable) titik.getBackground().mutate())
                    .setColor(ContextCompat.getColor(requireContext(), WARNA_ORANG[i]));
            txtLabel.setText(o.nama);
            txtLokasi.setText(o.tipe + " · " + o.namaTempat);

            kartu.setOnClickListener(x -> tampilkanDialogOrang(posisi));   // ketuk = edit
            kartu.setTag(posisi);
            registerForContextMenu(kartu);                                 // tekan lama = hapus
            listOrang.addView(kartu);
        }

        // Tombol Tambah hilang saat sudah 5 orang, Reset muncul sejak orang pertama
        btnTambahOrang.setVisibility(daftarOrang.size() >= MAKS_ORANG ? View.GONE : View.VISIBLE);
        btnReset.setVisibility(daftarOrang.isEmpty() ? View.GONE : View.VISIBLE);
    }

    // posisi = -1 berarti tambah orang baru, selain itu edit orang di posisi tersebut
    private void tampilkanDialogOrang(final int posisi) {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View isi = getLayoutInflater().inflate(R.layout.dialog_tambah_orang, null);

        ImageButton btnTutup = isi.findViewById(R.id.btnTutup);
        TextInputLayout tilNama = isi.findViewById(R.id.tilNama);
        TextInputLayout tilStasiun = isi.findViewById(R.id.tilStasiun);
        EditText edtNama = isi.findViewById(R.id.edtNama);
        AutoCompleteTextView edtTipe = isi.findViewById(R.id.edtTipe);
        AutoCompleteTextView edtStasiun = isi.findViewById(R.id.edtStasiun);
        TextView txtNamaStasiun = isi.findViewById(R.id.txtNamaStasiun);
        TextView txtKoordinat = isi.findViewById(R.id.txtKoordinat);
        WebView webPeta = isi.findViewById(R.id.webPeta);
        Button btnSelesai = isi.findViewById(R.id.btnSelesai);

        final Orang lama = posisi >= 0 ? daftarOrang.get(posisi) : null;
        final String[] tipeSekarang = {lama != null ? lama.tipe : DataStasiun.TIPE[0]};
        final DataStasiun.Stasiun[] terpilih =
                {lama != null ? DataStasiun.cari(lama.tipe, lama.namaTempat) : null};
        final boolean[] petaSiap = {false};
        final Activity aktivitas = requireActivity();

        // Nama bawaan: Orang 1 sampai Orang 5, boleh diganti
        edtNama.setText(lama != null ? lama.nama : "Orang " + (daftarOrang.size() + 1));

        // Dropdown tipe transportasi
        ArrayAdapter<String> adTipe = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, DataStasiun.TIPE);
        edtTipe.setAdapter(adTipe);
        edtTipe.setText(tipeSekarang[0], false);

        // Kolom cari stasiun
        pasangSaranStasiun(edtStasiun, tipeSekarang[0]);
        if (lama != null) {
            edtStasiun.setText(lama.namaTempat, false);
        }
        edtStasiun.setOnClickListener(x -> edtStasiun.showDropDown());

        // Kartu info di bawah peta
        Runnable perbaruiInfo = () -> {
            if (terpilih[0] == null) {
                txtNamaStasiun.setText(R.string.info_belum_pilih);
                txtKoordinat.setText(R.string.info_petunjuk);
            } else {
                txtNamaStasiun.setText(terpilih[0].nama);
                txtKoordinat.setText(String.format(Locale.US, "%s · %.4f, %.4f",
                        terpilih[0].tipe, terpilih[0].lat, terpilih[0].lon));
            }
        };

        // Menggambar ulang peta (titik semua stasiun + penanda yang dipilih)
        Runnable gambarPeta = () -> {
            if (!petaSiap[0]) return;
            webPeta.evaluateJavascript("setDaftar('" + jsonStasiun(tipeSekarang[0]) + "',"
                    + (terpilih[0] == null) + ")", null);
            if (terpilih[0] != null) {
                webPeta.evaluateJavascript("setTitik(" + terpilih[0].lat + ","
                        + terpilih[0].lon + ",'" + terpilih[0].nama + "')", null);
            }
        };

        Consumer<DataStasiun.Stasiun> pilihStasiun = s -> {
            terpilih[0] = s;
            edtStasiun.setText(s.nama, false);
            edtStasiun.dismissDropDown();
            tilStasiun.setError(null);
            perbaruiInfo.run();
            gambarPeta.run();
        };

        // Pilih dari saran pencarian
        edtStasiun.setOnItemClickListener((parent, v, position, id) -> {
            String nama = (String) parent.getItemAtPosition(position);
            DataStasiun.Stasiun s = DataStasiun.cari(tipeSekarang[0], nama);
            if (s != null) pilihStasiun.accept(s);
        });

        // Ganti tipe: kosongkan pilihan, peta menampilkan stasiun tipe baru
        edtTipe.setOnItemClickListener((parent, v, position, id) -> {
            String tipeBaru = DataStasiun.TIPE[position];
            if (!tipeBaru.equals(tipeSekarang[0])) {
                tipeSekarang[0] = tipeBaru;
                terpilih[0] = null;
                edtStasiun.setText("");
                tilStasiun.setError(null);
                pasangSaranStasiun(edtStasiun, tipeBaru);
                perbaruiInfo.run();
                gambarPeta.run();
            }
        });

        // Peta Leaflet di WebView
        WebSettings ws = webPeta.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        webPeta.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                petaSiap[0] = true;
                gambarPeta.run();
            }
        });
        // Ketuk titik di peta -> dipanggil dari thread WebView, jadi lewat runOnUiThread
        webPeta.addJavascriptInterface(new JembatanPeta(nama -> aktivitas.runOnUiThread(() -> {
            DataStasiun.Stasiun s = DataStasiun.cari(tipeSekarang[0], nama);
            if (s != null) pilihStasiun.accept(s);
        })), "Android");
        webPeta.loadDataWithBaseURL("https://middle.local/", bacaAsset("peta_titik.html"),
                "text/html", "UTF-8", null);

        perbaruiInfo.run();

        btnTutup.setOnClickListener(x -> dialog.dismiss());

        btnSelesai.setOnClickListener(x -> {
            tilNama.setError(null);
            tilStasiun.setError(null);

            String nama = edtNama.getText().toString().trim();
            if (nama.isEmpty()) {
                tilNama.setError("Nama wajib diisi");
                return;
            }
            DataStasiun.Stasiun s = DataStasiun.cari(tipeSekarang[0], edtStasiun.getText().toString());
            if (s == null) {
                tilStasiun.setError("Pilih stasiun dari daftar atau peta");
                return;
            }

            Orang o = lama != null ? lama : new Orang();
            o.nama = nama;
            o.tipe = tipeSekarang[0];
            o.namaTempat = s.nama;
            o.lat = s.lat;
            o.lon = s.lon;
            if (lama == null) {
                daftarOrang.add(o);
            }
            dialog.dismiss();
            render();
        });

        dialog.setOnDismissListener(d -> {
            if (webPeta.getParent() instanceof ViewGroup) {
                ((ViewGroup) webPeta.getParent()).removeView(webPeta);
            }
            webPeta.destroy();
        });

        dialog.setContentView(isi);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }

        // Hampir layar penuh, tidak bisa digeser supaya geser peta tidak menutup dialog
        FrameLayout sheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (sheet != null) {
            sheet.getLayoutParams().height =
                    (int) (getResources().getDisplayMetrics().heightPixels * 0.95f);
        }
        BottomSheetBehavior<FrameLayout> perilaku = dialog.getBehavior();
        perilaku.setSkipCollapsed(true);
        perilaku.setDraggable(false);
        perilaku.setState(BottomSheetBehavior.STATE_EXPANDED);
        dialog.show();
    }

    // Daftar stasiun satu tipe dalam bentuk JSON untuk dikirim ke peta
    private String jsonStasiun(String tipe) {
        StringBuilder sb = new StringBuilder("[");
        for (DataStasiun.Stasiun s : DataStasiun.menurutTipe(tipe)) {
            if (sb.length() > 1) sb.append(",");
            sb.append("{\"nama\":\"").append(s.nama)
                    .append("\",\"lat\":").append(s.lat)
                    .append(",\"lon\":").append(s.lon).append("}");
        }
        return sb.append("]").toString();
    }

    // Membaca file HTML dari folder assets
    private String bacaAsset(String namaFile) {
        try (InputStream in = requireContext().getAssets().open(namaFile);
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

    // Jembatan JavaScript -> Java (dipanggil saat titik stasiun di peta diketuk)
    public static class JembatanPeta {
        private final Consumer<String> aksi;

        JembatanPeta(Consumer<String> aksi) {
            this.aksi = aksi;
        }

        @JavascriptInterface
        public void pilih(String nama) {
            aksi.accept(nama);
        }
    }

    private void pasangSaranStasiun(AutoCompleteTextView view, String tipe) {
        ArrayList<String> nama = new ArrayList<>();
        for (DataStasiun.Stasiun s : DataStasiun.menurutTipe(tipe)) {
            nama.add(s.nama);
        }
        view.setAdapter(new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, nama));
    }

    private void hapusOrang(int posisi) {
        daftarOrang.remove(posisi);
        render();
    }

    private void cariTempat() {
        if (daftarOrang.size() < 2) {
            Toast.makeText(requireContext(), "Tambahkan minimal 2 orang", Toast.LENGTH_SHORT).show();
            return;
        }
        tampilkanLoading();
    }

    // Dialog loading + proses hitung di Thread terpisah (Pertemuan 5)
    private void tampilkanLoading() {
        View isi = getLayoutInflater().inflate(R.layout.dialog_loading, null);
        LinearProgressIndicator bar = isi.findViewById(R.id.progressCari);
        TextView[] txtLangkah = {
                isi.findViewById(R.id.langkah1), isi.findViewById(R.id.langkah2),
                isi.findViewById(R.id.langkah3), isi.findViewById(R.id.langkah4)};
        Button btnBatal = isi.findViewById(R.id.btnBatal);

        final String[] namaLangkah = {
                getString(R.string.langkah_1), getString(R.string.langkah_2),
                getString(R.string.langkah_3), getString(R.string.langkah_4)};
        for (int i = 0; i < 4; i++) {
            txtLangkah[i].setText("○  " + namaLangkah[i]);
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setView(isi)
                .setCancelable(false)
                .create();
        final boolean[] batalCari = {false};
        btnBatal.setOnClickListener(x -> {
            batalCari[0] = true;
            dialog.dismiss();
        });
        dialog.show();

        final Activity aktivitas = requireActivity();
        final ArrayList<Orang> peserta = new ArrayList<>(daftarOrang);
        final String teksTanggal = fmtTanggal.format(tanggal.getTime());
        final String teksJam = jam;

        new Thread(() -> {
            CariTempatOsm.Hasil dataTempat = null;
            ArrayList<Kandidat> hasil = null;
            try {
                for (int i = 0; i < 4; i++) {
                    Thread.sleep(700);
                    if (batalCari[0]) return;
                    if (i == 1) dataTempat = CariTempatOsm.cari(peserta);   // Overpass + cadangan
                    if (batalCari[0]) return;
                    if (i == 3) hasil = HitungSkor.hitung(peserta, dataTempat.daftar);
                    final int ke = i;
                    aktivitas.runOnUiThread(() -> {
                        txtLangkah[ke].setText("✓  " + namaLangkah[ke]);
                        bar.setProgress((ke + 1) * 25);
                    });
                }
            } catch (InterruptedException e) {
                return;
            }

            final ArrayList<Kandidat> akhir = hasil;
            final boolean dariOsm = dataTempat != null && dataTempat.dariOsm;
            final String alasan = dataTempat != null ? dataTempat.alasan : "";
            aktivitas.runOnUiThread(() -> {
                if (dialog.isShowing()) dialog.dismiss();
                if (batalCari[0] || !isAdded()) return;
                if (!dariOsm) {
                    Toast.makeText(aktivitas,
                            "OpenStreetMap gagal (" + alasan + "), memakai data contoh",
                            Toast.LENGTH_LONG).show();
                }
                HasilTerakhir.semua = akhir;   // tidak lewat Intent: datanya besar
                Intent in = new Intent(aktivitas, HasilActivity.class);
                in.putExtra("orang", peserta);
                in.putExtra("tanggal", teksTanggal);
                in.putExtra("jam", teksJam);
                startActivity(in);
            });
        }).start();
    }

    private void resetForm() {
        daftarOrang.clear();
        tanggal = Calendar.getInstance();
        jam = "06.00";
        perbaruiTanggalJam();
        render();
    }

    // Context menu (tekan lama kartu orang)
    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v,
                                    @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        kartuDipilih = v;
        Integer posisi = (Integer) v.getTag();
        menu.setHeaderTitle(daftarOrang.get(posisi).nama);
        requireActivity().getMenuInflater().inflate(R.menu.menu_orang, menu);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.menu_hapus_orang && kartuDipilih != null) {
            hapusOrang((Integer) kartuDipilih.getTag());
            return true;
        }
        return super.onContextItemSelected(item);
    }

    // Panel pilih tanggal (CalendarView) dan jam (Spinner)
    private void tampilkanSheetTanggal() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View isi = getLayoutInflater().inflate(R.layout.dialog_tanggal_jam, null);

        CalendarView cal = isi.findViewById(R.id.calTanggal);
        TextView txtBulan = isi.findViewById(R.id.txtBulan);
        Spinner spJam = isi.findViewById(R.id.spJam);
        Button btnTerapkan = isi.findViewById(R.id.btnTerapkan);

        final Calendar pilihan = (Calendar) tanggal.clone();
        cal.setMinDate(System.currentTimeMillis() - 1000);
        cal.setDate(pilihan.getTimeInMillis());
        txtBulan.setText(fmtBulan.format(pilihan.getTime()));
        cal.setOnDateChangeListener((kv, tahun, bulan, hari) -> {
            pilihan.set(tahun, bulan, hari);
            txtBulan.setText(fmtBulan.format(pilihan.getTime()));
        });

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_dropdown_item, DAFTAR_JAM);
        spJam.setAdapter(adapter);
        spJam.setSelection(Math.max(adapter.getPosition(jam), 0));

        btnTerapkan.setOnClickListener(x -> {
            tanggal = pilihan;
            jam = (String) spJam.getSelectedItem();
            perbaruiTanggalJam();
            dialog.dismiss();
        });

        dialog.setContentView(isi);
        dialog.show();
    }
}