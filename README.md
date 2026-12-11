# Middle

> **Ketemu di tengah, adil untuk semua.**

Middle adalah aplikasi Android untuk membantu 2–5 orang yang berangkat dari lokasi berbeda menemukan **tempat bertemu dengan waktu tempuh yang seimbang** menggunakan transportasi umum (KRL, MRT, dan LRT) di Jabodetabek.

Biasanya, saat teman-teman di kota besar ingin bertemu, satu pihak harus menempuh perjalanan jauh karena lokasi dipilih tanpa dihitung. Middle menghitungnya lebih dulu: setiap kandidat tempat diberi skor berdasarkan rata-rata waktu tempuh **dan** selisih waktu antar orang, sehingga hasilnya adil, bukan sekadar dekat.

> Proyek UAS Pemrograman Aplikasi Bergerak, Unika Atma Jaya 2026.
> Ide dasar terinspirasi dari fitur "Cari Tempat Bertemu" pada ModaHub. Nama, tampilan, dan data Middle dibuat sendiri oleh kelompok.

---

## Fitur

- **Akun pengguna**: registrasi dan login (SQLite lokal), sesi tersimpan, ubah profil dan kata sandi.
- **Analisis titik temu**: masukkan 2–5 orang beserta tipe transportasi (KRL/MRT/LRT) dan stasiun asal masing-masing, atau pilih titik dari peta. Atur juga tanggal dan jam bertemu.
- **3 saran tempat paling adil**: pilih jenis tempat (Kafe, Restoran, Mall, Taman), lalu aplikasi menampilkan tiga tempat dengan skor tertinggi.
- **Detail area**: rute dan rincian perjalanan tiap orang (jalan kaki, naik KRL/MRT/LRT, waktu tunggu, transit), serta daftar tempat sejenis di sekitar.
- **Peta interaktif**: tampilan titik asal, rute, dan hasil terakhir menggunakan Leaflet + OpenStreetMap.
- **Riwayat**: saran terbaik dan pencarian sebelumnya tersimpan otomatis.
- **Favorit dan Tersimpan**: tandai tempat favorit dan simpan hasil analisis.
- **Bagikan**: kirim hasil ke teman lewat menu share Android.
- **Pengaturan dan bantuan**: bunyi notifikasi hasil, halaman Tentang, dan video panduan.

## Cara Kerja Penilaian

Setiap tempat kandidat dihitung untuk semua orang, lalu diberi skor 0–100:

```
skor = 100 − 0,4 × rata-rata waktu tempuh − 0,6 × selisih waktu
```

- **Rata-rata waktu**: seberapa jauh perjalanan secara umum.
- **Selisih waktu**: waktu terlama dikurangi waktu tercepat. Diberi bobot lebih besar (0,6) agar tidak ada satu orang yang jauh lebih lama dari yang lain.
- Skor dibatasi 0–100, lalu tiga skor tertinggi ditampilkan.

### Alur pencarian

1. Menentukan titik pusat pencarian dari stasiun asal semua orang.
2. Mengambil tempat sungguhan di sekitar stasiun terdekat dari **OpenStreetMap (Overpass API)**. Jika gagal, aplikasi memakai data contoh bawaan.
3. Menghitung rute transportasi umum tiap orang ke tiap tempat dengan **algoritma Dijkstra** (satu kali per orang, dipakai untuk semua tempat).
4. Memberi skor dan mengurutkan kandidat.

### Model waktu tempuh

Jaringan transportasi dimodelkan sebagai graf dengan simpul stasiun dan simpul per jalur. Waktu antar stasiun dihitung dari jarak garis lurus (Haversine) dikalikan faktor rel, dibagi kecepatan rata-rata (KRL 35 km/jam, MRT/LRT 32 km/jam), ditambah waktu berhenti dan waktu tunggu. Jalan kaki diasumsikan 5 km/jam dengan faktor jalan 1,3.

> **Batasan:** semua waktu tempuh adalah **estimasi** berdasarkan perkiraan kecepatan dan jarak, bukan jadwal asli KRL, MRT, atau LRT.

## Cakupan Jaringan

Data stasiun dan jalur disusun langsung di dalam aplikasi (±115 stasiun):

| Moda | Jalur |
| --- | --- |
| KRL | Bogor, Cikarang, Loop Pasar Senen, Tangerang, Rangkasbitung |
| MRT | MRT Jakarta (Lebak Bulus – Bundaran HI) |
| LRT | LRT Cibubur, LRT Bekasi, LRT Jakarta |

