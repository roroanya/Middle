package com.example.middle.data.local;

import java.util.ArrayList;

public class DataTempat {

    public static class Tempat {
        public final String nama;
        public final String area;
        public final String tipe;
        public final double lat;
        public final double lon;

        Tempat(String nama, String area, String tipe, double lat, double lon) {
            this.nama = nama;
            this.area = area;
            this.tipe = tipe;
            this.lat = lat;
            this.lon = lon;
        }
    }

    public static Tempat buat(String nama, String area, String tipe, double lat, double lon) {
        return new Tempat(nama, area, tipe, lat, lon);
    }

    public static ArrayList<Tempat> semua() {
        ArrayList<Tempat> d = new ArrayList<>();

        d.add(new Tempat("Kafe Senja", "Tebet", "Kafe", -6.2265, 106.8560));
        d.add(new Tempat("Kopi Titik", "Pancoran", "Kafe", -6.2435, 106.8430));
        d.add(new Tempat("Kafe Rindang", "Cawang", "Kafe", -6.2430, 106.8700));
        d.add(new Tempat("Kopi Lawas", "Manggarai", "Kafe", -6.2100, 106.8510));
        d.add(new Tempat("Kopi Pagi", "Serpong", "Kafe", -6.3000, 106.6650));
        d.add(new Tempat("Kafe Teduh", "Depok", "Kafe", -6.3900, 106.8200));

        d.add(new Tempat("Warung Nusantara", "Tebet", "Restoran", -6.2300, 106.8540));
        d.add(new Tempat("Dapur Kita", "Cawang", "Restoran", -6.2440, 106.8690));
        d.add(new Tempat("Rumah Makan Sederhana", "Manggarai", "Restoran", -6.2090, 106.8490));
        d.add(new Tempat("Sate Pak Haji", "Pancoran", "Restoran", -6.2450, 106.8420));
        d.add(new Tempat("Bakmi Gang", "Sudirman", "Restoran", -6.2050, 106.8230));
        d.add(new Tempat("Nasi Bakar", "Bintaro", "Restoran", -6.2780, 106.7140));

        d.add(new Tempat("Kota Kasablanka", "Tebet", "Mall", -6.2241, 106.8419));
        d.add(new Tempat("Gandaria City", "Kebayoran Lama", "Mall", -6.2441, 106.7836));
        d.add(new Tempat("Plaza Indonesia", "Menteng", "Mall", -6.1930, 106.8219));
        d.add(new Tempat("Pejaten Village", "Pasar Minggu", "Mall", -6.2650, 106.8320));
        d.add(new Tempat("Kalibata City Square", "Kalibata", "Mall", -6.2565, 106.8500));
        d.add(new Tempat("Margo City", "Depok", "Mall", -6.3730, 106.8330));

        d.add(new Tempat("Taman Suropati", "Menteng", "Taman", -6.1990, 106.8330));
        d.add(new Tempat("Tebet Eco Park", "Tebet", "Taman", -6.2330, 106.8530));
        d.add(new Tempat("Taman Langsat", "Kebayoran Baru", "Taman", -6.2430, 106.7990));
        d.add(new Tempat("Taman Menteng", "Menteng", "Taman", -6.1960, 106.8340));
        d.add(new Tempat("Ragunan", "Pasar Minggu", "Taman", -6.3125, 106.8203));

        return d;
    }
}