package com.example.middle.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.middle.R;
import com.example.middle.data.local.FavoritRepository;
import com.example.middle.data.local.PencarianRepository;
import com.example.middle.data.local.RiwayatRepository;
import com.example.middle.ui.auth.LoginActivity;
import com.example.middle.ui.profil.BantuanActivity;
import com.example.middle.ui.profil.EditProfilActivity;
import com.example.middle.ui.profil.FavoritActivity;
import com.example.middle.ui.profil.PencarianActivity;
import com.example.middle.ui.profil.TentangActivity;
import com.example.middle.ui.profil.TersimpanActivity;
import com.example.middle.util.Sesi;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class ProfilFragment extends Fragment {

    private TextView txtAvatar, txtNama, txtEmail, txtPencarian, txtTersimpan, txtFavorit;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profil, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        txtAvatar = view.findViewById(R.id.txtAvatar);
        txtNama = view.findViewById(R.id.txtNama);
        txtEmail = view.findViewById(R.id.txtEmail);
        txtPencarian = view.findViewById(R.id.txtPencarian);
        txtTersimpan = view.findViewById(R.id.txtTersimpan);
        txtFavorit = view.findViewById(R.id.txtFavorit);

        view.findViewById(R.id.cardAkun).setOnClickListener(x -> buka(EditProfilActivity.class));
        view.findViewById(R.id.cardPencarian).setOnClickListener(x -> buka(PencarianActivity.class));
        view.findViewById(R.id.cardTersimpan).setOnClickListener(x -> buka(TersimpanActivity.class));
        view.findViewById(R.id.cardFavorit).setOnClickListener(x -> buka(FavoritActivity.class));
        view.findViewById(R.id.cardBantuan).setOnClickListener(x -> buka(BantuanActivity.class));
        view.findViewById(R.id.cardTentang).setOnClickListener(x -> buka(TentangActivity.class));
        view.findViewById(R.id.btnKeluar).setOnClickListener(x -> konfirmasiKeluar());
    }

    @Override
    public void onResume() {
        super.onResume();
        String nama = Sesi.nama(requireContext());
        if (nama.isEmpty()) nama = "Pengguna";
        txtNama.setText(nama);
        txtAvatar.setText(nama.substring(0, 1).toUpperCase());
        String email = Sesi.email(requireContext());
        txtEmail.setText(email.isEmpty() ? "-" : email);

        PencarianRepository pencarian = new PencarianRepository(requireContext());
        txtPencarian.setText(String.valueOf(pencarian.hitung(email)));
        pencarian.close();

        RiwayatRepository riwayat = new RiwayatRepository(requireContext());
        txtTersimpan.setText(String.valueOf(riwayat.hitung(email)));
        riwayat.close();

        FavoritRepository favorit = new FavoritRepository(requireContext());
        txtFavorit.setText(String.valueOf(favorit.hitung(email)));
        favorit.close();
    }

    private void buka(Class<?> tujuan) {
        startActivity(new Intent(requireContext(), tujuan));
    }

    private void konfirmasiKeluar() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Keluar dari akun?")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Keluar", (d, w) -> {
                    Sesi.keluar(requireContext());
                    Intent in = new Intent(requireContext(), LoginActivity.class);
                    in.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(in);
                })
                .show();
    }
}