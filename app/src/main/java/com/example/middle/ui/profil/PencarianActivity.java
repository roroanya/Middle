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
import com.example.middle.data.local.PencarianRepository;
import com.example.middle.util.BukaAnalisis;
import com.example.middle.util.Sesi;
import com.example.middle.util.Tepi;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class PencarianActivity extends AppCompatActivity {

    private final SimpleDateFormat fmt =
            new SimpleDateFormat("d MMM, HH.mm", Locale.forLanguageTag("id-ID"));
    private ListView listPencarian;
    private TextView txtJumlah, txtKosong;
    private final ArrayList<PencarianRepository.Item> data = new ArrayList<>();
    private PencarianAdapter adapter;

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

        adapter = new PencarianAdapter();
        listPencarian.setAdapter(adapter);
        // Ketuk item -> tampilkan peta analisis
        listPencarian.setOnItemClickListener((parent, view, position, id) ->
                BukaAnalisis.pencarian(this, data.get(position).id));

        muatDaftar();
    }

    private void muatDaftar() {
        PencarianRepository repo = new PencarianRepository(this);
        ArrayList<PencarianRepository.Item> baru = repo.semua(Sesi.email(this));
        repo.close();

        data.clear();
        data.addAll(baru);
        adapter.notifyDataSetChanged();

        txtJumlah.setText(data.size() + " pencarian · ketuk untuk melihat peta analisis");
        txtKosong.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);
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

    // Adapter: data pencarian -> tampilan item_riwayat
    private class PencarianAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return data.size();
        }

        @Override
        public PencarianRepository.Item getItem(int position) {
            return data.get(position);
        }

        @Override
        public long getItemId(int position) {
            return data.get(position).id;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(PencarianActivity.this)
                        .inflate(R.layout.item_riwayat, parent, false);
            }
            PencarianRepository.Item it = getItem(position);
            ((TextView) convertView.findViewById(R.id.txtNama)).setText(it.asal);

            String info = it.jumlah + " orang · " + it.rencana;
            if (it.terbaik != null && !it.terbaik.isEmpty()) {
                info += "\nTerbaik: " + it.terbaik + " (skor " + it.skor + ")";
            }
            ((TextView) convertView.findViewById(R.id.txtInfo)).setText(info);
            ((TextView) convertView.findViewById(R.id.txtTanggal))
                    .setText(fmt.format(new Date(it.waktu)));

            ImageButton btnMenu = convertView.findViewById(R.id.btnMenu);
            btnMenu.setOnClickListener(x -> tampilkanMenu(btnMenu, it));
            return convertView;
        }
    }
}