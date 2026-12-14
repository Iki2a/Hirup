# Hirup

**Cari jam paling sehat untuk olahraga di luar.**

Hirup adalah aplikasi Android yang menerjemahkan data kualitas udara (AQI, PM2.5), suhu terasa, kelembapan, curah hujan, dan indeks UV dari Open-Meteo menjadi **Skor Olahraga 0–100** per jam yang langsung bisa dipakai untuk menentukan jam terbaik untuk jalan santai, jogging, atau bersepeda.

---

## Preview Aplikasi

| Beranda | Per Jam | Riwayat | Profil |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/beranda.png" alt="Beranda" width="200" /> | <img src="docs/screenshots/per_jam.png" alt="Skor per jam" width="200" /> | <img src="docs/screenshots/riwayat.png" alt="Riwayat" width="200" /> | <img src="docs/screenshots/profil.png" alt="Profil" width="200" /> |

---

## Fitur Utama

- **Onboarding 3 Langkah** — Input nama panggilan (dengan validasi), pilihan aktivitas utama (`Jalan`, `Jogging`, `Sepeda`), pengaturan Mode Sensitif, dan rentang jam aktif harian. Permintaan izin lokasi & notifikasi berjalan otomatis setelah onboarding selesai.
- **Beranda** — Kartu skor **real-time 24 jam (`00.00–23.59`)** dengan jam langsung (`Skor sekarang | ic_clock HH.mm`) dan mini bar chart fokus di jam produktif/aktif, sapaan dinamis ringkas yang menyesuaikan waktu & skor, rekomendasi jam terbaik yang belum lewat (otomatis mengarah ke **Besok** saat jam aktif hari ini selesai), daftar vertikal **Alternatif waktu** per sesi (**Pagi · Siang · Sore · Malam**), kartu **Hint kontekstual** yang berubah otomatis sesuai kondisi udara/cuaca, **Pull-to-Refresh**, serta deteksi GPS otomatis.
- **Skor Per Jam** — Grafik bar interaktif per jam dengan garis batas *Oke* (`60`), **custom glass dropdown** interval (`1–3 jam`) dengan highlight rentang batang multi-jam dan skor rata-rata, rincian sub-skor **Udara (AQI & PM2.5)**, **Suhu & Kelembapan**, **Hujan**, dan **Indeks UV**, **Pull-to-Refresh**, serta pengingat yang mengikuti jam pilihan user.
- **Pengingat Aktif & Pusat Notifikasi** — Slide-to-confirm *"Ingatkan saya jam..."* otomatis menghilang mulus dari **Beranda** dan **Per jam** begitu aktif (tersimpan persisten dan auto-expire setelah waktunya lewat), dan dapat dibatalkan kapan saja lewat ikon lonceng **Notifikasi** atau **Profil → Preferensi**. Pusat notifikasi juga mendukung **Tandai semua dibaca**, tap per item untuk menandai dibaca, serta tombol **Clear (tong sampah)** khusus notifikasi yang sudah dibaca.
- **Pencarian Lokasi Hybrid (POI + Area)** — Mendukung pencarian tempat spesifik (kampus, stadion, taman, landmark seperti *BINUS University*, *GBK*, *Monas*) maupun kota/kecamatan lewat kombinasi **Photon (OpenStreetMap POI)**, **Android Geocoder**, dan **Open-Meteo Geocoding** lengkap dengan debounce & bias koordinat lokasi saat ini.
- **Riwayat Sesi** — Pelacakan sesi olahraga dengan **custom glass dropdown** filter periode (`Minggu ini`, `Bulan ini`, `Semua`), persentase terhadap jam terbaik di hari tersebut, streak jam sehat, perbandingan grafik mingguan, serta pencatatan, **edit**, dan hapus sesi lewat draggable bottom sheet.
- **Profil & Preferensi** — Pengaturan aktivitas utama, Mode Sensitif, **Mode Iklim Tropis** (opsional, default nonaktif — kalibrasi kurva suhu nyaman Indonesia & saran latihan *indoor* saat skor seharian `< 60` tanpa melonggarkan standar polusi AQI/PM2.5), jam aktif, filter jam terang, pengingat aktif, ringkasan pagi & peringatan udara buruk, serta manajemen lokasi tersimpan.
- **Offline-First Cache** — Seluruh prakiraan, preferensi, lokasi, dan sesi disimpan lokal di Room SQLite. Jika salah satu endpoint gagal sementara, cache data asli tetap dipertahankan tanpa menimpa data dengan nilai palsu.

---

## Formula Skor Hirup (0–100)

| Faktor | Mode Normal | Mode Sensitif |
| --- | :---: | :---: |
| Kualitas Udara (US AQI & PM2.5) | 35% | 50% |
| Kenyamanan Panas (Suhu Terasa & Kelembapan) | 30% | 25% |
| Risiko Hujan (Peluang & Curah Hujan) | 20% | 15% |
| Paparan UV | 15% | 10% |

- **80–100 (`Sangat enak`)** — Udara bersih & cuaca nyaman untuk olahraga luar ruang.
- **60–79 (`Oke`)** — Masih aman untuk olahraga dengan perhatian hidrasi.
- **0–59 (`Kurang`)** — Polusi, panas, hujan, atau UV tinggi; sebaiknya geser jam.
- Aktivitas **Jogging** dan **Sepeda** menerapkan penalti panas lebih ketat dibanding **Jalan**.

