package com.example.middle.data.local;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.middle.model.Kandidat;

import java.util.ArrayList;

public class RiwayatRepository extends SQLiteOpenHelper {

    private static final String DB_NAMA = "middle_riwayat.db";
    private static final int DB_VERSI = 2;

    public static class Item {
        public long id;
        public String nama, area, tipe;
        public int jumlah, skor;
        public long waktu;
    }

    public RiwayatRepository(Context context) {
        super(context.getApplicationContext(), DB_NAMA, null, DB_VERSI);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE riwayat ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "email TEXT NOT NULL, "
                + "nama TEXT NOT NULL, "
                + "area TEXT, "
                + "tipe TEXT, "
                + "jumlah INTEGER, "
                + "skor INTEGER, "
                + "waktu INTEGER, "
                + "kandidat BLOB, "
                + "orang BLOB)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int lama, int baru) {
        if (lama < 2) {
            db.execSQL("ALTER TABLE riwayat ADD COLUMN kandidat BLOB");
            db.execSQL("ALTER TABLE riwayat ADD COLUMN orang BLOB");
        }
    }

    public void simpan(String email, Kandidat k, int jumlahOrang,
                       byte[] kandidatBlob, byte[] orangBlob) {
        ContentValues v = new ContentValues();
        v.put("email", email);
        v.put("nama", k.nama);
        v.put("area", k.area);
        v.put("tipe", k.tipe);
        v.put("jumlah", jumlahOrang);
        v.put("skor", (int) Math.round(k.skor));
        v.put("waktu", System.currentTimeMillis());
        v.put("kandidat", kandidatBlob);
        v.put("orang", orangBlob);
        getWritableDatabase().insert("riwayat", null, v);
    }

    public ArrayList<Item> semua(String email) {
        ArrayList<Item> hasil = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, nama, area, tipe, jumlah, skor, waktu FROM riwayat "
                        + "WHERE email = ? ORDER BY waktu DESC", new String[]{email})) {
            while (c.moveToNext()) {
                Item it = new Item();
                it.id = c.getLong(0);
                it.nama = c.getString(1);
                it.area = c.getString(2);
                it.tipe = c.getString(3);
                it.jumlah = c.getInt(4);
                it.skor = c.getInt(5);
                it.waktu = c.getLong(6);
                hasil.add(it);
            }
        }
        return hasil;
    }

    // {kandidat, orang} dalam bentuk byte; null kalau catatan lama belum menyimpannya
    public byte[][] ambilAnalisis(long id) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT kandidat, orang FROM riwayat WHERE id = ?",
                new String[]{String.valueOf(id)})) {
            if (!c.moveToFirst()) return null;
            return new byte[][]{c.getBlob(0), c.getBlob(1)};
        }
    }

    public void hapus(long id) {
        getWritableDatabase().delete("riwayat", "id = ?", new String[]{String.valueOf(id)});
    }

    public int hitung(String email) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM riwayat WHERE email = ?", new String[]{email})) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    // Dipanggil saat pengguna mengganti email akunnya
    public void ubahEmail(String lama, String baru) {
        getWritableDatabase().execSQL("UPDATE riwayat SET email = ? WHERE email = ?",
                new Object[]{baru, lama});
    }
}