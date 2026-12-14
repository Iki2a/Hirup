# Hirup

**Cari jam paling sehat untuk olahraga di luar.**

Hirup adalah aplikasi Android yang menerjemahkan data kualitas udara (AQI, PM2.5), suhu terasa, kelembapan, curah hujan, dan indeks UV dari Open-Meteo menjadi **Skor Olahraga 0–100** per jam yang langsung bisa dipakai untuk menentukan jam terbaik untuk jalan santai, jogging, atau bersepeda.

---

## Fitur Utama

- **Onboarding 3 Langkah** — Input nama panggilan (dengan validasi), pilihan aktivitas utama (`Jalan`, `Jogging`, `Sepeda`), pengaturan Mode Sensitif, dan rentang jam aktif harian. Permintaan izin lokasi & notifikasi berjalan otomatis setelah onboarding selesai.
- **Beranda** — Kartu skor saat ini lengkap dengan grafik mini per jam, rekomendasi jam terbaik untuk **Hari ini** dan **Besok**, ringkasan kondisi cuaca/udara, slide-to-confirm pengingat jadwal, serta deteksi GPS otomatis (dengan status pengingat jika lokasi/GPS mati).
- **Skor Per Jam** — Grafik bar interaktif per jam dengan garis batas *Oke* (`60`), filter interval (`1–3 jam`), serta rincian sub-skor untuk **Udara (AQI & PM2.5)**, **Suhu & Kelembapan**, **Hujan**, dan **Indeks UV**.
- **Riwayat Sesi** — Pelacakan sesi olahraga, persentase terhadap jam terbaik di hari tersebut, streak jam sehat, perbandingan grafik mingguan, dan pencatatan sesi baru lewat draggable bottom sheet.
- **Profil & Preferensi** — Pengaturan aktivitas utama, Mode Sensitif, jam aktif, filter jam terang, pengingat pagi & peringatan udara buruk, serta manajemen lokasi tersimpan (GPS & pencarian manual via Open-Meteo Geocoding).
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

- **UI Layer (Kotlin):** Jetpack Compose (Material 3), Poppins Typography, Glassmorphism design system, draggable bottom sheets, slide-to-confirm pill, dan pre-warmed instant tab switching.
- **Logic, Data & Background Layer (Java 17):**
  - **Scoring Engine:** `SportScoreCalculator.java`
  - **Persistence:** Room SQLite (`2.6.1`) — `user_preferences`, `saved_locations`, `hourly_forecasts`, `workout_sessions`, `app_notifications`
  - **Networking:** Retrofit `2.11.0` + OkHttp `4.12.0` ke Open-Meteo (Air Quality, Weather Forecast, Geocoding — tanpa API key)
  - **Location:** Google Play Services `FusedLocationProviderClient` + Android `Geocoder` dengan HTTP reverse-geocoding fallback
  - **Background & Notifications:** WorkManager `2.10.0` (`MorningSummaryWorker`, `BestHourReminderWorker`)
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
    │   │   │   ├── local/        # Room Database, Entities, DAOs (Java)
    │   │   │   ├── remote/       # Open-Meteo Retrofit Services & DTOs (Java)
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
- [Open-Meteo Geocoding API](https://open-meteo.com/en/docs/geocoding-api)
