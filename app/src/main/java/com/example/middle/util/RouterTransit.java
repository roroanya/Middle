package com.example.middle.util;

import android.util.Log;

import com.example.middle.data.local.DataStasiun;
import com.example.middle.data.local.JaringanTransit;
import com.example.middle.model.Langkah;
import com.example.middle.model.RuteOrang;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.PriorityQueue;

// Mencari rute tercepat di jaringan KRL, MRT, dan LRT (algoritma Dijkstra).
// Semua waktu adalah ESTIMASI, bukan jadwal asli.
public class RouterTransit {

    private static final double FAKTOR_JALAN = 1.3;
    private static final double KECEPATAN_JALAN_KMJ = 5.0;
    private static final double JARAK_JALAN_ANTAR_STASIUN_KM = 0.7;
    private static final double FAKTOR_REL = 1.15;
    private static final double MENIT_BERHENTI = 1.0;

    private static class Sisi {
        final int ke;
        final double biaya;

        Sisi(int ke, double biaya) {
            this.ke = ke;
            this.biaya = biaya;
        }
    }

    // Hasil Dijkstra dari satu stasiun asal
    public static class Hasil {
        private final double[] jarak;
        private final int[] induk;

        Hasil(double[] jarak, int[] induk) {
            this.jarak = jarak;
            this.induk = induk;
        }
    }

    private final ArrayList<DataStasiun.Stasiun> stasiun = new ArrayList<>();
    private final HashMap<String, Integer> indeks = new HashMap<>();
    private final ArrayList<ArrayList<Sisi>> sisi = new ArrayList<>();
    private final ArrayList<Integer> stasiunNode = new ArrayList<>();
    private final ArrayList<Integer> jalurNode = new ArrayList<>();   // -1 = simpul stasiun
    private final ArrayList<JaringanTransit.Jalur> daftarJalur;

    public RouterTransit() {
        stasiun.addAll(DataStasiun.semua());
        for (int i = 0; i < stasiun.size(); i++) {
            indeks.put(kunci(stasiun.get(i).tipe, stasiun.get(i).nama), i);
            tambahNode(i, -1);   // simpul stasiun: nomornya sama dengan indeks stasiun
        }

        daftarJalur = JaringanTransit.semua();
        for (int j = 0; j < daftarJalur.size(); j++) {
            JaringanTransit.Jalur jl = daftarJalur.get(j);
            int nodeSebelumnya = -1;
            int stasiunSebelumnya = -1;
            for (String nama : jl.stasiun) {
                Integer s = indeks.get(kunci(jl.tipe, nama));
                if (s == null) {
                    Log.w("RouterTransit", "Stasiun tidak ada di DataStasiun: " + jl.tipe + " " + nama);
                    continue;
                }
                int node = tambahNode(s, j);
                sambung(s, node, tunggu(jl.tipe));   // naik kendaraan: menunggu setengah selang
                sambung(node, s, 0);                  // turun
                if (nodeSebelumnya >= 0) {
                    DataStasiun.Stasiun a = stasiun.get(stasiunSebelumnya);
                    DataStasiun.Stasiun b = stasiun.get(s);
                    double km = HitungSkor.jarakKm(a.lat, a.lon, b.lat, b.lon);
                    double menit = km * FAKTOR_REL / kecepatan(jl.tipe) * 60 + MENIT_BERHENTI;
                    sambung(nodeSebelumnya, node, menit);
                    sambung(node, nodeSebelumnya, menit);
                }
                nodeSebelumnya = node;
                stasiunSebelumnya = s;
            }
        }

        // Jalan kaki antar stasiun yang berdekatan (juga untuk pindah antar moda)
        for (int s = 0; s < stasiun.size(); s++) {
            for (int t = s + 1; t < stasiun.size(); t++) {
                DataStasiun.Stasiun a = stasiun.get(s);
                DataStasiun.Stasiun b = stasiun.get(t);
                double km = HitungSkor.jarakKm(a.lat, a.lon, b.lat, b.lon);
                if (km <= JARAK_JALAN_ANTAR_STASIUN_KM) {
                    sambung(s, t, menitJalan(km));
                    sambung(t, s, menitJalan(km));
                }
            }
        }
    }

    public int cariIndeks(String tipe, String nama) {
        Integer s = indeks.get(kunci(tipe, nama));
        return s == null ? -1 : s;
    }

    // Dijkstra dari satu stasiun asal ke semua simpul
    public Hasil dari(int stasiunAsal) {
        int v = sisi.size();
        double[] jarak = new double[v];
        int[] induk = new int[v];
        Arrays.fill(jarak, Double.MAX_VALUE);
        Arrays.fill(induk, -1);
        jarak[stasiunAsal] = 0;

        PriorityQueue<double[]> antrean = new PriorityQueue<>((x, y) -> Double.compare(x[0], y[0]));
        antrean.add(new double[]{0, stasiunAsal});
        while (!antrean.isEmpty()) {
            double[] t = antrean.poll();
            int u = (int) t[1];
            if (t[0] > jarak[u]) continue;
            for (Sisi e : sisi.get(u)) {
                double baru = jarak[u] + e.biaya;
                if (baru < jarak[e.ke]) {
                    jarak[e.ke] = baru;
                    induk[e.ke] = u;
                    antrean.add(new double[]{baru, e.ke});
                }
            }
        }
        return new Hasil(jarak, induk);
    }

