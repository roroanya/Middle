package com.example.middle.util;

import android.content.Context;
import android.content.SharedPreferences;

public final class Sesi {
    private static final String BERKAS = "middle_sesi";

    private Sesi() {}

    private static SharedPreferences sp(Context c) {
        return c.getApplicationContext().getSharedPreferences(BERKAS, Context.MODE_PRIVATE);
    }

    public static void masuk(Context c, String email, String nama) {
        sp(c).edit().putString("email", email).putString("nama", nama).apply();
    }

    public static void keluar(Context c) {
        sp(c).edit().remove("email").remove("nama").apply();
        HasilTerakhir.orang = null;
        HasilTerakhir.kandidat = null;
    }

    public static String email(Context c) { return sp(c).getString("email", ""); }

    public static String nama(Context c) { return sp(c).getString("nama", ""); }

    public static int pencarian(Context c) {
        return sp(c).getInt("pencarian_" + email(c), 0);
    }

    public static void tambahPencarian(Context c) {
        sp(c).edit().putInt("pencarian_" + email(c), pencarian(c) + 1).apply();
    }

    public static boolean bunyi(Context c) { return sp(c).getBoolean("bunyi", true); }

    public static void setBunyi(Context c, boolean aktif) {
        sp(c).edit().putBoolean("bunyi", aktif).apply();
    }
}