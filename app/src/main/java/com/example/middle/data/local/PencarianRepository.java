package com.example.middle.data.local;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class PencarianRepository extends SQLiteOpenHelper {

    private static final String DB_NAMA = "middle_pencarian.db";
    private static final int DB_VERSI = 2;

    public static class Item {
        public long id;
        public int jumlah, skor;
        public String asal, rencana, terbaik;
        public long waktu;
    }

    public PencarianRepository(Context context) {
        super(context.getApplicationContext(), DB_NAMA, null, DB_VERSI);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE pencarian ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "email TEXT NOT NULL, "
                + "waktu INTEGER, "
                + "jumlah INTEGER, "
                + "asal TEXT, "
                + "rencana TEXT, "
                + "terbaik TEXT, "
                + "skor INTEGER, "
                + "kandidat BLOB, "
                + "orang BLOB)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int lama, int baru) {
        if (lama < 2) {
            db.execSQL("ALTER TABLE pencarian ADD COLUMN kandidat BLOB");
            db.execSQL("ALTER TABLE pencarian ADD COLUMN orang BLOB");
        }
    }

    public void simpan(String email, int jumlah, String asal, String rencana,
                       String terbaik, int skor, byte[] kandidatBlob, byte[] orangBlob) {
        ContentValues v = new ContentValues();
        v.put("email", email);
        v.put("waktu", System.currentTimeMillis());
        v.put("jumlah", jumlah);
        v.put("asal", asal);
        v.put("rencana", rencana);
        v.put("terbaik", terbaik);
        v.put("skor", skor);
        v.put("kandidat", kandidatBlob);
        v.put("orang", orangBlob);
        getWritableDatabase().insert("pencarian", null, v);
    }

    public ArrayList<Item> semua(String email) {
        ArrayList<Item> hasil = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, waktu, jumlah, asal, rencana, terbaik, skor FROM pencarian "
                        + "WHERE email = ? ORDER BY waktu DESC", new String[]{email})) {
            while (c.moveToNext()) {
                Item it = new Item();
                it.id = c.getLong(0);
                it.waktu = c.getLong(1);
                it.jumlah = c.getInt(2);
                it.asal = c.getString(3);
                it.rencana = c.getString(4);
                it.terbaik = c.getString(5);
                it.skor = c.getInt(6);
                hasil.add(it);
            }
        }
        return hasil;
    }

    // {kandidat, orang} dalam bentuk byte; null kalau catatan lama belum menyimpannya
    public byte[][] ambilAnalisis(long id) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT kandidat, orang FROM pencarian WHERE id = ?",
                new String[]{String.valueOf(id)})) {
            if (!c.moveToFirst()) return null;
            return new byte[][]{c.getBlob(0), c.getBlob(1)};
        }
    }

    public void hapus(long id) {
        getWritableDatabase().delete("pencarian", "id = ?", new String[]{String.valueOf(id)});
    }

    public int hitung(String email) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM pencarian WHERE email = ?", new String[]{email})) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    // Dipanggil saat pengguna mengganti email akunnya
    public void ubahEmail(String lama, String baru) {
        getWritableDatabase().execSQL("UPDATE pencarian SET email = ? WHERE email = ?",
                new Object[]{baru, lama});
    }
}