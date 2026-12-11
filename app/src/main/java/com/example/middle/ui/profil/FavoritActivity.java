package com.example.middle.ui.profil;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.middle.R;
import com.example.middle.data.local.FavoritRepository;
import com.example.middle.util.Sesi;
import com.example.middle.util.Tepi;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;

public class FavoritActivity extends AppCompatActivity {

    private ListView listFavorit;
    private TextView txtJumlah, txtKosong;
    private final ArrayList<FavoritRepository.Item> data = new ArrayList<>();
    private FavoritAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_favorit);
        Tepi.terapkan(findViewById(R.id.main));

        ((ImageButton) findViewById(R.id.btnKembali)).setOnClickListener(x -> finish());
        listFavorit = findViewById(R.id.listFavorit);
        txtJumlah = findViewById(R.id.txtJumlah);
        txtKosong = findViewById(R.id.txtKosong);

        adapter = new FavoritAdapter();
        listFavorit.setAdapter(adapter);

        muatDaftar();
    }

    // Ambil ulang data dari SQLite lalu beri tahu adapter
    private void muatDaftar() {
        FavoritRepository repo = new FavoritRepository(this);
        ArrayList<FavoritRepository.Item> baru = repo.semua(Sesi.email(this));
        repo.close();

        data.clear();
        data.addAll(baru);
        adapter.notifyDataSetChanged();

        txtJumlah.setText(data.size() + " tempat disimpan");
        txtKosong.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void konfirmasiHapus(FavoritRepository.Item it) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Hapus dari favorit?")
                .setMessage(it.nama + ", " + it.area)
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus", (d, w) -> {
                    FavoritRepository r = new FavoritRepository(this);
                    r.hapusById(it.id);
                    r.close();
                    Toast.makeText(this, "Dihapus dari favorit", Toast.LENGTH_SHORT).show();
                    muatDaftar();
                })
                .show();
    }

    // Adapter: menghubungkan data (ArrayList) dengan tampilan item_favorit pada ListView
    private class FavoritAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return data.size();
        }

        @Override
        public FavoritRepository.Item getItem(int position) {
            return data.get(position);
        }

        @Override
        public long getItemId(int position) {
            return data.get(position).id;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(FavoritActivity.this)
                        .inflate(R.layout.item_favorit, parent, false);
            }
            FavoritRepository.Item it = getItem(position);
            ((TextView) convertView.findViewById(R.id.txtNama)).setText(it.nama);
            ((TextView) convertView.findViewById(R.id.txtInfo)).setText(it.area + " · " + it.tipe);
            // Ketuk bintang untuk menghapus dari favorit
            convertView.findViewById(R.id.btnHapus).setOnClickListener(x -> konfirmasiHapus(it));
            return convertView;
        }
    }
}