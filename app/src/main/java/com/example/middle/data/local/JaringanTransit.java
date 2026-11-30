package com.example.middle.data.local;

import java.util.ArrayList;

public class JaringanTransit {

    public static class Jalur {
        public final String nama;
        public final String tipe;
        public final String[] stasiun;

        Jalur(String nama, String tipe, String... stasiun) {
            this.nama = nama;
            this.tipe = tipe;
            this.stasiun = stasiun;
        }
    }

    // Urutan stasiun tiap jalur. Nama harus PERSIS sama dengan di DataStasiun.
    public static ArrayList<Jalur> semua() {
        ArrayList<Jalur> j = new ArrayList<>();

        j.add(new Jalur("KRL Bogor", "KRL",
                "Bogor", "Cilebut", "Bojong Gede", "Citayam", "Depok", "Depok Baru",
                "Pondok Cina", "Universitas Indonesia", "Universitas Pancasila",
                "Lenteng Agung", "Tanjung Barat", "Pasar Minggu", "Pasar Minggu Baru",
                "Duren Kalibata", "Cawang", "Tebet", "Manggarai", "Cikini", "Gondangdia",
                "Juanda", "Sawah Besar", "Mangga Besar", "Jayakarta", "Jakarta Kota"));

        j.add(new Jalur("KRL Cikarang", "KRL",
                "Cikarang", "Metland Telagamurni", "Cibitung", "Tambun", "Bekasi Timur",
                "Bekasi", "Kranji", "Cakung", "Klender Baru", "Buaran", "Klender",
                "Jatinegara", "Matraman", "Manggarai", "Sudirman", "Karet", "Tanah Abang",
                "Duri", "Angke", "Kampung Bandan"));

        j.add(new Jalur("KRL Loop Pasar Senen", "KRL",
                "Jatinegara", "Pondok Jati", "Kramat", "Gang Sentiong", "Pasar Senen",
                "Kemayoran", "Rajawali", "Kampung Bandan"));

        j.add(new Jalur("KRL Tangerang", "KRL",
                "Tangerang", "Tanah Tinggi", "Batu Ceper", "Poris", "Kalideres", "Rawa Buaya",
                "Bojong Indah", "Taman Kota", "Pesing", "Grogol", "Duri"));

        j.add(new Jalur("KRL Rangkasbitung", "KRL",
                "Tanah Abang", "Palmerah", "Kebayoran", "Pondok Ranji", "Jurangmangu",
                "Sudimara", "Rawa Buntu", "Serpong", "Cisauk", "Cicayur", "Jatake",
                "Parung Panjang", "Cilejit", "Daru", "Tenjo", "Tigaraksa", "Cikoya", "Maja",
                "Citeras", "Rangkasbitung"));

        j.add(new Jalur("MRT Jakarta", "MRT",
                "Lebak Bulus", "Fatmawati", "Cipete Raya", "Haji Nawi", "Blok A", "Blok M",
                "ASEAN", "Senayan", "Istora Mandiri", "Bendungan Hilir", "Setiabudi Astra",
                "Dukuh Atas BNI", "Bundaran HI"));

        j.add(new Jalur("LRT Cibubur", "LRT",
                "Dukuh Atas", "Setiabudi", "Rasuna Said", "Kuningan", "Pancoran", "Cikoko",
                "Ciliwung", "Cawang", "TMII", "Kampung Rambutan", "Ciracas", "Harjamukti"));

        j.add(new Jalur("LRT Bekasi", "LRT",
                "Dukuh Atas", "Setiabudi", "Rasuna Said", "Kuningan", "Pancoran", "Cikoko",
                "Ciliwung", "Cawang", "Halim", "Jati Bening Baru", "Cikunir 1", "Cikunir 2",
                "Bekasi Barat", "Jati Mulya"));

        j.add(new Jalur("LRT Jakarta", "LRT",
                "Velodrome", "Equestrian", "Pulomas", "Boulevard Selatan", "Boulevard Utara",
                "Pegangsaan Dua"));

        return j;
    }
}