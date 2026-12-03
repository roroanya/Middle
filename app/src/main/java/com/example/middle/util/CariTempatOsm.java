package com.example.middle.util;

import android.util.Log;

import com.example.middle.data.local.DataStasiun;
import com.example.middle.data.local.DataTempat;
import com.example.middle.model.Orang;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

// Mengambil tempat asli dari OpenStreetMap (Overpass API) di sekitar stasiun
// yang dekat dengan titik tengah semua orang. Kalau gagal, pakai data contoh.
public final class CariTempatOsm {

    public static class Hasil {
        public final ArrayList<DataTempat.Tempat> daftar;
        public final boolean dariOsm;
        public final String alasan;   // alasan gagal (kosong kalau berhasil)

        Hasil(ArrayList<DataTempat.Tempat> daftar, boolean dariOsm, String alasan) {
            this.daftar = daftar;
            this.dariOsm = dariOsm;
            this.alasan = alasan;
        }
    }

    private static final String TAG = "MiddleOsm";
    private static final String[] SERVER = {
            "https://overpass-api.de/api/interpreter",
            "https://overpass.private.coffee/api/interpreter",
            "https://maps.mail.ru/osm/tools/overpass/api/interpreter",
            "https://overpass.openstreetmap.fr/api/interpreter",
            "https://overpass.kumi.systems/api/interpreter"};
    private static final String[] JENIS = {"Kafe", "Restoran", "Mall", "Taman"};
    private static final String[] FILTER = {
            "[\"amenity\"=\"cafe\"]", "[\"amenity\"=\"restaurant\"]",
            "[\"shop\"=\"mall\"]", "[\"leisure\"=\"park\"]"};

    private static final int JUMLAH_PUSAT = 4;
    private static final double JARAK_ANTAR_PUSAT_KM = 1.5;
    private static final int RADIUS_M = 1000;
    private static final int BATAS_PER_JENIS = 20;
    private static final long BATAS_WAKTU_MS = 40000;

    private static String alasanTerakhir = "";

    private CariTempatOsm() {}

    public static Hasil cari(List<Orang> orang) {
        ArrayList<DataTempat.Tempat> hasil = null;
        String alasan = "";
        try {
            ArrayList<DataStasiun.Stasiun> pusat = pilihPusat(orang);
            hasil = ambilDariOverpass(pusat);
            if (hasil.isEmpty()) alasan = alasanTerakhir;
        } catch (Exception e) {
            hasil = null;
            alasan = e.getClass().getSimpleName() + ": " + e.getMessage();
            Log.e(TAG, "Overpass gagal", e);
        }
        if (hasil == null || hasil.isEmpty()) {
            if (alasan == null || alasan.isEmpty()) alasan = "Overpass mengembalikan 0 tempat";
            return new Hasil(DataTempat.semua(), false, alasan);
        }
        // Jenis yang hasilnya kurang dari 3 dilengkapi data contoh
        for (String tipe : JENIS) {
            int n = 0;
            for (DataTempat.Tempat t : hasil) if (t.tipe.equals(tipe)) n++;
            if (n < 3) {
                for (DataTempat.Tempat t : DataTempat.semua()) {
                    if (t.tipe.equals(tipe)) hasil.add(t);
                }
            }
        }
        return new Hasil(hasil, true, "");
    }

    // Stasiun terdekat dari titik tengah semua orang (saling berjauhan)
    private static ArrayList<DataStasiun.Stasiun> pilihPusat(List<Orang> orang) {
        double lat = 0, lon = 0;
        for (Orang o : orang) {
            lat += o.lat;
            lon += o.lon;
        }
        final double cLat = lat / orang.size();
        final double cLon = lon / orang.size();

        ArrayList<DataStasiun.Stasiun> urut = new ArrayList<>(DataStasiun.semua());
        Collections.sort(urut, (a, b) -> Double.compare(
                HitungSkor.jarakKm(cLat, cLon, a.lat, a.lon),
                HitungSkor.jarakKm(cLat, cLon, b.lat, b.lon)));

        ArrayList<DataStasiun.Stasiun> pilih = new ArrayList<>();
        for (DataStasiun.Stasiun s : urut) {
            if (pilih.size() >= JUMLAH_PUSAT) break;
            boolean berdekatan = false;
            for (DataStasiun.Stasiun p : pilih) {
                if (HitungSkor.jarakKm(p.lat, p.lon, s.lat, s.lon) < JARAK_ANTAR_PUSAT_KM) {
                    berdekatan = true;
                    break;
                }
            }
            if (!berdekatan) pilih.add(s);
        }
        return pilih;
    }

    // Satu request kecil per stasiun. Server yang gagal dilewati untuk stasiun berikutnya.
    private static ArrayList<DataTempat.Tempat> ambilDariOverpass(
            ArrayList<DataStasiun.Stasiun> pusat) throws Exception {
        ArrayList<DataTempat.Tempat> hasil = new ArrayList<>();
        HashSet<String> sudah = new HashSet<>();
        HashSet<String> mati = new HashSet<>();
        long batas = System.currentTimeMillis() + BATAS_WAKTU_MS;
        alasanTerakhir = "";

        for (DataStasiun.Stasiun s : pusat) {
            if (System.currentTimeMillis() > batas) {
                Log.w(TAG, "Batas waktu tercapai, memakai hasil yang sudah ada");
                break;
            }
            String json = ambilSatuStasiun(s, mati, batas);
            if (json != null) {
                urai(json, pusat, hasil, sudah);
            }
        }
        return hasil;
    }

