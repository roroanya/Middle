package com.example.middle.data.local;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.Locale;

public class FavoritRepository extends SQLiteOpenHelper {

    private static final String DB_NAMA = "middle_favorit.db";
    private static final int DB_VERSI = 1;

    public static class Item {
        public long id;
        public String nama, area, tipe;
        public double lat, lon;
    }

    public FavoritRepository(Context context) {
        super(context.getApplicationContext(), DB_NAMA, null, DB_VERSI);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE favorit ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "kunci TEXT NOT NULL UNIQUE, "
                + "email TEXT NOT NULL, "
                + "nama TEXT NOT NULL, "
                + "area TEXT, "
                + "tipe TEXT, "
                + "lat REAL, "
                + "lon REAL, "
                + "waktu INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int lama, int baru) {
        db.execSQL("DROP TABLE IF EXISTS favorit");
        onCreate(db);
    }

    // Satu tempat dianggap sama kalau email, nama, dan koordinatnya sama
    private String kunci(String email, DataTempat.Tempat t) {
        return String.format(Locale.US, "%s|%s|%d|%d", email, t.nama.toLowerCase(Locale.ROOT),
                Math.round(t.lat * 100000), Math.round(t.lon * 100000));
    }

    public void tambah(String email, DataTempat.Tempat t) {
        ContentValues v = new ContentValues();
        v.put("kunci", kunci(email, t));
        v.put("email", email);
        v.put("nama", t.nama);
        v.put("area", t.area);
        v.put("tipe", t.tipe);
        v.put("lat", t.lat);
        v.put("lon", t.lon);
        v.put("waktu", System.currentTimeMillis());
        getWritableDatabase().insertWithOnConflict("favorit", null, v,
                SQLiteDatabase.CONFLICT_IGNORE);
    }

    public void hapus(String email, DataTempat.Tempat t) {
        getWritableDatabase().delete("favorit", "kunci = ?", new String[]{kunci(email, t)});
    }

    public void hapusById(long id) {
        getWritableDatabase().delete("favorit", "id = ?", new String[]{String.valueOf(id)});
    }

    public boolean ada(String email, DataTempat.Tempat t) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT 1 FROM favorit WHERE kunci = ?", new String[]{kunci(email, t)})) {
            return c.moveToFirst();
        }
    }

    public int hitung(String email) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM favorit WHERE email = ?", new String[]{email})) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    public ArrayList<Item> semua(String email) {
        ArrayList<Item> hasil = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, nama, area, tipe, lat, lon FROM favorit "
                        + "WHERE email = ? ORDER BY waktu DESC",
                new String[]{email})) {
            while (c.moveToNext()) {
                Item it = new Item();
                it.id = c.getLong(0);
                it.nama = c.getString(1);
                it.area = c.getString(2);
                it.tipe = c.getString(3);
                it.lat = c.getDouble(4);
                it.lon = c.getDouble(5);
                hasil.add(it);
            }
        }
        return hasil;
    }

    // Dipanggil saat pengguna mengganti email akunnya (kolom kunci diawali email)
    public void ubahEmail(String lama, String baru) {
        getWritableDatabase().execSQL(
                "UPDATE favorit SET email = ?, kunci = ? || substr(kunci, length(?) + 1) "
                        + "WHERE email = ?",
                new Object[]{baru, baru, lama, lama});
    }
}