    // Rute terbaik dari stasiun asal ke sebuah tempat (turun di stasiun terbaik, lalu jalan kaki)
    public RuteOrang rute(Hasil h, double latT, double lonT, String namaT) {
        int terbaik = -1;
        double biayaTerbaik = Double.MAX_VALUE;
        for (int s = 0; s < stasiun.size(); s++) {
            if (h.jarak[s] == Double.MAX_VALUE) continue;
            DataStasiun.Stasiun st = stasiun.get(s);
            double total = h.jarak[s] + menitJalan(HitungSkor.jarakKm(st.lat, st.lon, latT, lonT));
            if (total < biayaTerbaik) {
                biayaTerbaik = total;
                terbaik = s;
            }
        }

        ArrayList<Integer> p = new ArrayList<>();
        for (int n = terbaik; n != -1; n = h.induk[n]) {
            p.add(n);
        }
        Collections.reverse(p);

        ArrayList<Langkah> langkah = new ArrayList<>();
        int i = 0;
        while (i < p.size() - 1) {
            int a = p.get(i);
            int b = p.get(i + 1);
            if (stasiunSaja(a) && stasiunSaja(b)) {
                // jalan kaki antar stasiun
                ArrayList<double[]> titik = new ArrayList<>();
                titik.add(koordinat(a));
                String dari = nama(a);
                double menit = 0;
                while (i < p.size() - 1 && stasiunSaja(p.get(i)) && stasiunSaja(p.get(i + 1))) {
                    menit += h.jarak[p.get(i + 1)] - h.jarak[p.get(i)];
                    titik.add(koordinat(p.get(i + 1)));
                    i++;
                }
                langkah.add(buat("JALAN", "Jalan kaki", dari, nama(p.get(i)), menit, 0, titik));
            } else if (stasiunSaja(a)) {
                // naik kendaraan sampai turun
                JaringanTransit.Jalur jalur = daftarJalur.get(jalurNode.get(b));
                double tunggu = h.jarak[b] - h.jarak[a];
                ArrayList<double[]> titik = new ArrayList<>();
                titik.add(koordinat(b));
                String dari = nama(b);
                i++;
                double menit = 0;
                while (i < p.size() - 1 && !stasiunSaja(p.get(i + 1))) {
                    menit += h.jarak[p.get(i + 1)] - h.jarak[p.get(i)];
                    titik.add(koordinat(p.get(i + 1)));
                    i++;
                }
                langkah.add(buat(jalur.tipe, jalur.nama, dari, nama(p.get(i)), menit, tunggu, titik));
                i++;   // lompat ke simpul stasiun tempat turun
            } else {
                i++;
            }
        }

        // jalan kaki dari stasiun terakhir ke tempat tujuan
        DataStasiun.Stasiun akhir = stasiun.get(terbaik);
        double menitAkhir = menitJalan(HitungSkor.jarakKm(akhir.lat, akhir.lon, latT, lonT));
        Langkah terakhir = langkah.isEmpty() ? null : langkah.get(langkah.size() - 1);
        if (terakhir != null && terakhir.jenis.equals("JALAN")) {
            terakhir.menit += (int) Math.round(menitAkhir);
            terakhir.ke = namaT;
            double[][] baru = Arrays.copyOf(terakhir.titik, terakhir.titik.length + 1);
            baru[baru.length - 1] = new double[]{latT, lonT};
            terakhir.titik = baru;
        } else {
            ArrayList<double[]> titik = new ArrayList<>();
            titik.add(new double[]{akhir.lat, akhir.lon});
            titik.add(new double[]{latT, lonT});
            langkah.add(buat("JALAN", "Jalan kaki", akhir.nama, namaT, menitAkhir, 0, titik));
        }

        RuteOrang hasil = new RuteOrang();
        hasil.total = (int) Math.max(1L, Math.round(biayaTerbaik));
        hasil.langkah = langkah;
        return hasil;
    }

    // ---- bantu ----

    private int tambahNode(int stasiunIdx, int jalurIdx) {
        stasiunNode.add(stasiunIdx);
        jalurNode.add(jalurIdx);
        sisi.add(new ArrayList<>());
        return sisi.size() - 1;
    }

    private void sambung(int dari, int ke, double biaya) {
        sisi.get(dari).add(new Sisi(ke, biaya));
    }

    private boolean stasiunSaja(int node) {
        return jalurNode.get(node) < 0;
    }

    private double[] koordinat(int node) {
        DataStasiun.Stasiun s = stasiun.get(stasiunNode.get(node));
        return new double[]{s.lat, s.lon};
    }

    private String nama(int node) {
        return stasiun.get(stasiunNode.get(node)).nama;
    }

    private Langkah buat(String jenis, String lintas, String dari, String ke, double menit,
                         double tunggu, ArrayList<double[]> titik) {
        Langkah l = new Langkah();
        l.jenis = jenis;
        l.lintas = lintas;
        l.dari = dari;
        l.ke = ke;
        l.menit = (int) Math.max(1L, Math.round(menit));
        l.tunggu = (int) Math.round(tunggu);
        l.titik = titik.toArray(new double[0][]);
        return l;
    }

    private static String kunci(String tipe, String nama) {
        return tipe + "|" + nama.toLowerCase();
    }

    private static double menitJalan(double km) {
        return km * FAKTOR_JALAN / KECEPATAN_JALAN_KMJ * 60;
    }

    // Selang antar kereta (menit), dibagi dua untuk rata-rata menunggu
    private static double tunggu(String tipe) {
        switch (tipe) {
            case "MRT":
                return 3;
            default:
                return 5;
        }
    }

    // Kecepatan rata-rata antar stasiun (km/jam)
    private static double kecepatan(String tipe) {
        return tipe.equals("KRL") ? 35 : 32;
    }
}