    private static String ambilSatuStasiun(DataStasiun.Stasiun s, HashSet<String> mati,
                                           long batas) {
        StringBuilder q = new StringBuilder("[out:json][timeout:15];\n");
        for (String f : FILTER) {
            q.append(String.format(Locale.US,
                    "nw%s[\"name\"](around:%d,%.5f,%.5f);out center %d;\n",
                    f, RADIUS_M, s.lat, s.lon, BATAS_PER_JENIS));
        }

        for (String server : SERVER) {
            if (mati.contains(server)) continue;
            if (System.currentTimeMillis() > batas) return null;
            try {
                String balasan = panggil(server, q.toString()).trim();
                if (!balasan.startsWith("{")) {
                    throw new IOException("Server sibuk/error: " + ringkas(balasan));
                }
                return balasan;
            } catch (Exception e) {
                Log.w(TAG, server + " gagal: " + e.getMessage());
                alasanTerakhir = e.getMessage();
                mati.add(server);   // jangan dicoba lagi untuk stasiun lain
            }
        }
        return null;
    }

    private static void urai(String json, ArrayList<DataStasiun.Stasiun> pusat,
                             ArrayList<DataTempat.Tempat> hasil, HashSet<String> sudah) {
        try {
            JSONArray elemen = new JSONObject(json).getJSONArray("elements");
            for (int i = 0; i < elemen.length(); i++) {
                JSONObject e = elemen.getJSONObject(i);
                JSONObject tags = e.optJSONObject("tags");
                if (tags == null) continue;

                String nama = bersihkan(tags.optString("name", ""));
                String tipe = tentukanJenis(tags);
                if (nama.isEmpty() || tipe == null) continue;

                double lat, lon;
                if (e.has("lat") && e.has("lon")) {
                    lat = e.getDouble("lat");
                    lon = e.getDouble("lon");
                } else {
                    JSONObject c = e.optJSONObject("center");
                    if (c == null) continue;
                    lat = c.getDouble("lat");
                    lon = c.getDouble("lon");
                }

                String kunci = tipe + "|" + nama.toLowerCase(Locale.ROOT) + "|"
                        + Math.round(lat * 1000) + "|" + Math.round(lon * 1000);
                if (!sudah.add(kunci)) continue;

                String area = bersihkan(tags.optString("addr:suburb", ""));
                if (area.isEmpty()) area = bersihkan(stasiunTerdekat(pusat, lat, lon).nama);
                hasil.add(DataTempat.buat(nama, area, tipe, lat, lon));
            }
        } catch (Exception e) {
            Log.w(TAG, "Gagal membaca JSON: " + e.getMessage());
            alasanTerakhir = "JSON: " + e.getMessage();
        }
    }

    private static String panggil(String server, String query) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(server).openConnection();
        try {
            c.setConnectTimeout(5000);
            c.setReadTimeout(15000);
            c.setRequestMethod("POST");
            c.setDoOutput(true);
            c.setRequestProperty("User-Agent", "MiddleApp/1.0 (UAS Pemrograman Aplikasi Bergerak)");
            c.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
            byte[] isi = ("data=" + URLEncoder.encode(query, "UTF-8"))
                    .getBytes(StandardCharsets.UTF_8);
            try (OutputStream os = c.getOutputStream()) {
                os.write(isi);
            }
            if (c.getResponseCode() != 200) {
                throw new IOException("HTTP " + c.getResponseCode());
            }
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(c.getInputStream(), StandardCharsets.UTF_8))) {
                String baris;
                while ((baris = br.readLine()) != null) sb.append(baris);
            }
            return sb.toString();
        } finally {
            c.disconnect();
        }
    }

    private static String tentukanJenis(JSONObject tags) {
        String amenity = tags.optString("amenity", "");
        if (amenity.equals("cafe")) return "Kafe";
        if (amenity.equals("restaurant")) return "Restoran";
        if (tags.optString("shop", "").equals("mall")) return "Mall";
        if (tags.optString("leisure", "").equals("park")) return "Taman";
        return null;
    }

    private static DataStasiun.Stasiun stasiunTerdekat(
            ArrayList<DataStasiun.Stasiun> pusat, double lat, double lon) {
        DataStasiun.Stasiun terbaik = pusat.get(0);
        double jarakTerbaik = Double.MAX_VALUE;
        for (DataStasiun.Stasiun s : pusat) {
            double j = HitungSkor.jarakKm(lat, lon, s.lat, s.lon);
            if (j < jarakTerbaik) {
                jarakTerbaik = j;
                terbaik = s;
            }
        }
        return terbaik;
    }

    // Ambil teks pendek dari halaman error supaya pesannya terbaca
    private static String ringkas(String s) {
        String teks = s.replaceAll("<[^>]+>", " ").replaceAll("\\s+", " ").trim();
        return teks.length() > 160 ? teks.substring(0, 160) : teks;
    }

    // Nama dari OSM bisa berisi tanda kutip yang merusak JSON/JavaScript di peta
    private static String bersihkan(String s) {
        return s.replace('\'', '\u2019').replace('"', '\u201D')
                .replace("\\", "").replace("\n", " ").replace("\r", " ").trim();
    }
}