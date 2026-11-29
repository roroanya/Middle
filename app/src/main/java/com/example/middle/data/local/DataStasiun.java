package com.example.middle.data.local;

import java.util.ArrayList;

public class DataStasiun {

    public static class Stasiun {
        public final String nama;
        public final String tipe;
        public final double lat;
        public final double lon;

        Stasiun(String nama, String tipe, double lat, double lon) {
            this.nama = nama;
            this.tipe = tipe;
            this.lat = lat;
            this.lon = lon;
        }
    }

    public static final String[] TIPE = {"KRL", "MRT", "LRT"};

    private static final Stasiun[] SEMUA = {
            new Stasiun("Stasiun Cisauk", "KRL", -6.3236, 106.6405),
            new Stasiun("Stasiun Rawa Buntu", "KRL", -6.3178, 106.6709),
            new Stasiun("Stasiun Depok", "KRL", -6.4045, 106.8180),
            new Stasiun("Stasiun Bogor", "KRL", -6.5953, 106.7905),
            new Stasiun("Stasiun Bekasi", "KRL", -6.2362, 106.9990),
            new Stasiun("Stasiun Sudirman", "KRL", -6.2025, 106.8230),
            new Stasiun("Stasiun Tebet", "KRL", -6.2260, 106.8585),
            new Stasiun("Stasiun Manggarai", "KRL", -6.2095, 106.8500),

            new Stasiun("Lebak Bulus", "MRT", -6.2891, 106.7745),
            new Stasiun("Fatmawati", "MRT", -6.2924, 106.7922),
            new Stasiun("Blok M", "MRT", -6.2442, 106.7984),
            new Stasiun("Dukuh Atas BNI", "MRT", -6.2008, 106.8228),
            new Stasiun("Bundaran HI", "MRT", -6.1950, 106.8230),

            new Stasiun("Harjamukti", "LRT", -6.3830, 106.8995),
            new Stasiun("Cibubur Junction", "LRT", -6.3706, 106.8942),
            new Stasiun("Cawang", "LRT", -6.2427, 106.8706),
            new Stasiun("Velodrome", "LRT", -6.1943, 106.8886),
            new Stasiun("Pegangsaan Dua", "LRT", -6.1573, 106.9070)
    };

    public static ArrayList<Stasiun> menurutTipe(String tipe) {
        ArrayList<Stasiun> hasil = new ArrayList<>();
        for (Stasiun s : SEMUA) {
            if (s.tipe.equals(tipe)) hasil.add(s);
        }
        return hasil;
    }

    // Mencari stasiun yang namanya sama persis (tanpa peduli huruf besar/kecil)
    public static Stasiun cari(String tipe, String nama) {
        for (Stasiun s : SEMUA) {
            if (s.tipe.equals(tipe) && s.nama.equalsIgnoreCase(nama.trim())) return s;
        }
        return null;
    }
}