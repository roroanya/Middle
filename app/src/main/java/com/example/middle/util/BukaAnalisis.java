package com.example.middle.util;

import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.example.middle.data.local.PencarianRepository;
import com.example.middle.data.local.RiwayatRepository;
import com.example.middle.model.Kandidat;
import com.example.middle.model.Orang;
import com.example.middle.ui.hasil.DetailAreaActivity;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

// Menyimpan hasil analisis ke database (serialisasi) dan membukanya lagi di halaman Detail
public final class BukaAnalisis {

    private BukaAnalisis() {}

    public static byte[] serialisasi(Object o) {
        if (o == null) return null;
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            oos.writeObject(o);
            oos.flush();
            return bos.toByteArray();
        } catch (IOException e) {
            return null;
        }
    }

    private static Object baca(byte[] data) {
        if (data == null) return null;
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(data))) {
            return ois.readObject();
        } catch (Exception e) {
            return null;
        }
    }

    public static void riwayat(Context c, long id) {
        RiwayatRepository repo = new RiwayatRepository(c);
        byte[][] blob = repo.ambilAnalisis(id);
        repo.close();
        buka(c, blob);
    }

    public static void pencarian(Context c, long id) {
        PencarianRepository repo = new PencarianRepository(c);
        byte[][] blob = repo.ambilAnalisis(id);
        repo.close();
        buka(c, blob);
    }

    @SuppressWarnings("unchecked")
    private static void buka(Context c, byte[][] blob) {
        Kandidat k = null;
        ArrayList<Orang> orang = null;
        if (blob != null) {
            Object ok = baca(blob[0]);
            Object oo = baca(blob[1]);
            if (ok instanceof Kandidat) k = (Kandidat) ok;
            if (oo instanceof ArrayList) orang = (ArrayList<Orang>) oo;
        }
        if (k == null || orang == null) {
            Toast.makeText(c, "Data analisis belum tersimpan untuk catatan ini. "
                    + "Lakukan pencarian baru.", Toast.LENGTH_LONG).show();
            return;
        }
        Intent in = new Intent(c, DetailAreaActivity.class);
        in.putExtra("kandidat", k);
        in.putExtra("orang", orang);
        c.startActivity(in);
    }
}