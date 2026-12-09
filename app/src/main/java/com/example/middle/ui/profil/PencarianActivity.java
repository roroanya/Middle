package com.example.middle.ui.profil;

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
import com.example.middle.data.local.PencarianRepository;
import com.example.middle.util.Sesi;
import com.example.middle.util.Tepi;
import com.example.middle.util.BukaAnalisis;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class PencarianActivity extends AppCompatActivity {

    private final SimpleDateFormat fmt =
            new SimpleDateFormat("d MMM, HH.mm", Locale.forLanguageTag("id-ID"));
    private LinearLayout listPencarian;
    private TextView txtJumlah, txtKosong;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pencarian);
        Tepi.terapkan(findViewById(R.id.main));

        ((ImageButton) findViewById(R.id.btnKembali)).setOnClickListener(x -> finish());
        listPencarian = findViewById(R.id.listPencarian);
        txtJumlah = findViewById(R.id.txtJumlah);
        txtKosong = findViewById(R.id.txtKosong);

        muatDaftar();
    }

    private void muatDaftar() {
        listPencarian.removeAllViews();
        PencarianRepository repo = new PencarianRepository(this);
        ArrayList<PencarianRepository.Item> data = repo.semua(Sesi.email(this));
        repo.close();

        txtJumlah.setText(data.size() + " pencarian");
        txtKosong.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (PencarianRepository.Item it : data) {
            View kartu = inflater.inflate(R.layout.item_riwayat, listPencarian, false);
            ((TextView) kartu.findViewById(R.id.txtNama)).setText(it.asal);

            String info = it.jumlah + " orang · " + it.rencana;
            if (it.terbaik != null && !it.terbaik.isEmpty()) {
                info += "\nTerbaik: " + it.terbaik + " (skor " + it.skor + ")";
            }
            ((TextView) kartu.findViewById(R.id.txtInfo)).setText(info);
            ((TextView) kartu.findViewById(R.id.txtTanggal)).setText(fmt.format(new Date(it.waktu)));

            ImageButton btnMenu = kartu.findViewById(R.id.btnMenu);
            btnMenu.setOnClickListener(x -> tampilkanMenu(btnMenu, it));
            kartu.setOnClickListener(x -> BukaAnalisis.pencarian(this, it.id));
            listPencarian.addView(kartu);
        }
    }

    private void tampilkanMenu(View jangkar, PencarianRepository.Item it) {
        PopupMenu popup = new PopupMenu(this, jangkar);
        popup.getMenuInflater().inflate(R.menu.menu_riwayat, popup.getMenu());

        SpannableString merah = new SpannableString("Hapus dari riwayat");
        merah.setSpan(new ForegroundColorSpan(ContextCompat.getColor(this, R.color.error)),
                0, merah.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        popup.getMenu().findItem(R.id.menu_hapus_riwayat).setTitle(merah);

        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.menu_hapus_riwayat) {
                new MaterialAlertDialogBuilder(this)
                        .setTitle("Hapus pencarian ini?")
                        .setMessage(it.asal)
                        .setNegativeButton("Batal", null)
                        .setPositiveButton("Hapus", (d, w) -> {
                            PencarianRepository repo = new PencarianRepository(this);
                            repo.hapus(it.id);
                            repo.close();
                            Toast.makeText(this, "Pencarian dihapus", Toast.LENGTH_SHORT).show();
                            muatDaftar();
                        })
                        .show();
            }
            return true;
        });
        popup.show();
    }
}