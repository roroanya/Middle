package com.example.middle.ui.profil;

import com.example.middle.util.BukaAnalisis;

import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.middle.R;
import com.example.middle.data.local.RiwayatRepository;
import com.example.middle.util.Sesi;
import com.example.middle.util.Tepi;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class TersimpanActivity extends AppCompatActivity {

    private final SimpleDateFormat fmt =
            new SimpleDateFormat("d MMM", Locale.forLanguageTag("id-ID"));
    private LinearLayout listTersimpan;
    private TextView txtJumlah, txtKosong;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tersimpan);
        Tepi.terapkan(findViewById(R.id.main));

        ((ImageButton) findViewById(R.id.btnKembali)).setOnClickListener(x -> finish());
        listTersimpan = findViewById(R.id.listTersimpan);
        txtJumlah = findViewById(R.id.txtJumlah);
        txtKosong = findViewById(R.id.txtKosong);

        muatDaftar();
    }

    private void muatDaftar() {
        listTersimpan.removeAllViews();
        RiwayatRepository repo = new RiwayatRepository(this);
        ArrayList<RiwayatRepository.Item> data = repo.semua(Sesi.email(this));
        repo.close();

        txtJumlah.setText(data.size() + " hasil disimpan");
        txtKosong.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (RiwayatRepository.Item it : data) {
            View kartu = inflater.inflate(R.layout.item_riwayat, listTersimpan, false);
            ((TextView) kartu.findViewById(R.id.txtNama)).setText(it.nama + ", " + it.area);
            ((TextView) kartu.findViewById(R.id.txtInfo)).setText(
                    it.jumlah + " orang · " + it.tipe + " · skor " + it.skor);
            ((TextView) kartu.findViewById(R.id.txtTanggal)).setText(fmt.format(new Date(it.waktu)));

            ImageButton btnMenu = kartu.findViewById(R.id.btnMenu);
            btnMenu.setOnClickListener(x -> tampilkanMenu(btnMenu, it));
            kartu.setOnClickListener(x -> BukaAnalisis.riwayat(this, it.id));
            listTersimpan.addView(kartu);
        }
    }

    // Popup menu titik tiga: Hapus riwayat ini / Batal
    private void tampilkanMenu(View jangkar, RiwayatRepository.Item it) {
        PopupMenu popup = new PopupMenu(this, jangkar);
        popup.getMenuInflater().inflate(R.menu.menu_riwayat, popup.getMenu());

        SpannableString merah = new SpannableString("Hapus riwayat ini");
        merah.setSpan(new ForegroundColorSpan(ContextCompat.getColor(this, R.color.error)),
                0, merah.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        popup.getMenu().findItem(R.id.menu_hapus_riwayat).setTitle(merah);

        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.menu_hapus_riwayat) {
                konfirmasiHapus(it);
            }
            return true;
        });
        popup.show();
    }

    private void konfirmasiHapus(RiwayatRepository.Item it) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Hapus riwayat?")
                .setMessage(it.nama + ", " + it.area + " akan dihapus dari riwayat.")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus", (d, w) -> {
                    RiwayatRepository repo = new RiwayatRepository(this);
                    repo.hapus(it.id);
                    repo.close();
                    Toast.makeText(this, "Riwayat dihapus", Toast.LENGTH_SHORT).show();
                    muatDaftar();
                })
                .show();
    }
}