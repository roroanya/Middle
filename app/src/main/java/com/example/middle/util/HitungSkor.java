package com.example.middle.util;

import com.example.middle.data.local.DataTempat;
import com.example.middle.model.Kandidat;
import com.example.middle.model.Orang;
import com.example.middle.model.RuteOrang;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HitungSkor {

    public static ArrayList<Kandidat> hitung(List<Orang> orang, List<DataTempat.Tempat> tempat) {
        RouterTransit router = new RouterTransit();

        // Satu kali Dijkstra per orang, dipakai untuk semua tempat
        RouterTransit.Hasil[] hasilOrang = new RouterTransit.Hasil[orang.size()];
        for (int i = 0; i < orang.size(); i++) {
            Orang o = orang.get(i);
            int asal = router.cariIndeks(o.tipe, o.namaTempat);
            if (asal < 0) {
                throw new IllegalStateException("Stasiun asal tidak ditemukan: " + o.namaTempat);
            }
            hasilOrang[i] = router.dari(asal);
        }

        ArrayList<Kandidat> hasil = new ArrayList<>();
        for (DataTempat.Tempat t : tempat) {
            Kandidat k = new Kandidat();
            k.nama = t.nama;
            k.area = t.area;
            k.tipe = t.tipe;
            k.lat = t.lat;
            k.lon = t.lon;
            k.menit = new int[orang.size()];
            k.rute = new RuteOrang[orang.size()];

            int min = Integer.MAX_VALUE;
            int maks = 0;
            int total = 0;
            for (int i = 0; i < orang.size(); i++) {
                RuteOrang r = router.rute(hasilOrang[i], t.lat, t.lon, t.nama);
                k.rute[i] = r;
                k.menit[i] = r.total;
                min = Math.min(min, r.total);
                maks = Math.max(maks, r.total);
                total += r.total;
            }

            k.rata = (double) total / orang.size();
            k.selisih = maks - min;
            // skor = 100 - 0,4 x rata-rata - 0,6 x selisih (batas 0 sampai 100)
            double skor = 100 - 0.4 * k.rata - 0.6 * k.selisih;
            k.skor = (int) Math.round(Math.max(0, Math.min(100, skor)));
            hasil.add(k);
        }

        Collections.sort(hasil, (a, b) -> Integer.compare(b.skor, a.skor));
        return hasil;
    }

    // Jarak garis lurus (Haversine) dalam km
    public static double jarakKm(double lat1, double lon1, double lat2, double lon2) {
        double r = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return r * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}