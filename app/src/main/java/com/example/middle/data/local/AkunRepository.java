package com.example.middle.data.local;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

public class AkunRepository extends SQLiteOpenHelper {

    private static final String DB_NAMA = "middle.db";
    private static final int DB_VERSI = 1;

    public AkunRepository(Context context) {
        super(context.getApplicationContext(), DB_NAMA, null, DB_VERSI);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE akun ("
                + "email TEXT PRIMARY KEY, "
                + "nama TEXT NOT NULL, "
                + "garam TEXT NOT NULL, "
                + "sandi_hash TEXT NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int versiLama, int versiBaru) {
        db.execSQL("DROP TABLE IF EXISTS akun");
        onCreate(db);
    }

    // Cek apakah email sudah terdaftar
    public boolean emailAda(String email) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT 1 FROM akun WHERE email = ?", new String[]{email})) {
            return c.moveToFirst();
        }
    }

    // Simpan akun baru. Kata sandi disimpan dalam bentuk hash, bukan teks asli.
    public boolean daftar(String nama, String email, String sandi) {
        String garam = buatGaram();
        ContentValues v = new ContentValues();
        v.put("email", email);
        v.put("nama", nama);
        v.put("garam", garam);
        v.put("sandi_hash", hash(sandi, garam));
        return getWritableDatabase().insert("akun", null, v) != -1;
    }

    // Mengembalikan nama pengguna kalau email dan kata sandi benar, null kalau salah
    public String masuk(String email, String sandi) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT nama, garam, sandi_hash FROM akun WHERE email = ?", new String[]{email})) {
            if (!c.moveToFirst()) {
                return null;
            }
            String nama = c.getString(0);
            String garam = c.getString(1);
            String tersimpan = c.getString(2);
            return hash(sandi, garam).equals(tersimpan) ? nama : null;
        }
    }

    // Ubah nama, email, dan (opsional) kata sandi. sandiBaru null = kata sandi tidak diganti.
    public boolean ubah(String emailLama, String nama, String emailBaru, String sandiBaru) {
        ContentValues v = new ContentValues();
        v.put("nama", nama);
        v.put("email", emailBaru);
        if (sandiBaru != null) {
            String garam = buatGaram();
            v.put("garam", garam);
            v.put("sandi_hash", hash(sandiBaru, garam));
        }
        try {
            return getWritableDatabase().update("akun", v, "email = ?",
                    new String[]{emailLama}) == 1;
        } catch (android.database.sqlite.SQLiteConstraintException e) {
            return false;   // email bentrok dengan akun lain
        }
    }

    private String buatGaram() {
        byte[] b = new byte[16];
        new SecureRandom().nextBytes(b);
        return Base64.encodeToString(b, Base64.NO_WRAP);
    }

    private String hash(String sandi, String garam) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] h = md.digest((garam + sandi).getBytes(StandardCharsets.UTF_8));
            return Base64.encodeToString(h, Base64.NO_WRAP);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}