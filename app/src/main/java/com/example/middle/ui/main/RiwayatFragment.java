package com.example.middle.ui.main;

import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.middle.R;
import com.example.middle.data.local.RiwayatRepository;
import com.example.middle.util.Sesi;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

import com.example.middle.util.BukaAnalisis;

public class RiwayatFragment extends Fragment {

    private final SimpleDateFormat fmt =
            new SimpleDateFormat("d MMM", Locale.forLanguageTag("id-ID"));
    private LinearLayout listRiwayat;
    private TextView txtKosong;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_riwayat, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        listRiwayat = view.findViewById(R.id.listRiwayat);
        txtKosong = view.findViewById(R.id.txtKosong);
    }

    @Override
    public void onResume() {
        super.onResume();
        muatDaftar();
    }

    private void muatDaftar() {
        listRiwayat.removeAllViews();
        RiwayatRepository repo = new RiwayatRepository(requireContext());
        ArrayList<RiwayatRepository.Item> data = repo.semua(Sesi.email(requireContext()));
        repo.close();

        txtKosong.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);
        LayoutInflater inflater = LayoutInflater.from(requireContext());

        for (RiwayatRepository.Item it : data) {
            View kartu = inflater.inflate(R.layout.item_riwayat, listRiwayat, false);
            ((TextView) kartu.findViewById(R.id.txtNama)).setText(it.nama + ", " + it.area);
            ((TextView) kartu.findViewById(R.id.txtInfo)).setText(
                    it.jumlah + " orang · " + it.tipe + " · skor " + it.skor);
            ((TextView) kartu.findViewById(R.id.txtTanggal)).setText(fmt.format(new Date(it.waktu)));

            ImageButton btnMenu = kartu.findViewById(R.id.btnMenu);
            btnMenu.setOnClickListener(x -> tampilkanMenu(btnMenu, it));
            kartu.setOnClickListener(x -> BukaAnalisis.riwayat(requireContext(), it.id));
            listRiwayat.addView(kartu);
        }
    }

    // Popup menu titik tiga: Hapus riwayat ini / Batal
    private void tampilkanMenu(View jangkar, RiwayatRepository.Item it) {
        PopupMenu popup = new PopupMenu(requireContext(), jangkar);
        popup.getMenuInflater().inflate(R.menu.menu_riwayat, popup.getMenu());

        SpannableString merah = new SpannableString("Hapus riwayat ini");
        merah.setSpan(new ForegroundColorSpan(
                        ContextCompat.getColor(requireContext(), R.color.error)),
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
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Hapus riwayat?")
                .setMessage(it.nama + ", " + it.area + " akan dihapus dari riwayat.")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus", (d, w) -> {
                    RiwayatRepository repo = new RiwayatRepository(requireContext());
                    repo.hapus(it.id);
                    repo.close();
                    Toast.makeText(requireContext(), "Riwayat dihapus", Toast.LENGTH_SHORT).show();
                    muatDaftar();
                })
                .show();
    }
}