## Teknologi

| Komponen | Keterangan |
| --- | --- |
| Bahasa | Java 11 |
| Platform | Android (minSdk 24, targetSdk/compileSdk 36) |
| Build | Gradle (Kotlin DSL), Android Gradle Plugin 9.5.3, Gradle 9.6.0 |
| UI | AndroidX AppCompat, Material Components, ConstraintLayout |
| Penyimpanan lokal | SQLite (`SQLiteOpenHelper`) dan SharedPreferences |
| Peta | Leaflet 1.9.4 dalam WebView, tile OpenStreetMap |
| Data tempat | OpenStreetMap lewat Overpass API (dengan beberapa server cadangan) |
| Algoritma | Dijkstra, Haversine |

## Struktur Proyek

```
Middle/
├── app/src/main/
│   ├── java/com/example/middle/
│   │   ├── model/          # Orang, Kandidat, RuteOrang, Langkah
│   │   ├── util/           # HitungSkor, RouterTransit, CariTempatOsm, Sesi, dll.
│   │   ├── data/local/     # Repository SQLite, DataStasiun, JaringanTransit, DataTempat
│   │   └── ui/
│   │       ├── auth/       # Splash, Login, Register
│   │       ├── main/       # MainActivity + fragment Analisis, Peta, Riwayat, Profil
│   │       ├── hasil/      # HasilActivity, DetailAreaActivity
│   │       └── profil/     # Favorit, Tersimpan, Pencarian, Pengaturan, Bantuan, Tentang
│   ├── assets/             # peta_titik.html, peta_rute.html, peta_terakhir.html (Leaflet)
│   └── res/                # layout, drawable, menu, nilai tema
├── build.gradle.kts
└── settings.gradle.kts
```

## Cara Menjalankan

### Prasyarat

- Android Studio versi terbaru (mendukung AGP 9.x)
- JDK 11 atau lebih baru
- Emulator atau perangkat Android dengan API 24+
- **Koneksi internet** (untuk tile peta, Leaflet, dan Overpass API)

### Langkah

```bash
# 1. Clone repository
git clone https://github.com/roroanya/Middle.git
cd Middle

# 2. Buka folder di Android Studio, tunggu Gradle sync selesai

# 3. Jalankan ke emulator/perangkat (Run ▶), atau via terminal:
./gradlew installDebug
```

Untuk membuat APK debug:

```bash
./gradlew assembleDebug
# hasil: app/build/outputs/apk/debug/app-debug.apk
```


## Cara Memakai

1. Buka aplikasi, lalu **daftar** atau **masuk**.
2. Di tab **Analisis**, pilih tanggal dan jam bertemu.
3. Tambahkan 2–5 orang: isi nama, tipe transportasi, dan stasiun asal (cari stasiun atau ketuk titik di peta).
4. Tekan **Cari Tempat Bertemu**, lalu tunggu proses pencarian selesai.
5. Pilih jenis tempat dan lihat **3 saran paling adil**.
6. Buka detail untuk melihat rute tiap orang, lalu **simpan**, **favoritkan**, atau **bagikan**.

## Keterbatasan

- Waktu tempuh berupa perkiraan, tidak memakai jadwal resmi.
- Cakupan terbatas pada jaringan KRL, MRT, dan LRT yang sudah tercatat di aplikasi (wilayah Jabodetabek).
- Daftar tempat bergantung pada ketersediaan Overpass API dan kelengkapan data OpenStreetMap. Jika gagal, aplikasi memakai data contoh.
- Akun disimpan secara lokal di perangkat, belum ada sinkronisasi server.

## Tim Penyusun

| Nama | NIM |
| --- | --- |
| Anastasya Geovani Manurung | 202404560037 |
| Linda Wati Purba | 202404560033 |
| Oda Kartika Nuring Tyasanti | 202404560028 |
| Raden Roro Anindya Anggito Putri | 202404560036 |
| Shandy Hatandi | 202404560004 |

UAS Pemrograman Aplikasi Bergerak · Unika Atma Jaya 2026

## Atribusi

- Peta dan data tempat © [OpenStreetMap](https://www.openstreetmap.org/copyright) contributors
- Peta ditampilkan dengan [Leaflet](https://leafletjs.com/)
- Terinspirasi dari fitur "Cari Tempat Bertemu" pada ModaHub