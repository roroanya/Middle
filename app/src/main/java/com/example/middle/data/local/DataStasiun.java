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

    private static final ArrayList<Stasiun> SEMUA = new ArrayList<>();
    static {
        // KRL - Lintas Bogor
        krl("Bogor", -6.5953, 106.7905);
        krl("Cilebut", -6.5304, 106.8000);
        krl("Bojong Gede", -6.4936, 106.7948);
        krl("Citayam", -6.4495, 106.8025);
        krl("Depok", -6.4045, 106.8180);
        krl("Depok Baru", -6.3911, 106.8219);
        krl("Pondok Cina", -6.3693, 106.8319);
        krl("Universitas Indonesia", -6.3607, 106.8316);
        krl("Universitas Pancasila", -6.3410, 106.8350);
        krl("Lenteng Agung", -6.3303, 106.8353);
        krl("Tanjung Barat", -6.3080, 106.8390);
        krl("Pasar Minggu", -6.2844, 106.8444);
        krl("Pasar Minggu Baru", -6.2730, 106.8450);
        krl("Duren Kalibata", -6.2556, 106.8548);
        krl("Cawang", -6.2427, 106.8588);
        krl("Tebet", -6.2262, 106.8584);
        krl("Manggarai", -6.2095, 106.8500);
        krl("Cikini", -6.1985, 106.8412);
        krl("Gondangdia", -6.1862, 106.8326);
        krl("Juanda", -6.1668, 106.8307);
        krl("Sawah Besar", -6.1604, 106.8274);
        krl("Mangga Besar", -6.1517, 106.8269);
        krl("Jayakarta", -6.1417, 106.8230);
        krl("Jakarta Kota", -6.1376, 106.8147);

        // KRL - Lintas Cikarang
        krl("Cikarang", -6.2563, 107.1536);
        krl("Metland Telagamurni", -6.2512, 107.1132);
        krl("Cibitung", -6.2465, 107.0765);
        krl("Tambun", -6.2480, 107.0510);
        krl("Bekasi Timur", -6.2464, 107.0185);
        krl("Bekasi", -6.2362, 106.9990);
        krl("Kranji", -6.2243, 106.9798);
        krl("Cakung", -6.2190, 106.9500);
        krl("Klender Baru", -6.2175, 106.9398);
        krl("Buaran", -6.2155, 106.9233);
        krl("Klender", -6.2133, 106.8995);
        krl("Jatinegara", -6.2150, 106.8700);
        krl("Matraman", -6.2121, 106.8603);
        krl("Sudirman", -6.2025, 106.8230);
        krl("Karet", -6.2007, 106.8168);
        krl("Tanah Abang", -6.1857, 106.8113);
        krl("Duri", -6.1500, 106.8003);
        krl("Angke", -6.1454, 106.8085);
        krl("Kampung Bandan", -6.1330, 106.8250);

        // KRL - Lintas Tangerang
        krl("Tangerang", -6.1767, 106.6330);
        krl("Tanah Tinggi", -6.1745, 106.6460);
        krl("Batu Ceper", -6.1710, 106.6610);
        krl("Poris", -6.1660, 106.6730);
        krl("Kalideres", -6.1560, 106.7040);
        krl("Rawa Buaya", -6.1535, 106.7185);
        krl("Bojong Indah", -6.1530, 106.7330);
        krl("Taman Kota", -6.1540, 106.7470);
        krl("Pesing", -6.1560, 106.7620);
        krl("Grogol", -6.1600, 106.7890);

        // KRL - Lintas Loop via Pasar Senen (Jatinegara - Kampung Bandan)
        krl("Pondok Jati", -6.2104, 106.8622);
        krl("Kramat", -6.1939, 106.8565);
        krl("Gang Sentiong", -6.1859, 106.8508);
        krl("Pasar Senen", -6.1742, 106.8445);
        krl("Kemayoran", -6.1618, 106.8414);
        krl("Rajawali", -6.1450, 106.8368);

        // KRL - Lintas Rangkasbitung
        krl("Palmerah", -6.2074, 106.7975);
        krl("Kebayoran", -6.2371, 106.7825);
        krl("Pondok Ranji", -6.2767, 106.7443);
        krl("Jurangmangu", -6.2891, 106.7294);
        krl("Sudimara", -6.2966, 106.7124);
        krl("Rawa Buntu", -6.3150, 106.6761);
        krl("Serpong", -6.3198, 106.6656);
        krl("Cisauk", -6.3247, 106.6409);
        krl("Cicayur", -6.3329, 106.6177);
        krl("Jatake", -6.3368, 106.5988);
        krl("Parung Panjang", -6.3444, 106.5694);
        krl("Cilejit", -6.3314, 106.5446);
        krl("Daru", -6.3274, 106.5173);
        krl("Tenjo", -6.3257, 106.4638);
        krl("Tigaraksa", -6.3289, 106.4404);
        krl("Cikoya", -6.3315, 106.4184);
        krl("Maja", -6.3324, 106.3958);
        krl("Citeras", -6.3267, 106.3228);
        krl("Rangkasbitung", -6.3519, 106.2514);

        // MRT Jakarta
        mrt("Lebak Bulus", -6.2891, 106.7745);
        mrt("Fatmawati", -6.2924, 106.7922);
        mrt("Cipete Raya", -6.2790, 106.7970);
        mrt("Haji Nawi", -6.2668, 106.7970);
        mrt("Blok A", -6.2550, 106.7977);
        mrt("Blok M", -6.2442, 106.7984);
        mrt("ASEAN", -6.2380, 106.7985);
        mrt("Senayan", -6.2275, 106.8020);
        mrt("Istora Mandiri", -6.2220, 106.8070);
        mrt("Bendungan Hilir", -6.2150, 106.8180);
        mrt("Setiabudi Astra", -6.2090, 106.8205);
        mrt("Dukuh Atas BNI", -6.2008, 106.8228);
        mrt("Bundaran HI", -6.1950, 106.8230);

        // LRT Jabodebek
        lrt("Dukuh Atas", -6.2020, 106.8225);
        lrt("Setiabudi", -6.2128, 106.8296);
        lrt("Rasuna Said", -6.2227, 106.8315);
        lrt("Kuningan", -6.2300, 106.8330);
        lrt("Pancoran", -6.2430, 106.8430);
        lrt("Cikoko", -6.2440, 106.8500);
        lrt("Ciliwung", -6.2432, 106.8560);
        lrt("Cawang", -6.2428, 106.8640);
        lrt("TMII", -6.2905, 106.8860);
        lrt("Kampung Rambutan", -6.3102, 106.8815);
        lrt("Ciracas", -6.3265, 106.8845);
        lrt("Harjamukti", -6.3830, 106.8995);
        lrt("Halim", -6.2480, 106.8880);
        lrt("Jati Bening Baru", -6.2630, 106.9370);
        lrt("Cikunir 1", -6.2540, 106.9610);
        lrt("Cikunir 2", -6.2530, 106.9680);
        lrt("Bekasi Barat", -6.2475, 106.9895);
        lrt("Jati Mulya", -6.2470, 107.0030);

        // LRT Jakarta
        lrt("Velodrome", -6.1943, 106.8886);
        lrt("Equestrian", -6.1830, 106.8940);
        lrt("Pulomas", -6.1730, 106.9022);
        lrt("Boulevard Selatan", -6.1650, 106.9037);
        lrt("Boulevard Utara", -6.1612, 106.9053);
        lrt("Pegangsaan Dua", -6.1573, 106.9070);
    }

    private static void krl(String nama, double lat, double lon) {
        SEMUA.add(new Stasiun(nama, "KRL", lat, lon));
    }

    private static void mrt(String nama, double lat, double lon) {
        SEMUA.add(new Stasiun(nama, "MRT", lat, lon));
    }

    private static void lrt(String nama, double lat, double lon) {
        SEMUA.add(new Stasiun(nama, "LRT", lat, lon));
    }

    public static ArrayList<Stasiun> semua() {
        return SEMUA;
    }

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