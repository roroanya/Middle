package com.example.middle.ui.profil;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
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

    private LinearLayout listFavorit;
    private TextView txtJumlah, txtKosong;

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

        muatDaftar();
    }

    private void muatDaftar() {
        listFavorit.removeAllViews();
        FavoritRepository repo = new FavoritRepository(this);
        ArrayList<FavoritRepository.Item> data = repo.semua(Sesi.email(this));
        repo.close();

        txtJumlah.setText(data.size() + " tempat disimpan");
        txtKosong.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (FavoritRepository.Item it : data) {
            View kartu = inflater.inflate(R.layout.item_favorit, listFavorit, false);
            ((TextView) kartu.findViewById(R.id.txtNama)).setText(it.nama);
            ((TextView) kartu.findViewById(R.id.txtInfo)).setText(it.area + " · " + it.tipe);

            // Ketuk bintang untuk menghapus dari favorit
            kartu.findViewById(R.id.btnHapus).setOnClickListener(x ->
                    new MaterialAlertDialogBuilder(this)
                            .setTitle("Hapus dari favorit?")
                            .setMessage(it.nama + ", " + it.area)
                            .setNegativeButton("Batal", null)
                            .setPositiveButton("Hapus", (d, w) -> {
                                FavoritRepository r = new FavoritRepository(this);
                                r.hapusById(it.id);
                                r.close();
                                Toast.makeText(this, "Dihapus dari favorit",
                                        Toast.LENGTH_SHORT).show();
                                muatDaftar();
                            })
                            .show());
            listFavorit.addView(kartu);
        }
    }
}