---

## Arsitektur & Tech Stack

Proyek ini memisahkan layer UI dan layer logic/data secara tegas:

- **UI Layer (Kotlin):** Jetpack Compose (Material 3), Poppins Typography, Glassmorphism design system dengan skala density adaptif (`0.82f`), adaptive launcher icon & splash screen kustom Hirup, custom glass dropdown (`HirupGlassDropdown`), `PullToRefreshBox`, draggable bottom sheets, slide-to-confirm pill, dan pre-warmed instant tab switching.
- **Logic, Data & Background Layer (Java 17):**
  - **Scoring Engine:** `SportScoreCalculator.java` (termasuk pencarian jam terbaik mendatang, rentang multi-jam, dan alternatif sesi Pagi/Siang/Sore/Malam)
  - **Persistence:** Room SQLite (`2.6.1`) — `user_preferences`, `saved_locations`, `hourly_forecasts`, `workout_sessions`, `app_notifications` + `ActiveReminderStore` (`SharedPreferences`)
  - **Networking:** Retrofit `2.11.0` + OkHttp `4.12.0` ke Open-Meteo (Air Quality, Weather Forecast, Geocoding) & Photon Komoot POI API (tanpa API key)
  - **Location:** Google Play Services `FusedLocationProviderClient` + Android `Geocoder` + Photon POI search + BigDataCloud HTTP reverse-geocoding fallback
  - **Background & Notifications:** WorkManager `2.10.0` (`MorningSummaryWorker`, `BestHourReminderWorker` + pembatalan pengingat aktif)
  - **State Management:** `AndroidViewModel` + `MediatorLiveData<HirupUiState>`

---

## Struktur Proyek

```text
Hirup/
├── PRD.md
├── build.gradle.kts
├── settings.gradle.kts
└── app/src/
    ├── main/
    │   ├── java/com/hirup/app/
    │   │   ├── data/
    │   │   │   ├── local/        # Room Database, Entities, DAOs, ActiveReminderStore (Java)
    │   │   │   ├── remote/       # Open-Meteo & Photon POI Retrofit Services & DTOs (Java)
    │   │   │   └── repository/   # HirupRepository & caching logic (Java)
    │   │   ├── domain/           # SportScoreCalculator & UI/Domain models (Java)
    │   │   ├── location/         # LocationHelper GPS & reverse geocoding (Java)
    │   │   ├── notification/     # Notification channels & helper (Java)
    │   │   ├── worker/           # WorkManager schedulers & workers (Java)
    │   │   ├── viewmodel/        # HirupViewModel (Java)
    │   │   └── ui/
    │   │       ├── theme/        # Color tokens, Poppins typography, Theme (Kotlin)
    │   │       ├── components/   # GlassCard, ScoreRing, FloatingNav, PillAction (Kotlin)
    │   │       ├── screens/      # Onboarding, Home, Hourly, History, Profile, BottomSheets (Kotlin)
    │   │       └── HirupApp.kt   # Root app & instant tab container (Kotlin)
    │   └── res/                  # Vector drawables, Poppins TTF fonts, XML resources
    └── test/
        └── java/com/hirup/app/domain/SportScoreCalculatorTest.java
```

---

## Cara Menjalankan & Build

### Prasyarat
- **Android Studio** (Ladybug atau lebih baru) dengan **JDK 17**
- **Android SDK 35** (`minSdk = 26`, `targetSdk = 35`)
- **Gradle 8.11.1**

### Lewat Android Studio
1. Clone repository ini:
   ```bash
   git clone https://github.com/Iki2a/Hirup.git
   ```
2. Buka folder `Hirup` di Android Studio, tunggu Gradle Sync selesai.
3. Pilih emulator atau perangkat Android (API 26+), lalu klik **Run**.

### Lewat Command Line (Gradle)
```bash
# Jalankan unit test scoring engine
gradle testDebugUnitTest

# Build Debug APK
gradle assembleDebug
```
APK hasil build akan tersedia di `app/build/outputs/apk/debug/app-debug.apk`.

> **Catatan Emulator:** Secara default, GPS Android Emulator berada di Mountain View, California. Ubah lokasi lewat **Extended Controls (`...`) → Location** atau via ADB (`adb emu geo fix <lon> <lat>`) untuk menguji kualitas udara di kota pilihanmu.

---

## Sumber Data

- [Open-Meteo Air Quality API](https://open-meteo.com/en/docs/air-quality-api) (`us_aqi`, `pm2_5`, `uv_index`)
- [Open-Meteo Weather Forecast API](https://open-meteo.com/en/docs) (`apparent_temperature`, `relative_humidity_2m`, `precipitation_probability`, `precipitation`)
- [Open-Meteo Geocoding API](https://open-meteo.com/en/docs/geocoding-api) (pencarian kota & area)
- [Photon by Komoot](https://photon.komoot.io/) (OpenStreetMap POI search — kampus, stadion, taman, landmark)
- [BigDataCloud Reverse Geocoding API](https://www.bigdatacloud.com/free-api/free-reverse-geocode-to-city-api) (fallback reverse geocoding GPS)
