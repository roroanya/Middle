package com.example.middle.ui.profil;

import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.middle.R;
import com.example.middle.data.local.RiwayatRepository;
import com.example.middle.util.BukaAnalisis;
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
    private ListView listTersimpan;
    private TextView txtJumlah, txtKosong;
    private final ArrayList<RiwayatRepository.Item> data = new ArrayList<>();
    private TersimpanAdapter adapter;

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

        adapter = new TersimpanAdapter();
        listTersimpan.setAdapter(adapter);
        // Ketuk item -> tampilkan hasil analisis
        listTersimpan.setOnItemClickListener((parent, view, position, id) ->
                BukaAnalisis.riwayat(this, data.get(position).id));

        muatDaftar();
    }

    private void muatDaftar() {
        RiwayatRepository repo = new RiwayatRepository(this);
        ArrayList<RiwayatRepository.Item> baru = repo.semua(Sesi.email(this));
        repo.close();

        data.clear();
        data.addAll(baru);
        adapter.notifyDataSetChanged();

        txtJumlah.setText(data.size() + " hasil disimpan · ketuk untuk melihat analisis");
        txtKosong.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);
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

    // Adapter: data riwayat -> tampilan item_riwayat
    private class TersimpanAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return data.size();
        }

        @Override
        public RiwayatRepository.Item getItem(int position) {
            return data.get(position);
        }

        @Override
        public long getItemId(int position) {
            return data.get(position).id;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(TersimpanActivity.this)
                        .inflate(R.layout.item_riwayat, parent, false);
            }
            RiwayatRepository.Item it = getItem(position);
            ((TextView) convertView.findViewById(R.id.txtNama)).setText(it.nama + ", " + it.area);
            ((TextView) convertView.findViewById(R.id.txtInfo)).setText(
                    it.jumlah + " orang · " + it.tipe + " · skor " + it.skor);
            ((TextView) convertView.findViewById(R.id.txtTanggal))
                    .setText(fmt.format(new Date(it.waktu)));

            ImageButton btnMenu = convertView.findViewById(R.id.btnMenu);
            btnMenu.setOnClickListener(x -> tampilkanMenu(btnMenu, it));
            return convertView;
        }
    }
}