# Product Requirements Document (PRD) — Hirup

    ## 1. Ringkasan Produk
    - **Nama Aplikasi:** Hirup
    - **Tagline:** Cari jam paling sehat untuk olahraga di luar.
    - **Deskripsi:** Aplikasi Android yang merekomendasikan jam paling aman dan nyaman untuk olahraga luar ruang
    (jalan, jogging, bersepeda) berdasarkan kondisi kualitas udara dan cuaca per jam. Sangat relevan untuk kota
    berpolusi seperti Jakarta, di mana waktu pagi tidak selalu menjadi waktu dengan udara paling bersih.
    - **Sumber Data:** Open-Meteo Air Quality API & Open-Meteo Weather API (CC BY 4.0), serta Open-Meteo Geocoding
    API untuk pencarian lokasi.

    ---

    ## 2. Tech Stack & Arsitektur

    ### 2.1. Bahasa & Framework
    - **UI Layer:** **Jetpack Compose** (Material 3) ditulis dalam **Kotlin** *(wajib untuk `@Composable` sesuai
    aturan Compose Compiler)*.
    - **Business Logic, Network, & Database Layer:** **Java (Java 17)** — mencakup Entity, DAO, Repository, API
    Service, Score Calculator, ViewModel/State holder, dan WorkManager.
    - **Arsitektur:** MVVM / Clean-ish Architecture (`UI Compose (Kotlin)` -> `ViewModel (Java)` -> `Repository
    (Java)` -> `Retrofit API + Room SQLite (Java)`).

    ### 2.2. Library Utama
    - **UI:** Jetpack Compose, Compose Navigation, Material Icons.
    - **Networking:** Retrofit 2 + OkHttp + Gson (Java).
    - **Local Database:** **Room (SQLite)** dengan `RoomDatabase`, `@Entity`, `@Dao` ditulis dalam Java (gunakan
    `LiveData` / `CompletableFuture` / `ExecutorService` untuk operasi asinkron agar mulus di Java dan bisa
    di-observe dari Compose via `observeAsState()`).
    - **Preferences:** Room (tabel `user_preferences`) atau SharedPreferences (Java).
    - **Background & Notifikasi:** `WorkManager` (Java) + `NotificationCompat` untuk notifikasi pagi & peringatan AQI
    buruk.
    - **Lokasi:** `FusedLocationProviderClient` (Google Play Services Location) untuk GPS lokasi saat ini.

    ---

    ## 3. Integrasi API (Open-Meteo — Tanpa API Key)

    ### 3.1. Open-Meteo Air Quality API
    - **Endpoint:** `GET https://air-quality-api.open-meteo.com/v1/air-quality`
    - **Query Params:**
      - `latitude`, `longitude`
      - `hourly=pm2_5,us_aqi,uv_index`
      - `timezone=auto`
      - `forecast_days=2` (hari ini & besok)

    ### 3.2. Open-Meteo Weather API
    - **Endpoint:** `GET https://api.open-meteo.com/v1/forecast`
    - **Query Params:**
      - `latitude`, `longitude`
      - `hourly=apparent_temperature,relative_humidity_2m,precipitation_probability,precipitation`
      - `timezone=auto`
      - `forecast_days=2`

    ### 3.3. Open-Meteo Geocoding API (untuk `+ Tambah lokasi`)
    - **Endpoint:** `GET https://geocoding-api.open-meteo.com/v1/search`
    - **Query Params:** `name={query}&count=10&language=id&format=json`

    ---

    ## 4. Database Lokal (Room SQLite)

    Semua data API di-*cache* ke Room agar aplikasi tetap bisa menampilkan data terakhir saat offline dan untuk
    menghitung skor sesi riwayat.

    ### 4.1. Tabel / Entity (Java)
    1. **`user_preferences`** (singleton row `id = 1`)
       - `id` (int, PK)
       - `userName` (String, default `"Raka Pratama"` / diisi saat onboarding)
       - `primaryActivity` (String: `"JALAN"`, `"JOGGING"`, `"SEPEDA"`)
       - `sensitiveMode` (boolean, default `false`)
       - `activeStartHour` (int, default `5`)
       - `activeEndHour` (int, default `21`)
       - `daylightOnly` (boolean, default `false` — jika true, sembunyikan jam sebelum 06.00 & setelah 18.00)
       - `morningSummaryEnabled` (boolean, default `true`)
       - `badAirAlertEnabled` (boolean, default `true`)
       - `onboardingCompleted` (boolean, default `false`)

    2. **`saved_locations`**
       - `id` (long, PK autoGenerate)
       - `name` (String, mis. `"Senayan"`, `"Tebet"`)
       - `subtitle` (String, mis. `"Lokasi GPS saat ini"`, `"Rumah"`)
       - `latitude` (double)
       - `longitude` (double)
       - `isPrimary` (boolean)
       - `isCurrentGps` (boolean)

    3. **`hourly_forecasts`**
       - `id` (String, PK: `"{locationId}_{isoDateTime}"`)
       - `locationId` (long)
       - `date` (String, `"yyyy-MM-dd"`)
       - `hour` (int, `0..23`)
       - `usAqi` (int)
       - `pm25` (double)
       - `uvIndex` (double)
       - `apparentTemp` (double)
       - `humidity` (int)
       - `precipProb` (int)
       - `precipMm` (double)
       - `fetchedAtMillis` (long)

    4. **`workout_sessions`**
       - `id` (long, PK autoGenerate)
       - `date` (String, `"yyyy-MM-dd"`)
       - `startHour` (int), `startMinute` (int)
       - `endHour` (int), `endMinute` (int)
       - `durationMinutes` (int)
       - `activityType` (String)
       - `locationName` (String)
       - `sessionScore` (int, `0..100`)
       - `bestHourScore` (int, `0..100`)
       - `percentageOfBest` (int, `0..100`)

    ---

    ## 5. Logika Perhitungan Skor Olahraga (0–100)

    Dihitung oleh kelas Java `SportScoreCalculator.java` secara dinamis berdasarkan data jam tersebut + preferensi
    user:

    1. **Sub-skor per Faktor (masing-masing `0–100`):**
       - **Sub-skor Udara:** Berbasis `us_aqi` & `pm2_5`. (Misal AQI <= 50 -> 90–100; AQI 51–100 -> 60–89; AQI
       101–150 -> 30–59; AQI > 150 -> 0–29. Jika `sensitiveMode == true`, kurangi skor lebih agresif / batas aman
       lebih ketat).
       - **Sub-skor Panas:** Berbasis `apparent_temperature` & `relative_humidity_2m`. Ideal `20–26°C` -> 90–100;
       makin panas (> 28°C) atau lembap (> 80%), skor turun. Aktivitas `JOGGING` & `SEPEDA` memberi penalti panas
       sedikit lebih besar dibanding `JALAN`.
       - **Sub-skor Hujan:** Berbasis `precipitation_probability` & `precipitation`. (0–10% & 0 mm -> 90–100; > 60%
       atau hujan > 2 mm -> < 40).
       - **Sub-skor UV:** Berbasis `uv_index`. (0–2 -> 90–100; 3–5 -> 70–89; 6–7 -> 45–69; >= 8 -> < 45).

    2. **Pembobotan Total:**
       - **Mode Normal:** Udara **35%** + Panas **30%** + Hujan **20%** + UV **15%**.
       - **Mode Sensitif (`sensitiveMode == true`):** Udara **50%** + Panas **25%** + Hujan **15%** + UV **10%**.

    3. **Label Status Skor:**
       - `80–100`: **"Sangat enak"**
       - `60–79`: **"Oke"** *(Batas oke = 60)*
       - `0–59`: **"Kurang"**

    ---

    ## 6. Spesifikasi Layar & Alur Pengguna (User Flow)

    Desain visual menggunakan gaya **soft glassmorphism** bernuansa biru langit/es (`#EAF4FA` / `#0F263E` / aksen
    biru cerah) dengan *floating bottom navigation bar* berisi 4 tab: **Beranda**, **Per jam**, **Riwayat**,
    **Profil**.

    ### 6.1. Onboarding (First Launch)
    Muncul jika `onboardingCompleted == false`:
    1. Input nama panggilan user.
    2. Pilih aktivitas utama (`Jalan`, `Jogging`, `Sepeda`).
    3. Toggle `Mode sensitif` & atur `Jam aktif`.
    4. Minta izin Lokasi (GPS) & Notifikasi (Android 13+ `POST_NOTIFICATIONS`).

    ### 6.2. Tab 1 — Beranda (`HomeScreen`)
    - **Top Bar:** Location picker (`Senayan v` -> buka modal pilih/tambah lokasi), tombol Lonceng (riwayat
    notifikasi/peringatan), Avatar inisial nama.
    - **Greeting:** `"Pagi/Siang/Sore, [Nama]! Hari ini paling enak [aktivitas] jam [HH.00]"` + subteks tanggal & jam
    update data.
    - **Hero Card (Skor Sekarang):**
      - Jam sekarang, badge status (`Kurang`/`Oke`/`Sangat enak`), skor besar `XX/100`.
      - 1 kalimat insight otomatis berdasarkan faktor terburuk saat ini (mis. *"PM2.5 tinggi (41 µg/m³). Tunda lari
      pagimu."*).
      - Mini bar chart per jam (rentang `activeStartHour..activeEndHour`), menandai bar `Sekarang` dan bar `Terbaik`,
      plus tombol panah `↗` untuk lompat ke **Per jam**.
    - **Time Chips:** `Hari ini` | `Besok` | `Minggu ini`.
    - **Summary Cards (2 Kolom):**
      - Kiri: `Terbaik` hari ini (ring skor, jam, label, ringkasan cuaca).
      - Kanan: `Besok` terbaik (ring skor, jam, label, ringkasan cuaca).
    - **Kondisi Jam Terbaik:** 4 tile ringkas (`AQI`, `Suhu Terasa`, `UV`, `Hujan %`) + link `Detail` ke **Per jam**.
    - **Pill CTA:** `"Ingatkan saya jam [15 menit sebelum jam terbaik] >>"` (menjadwalkan notifikasi lokal).
    - **Tip Card:** Edukasi singkat seputar polusi/waktu olahraga.

    ### 6.3. Tab 2 — Per Jam (`HourlyScreen`)
    - **Top Bar:** Pin lokasi + `"Skor per jam"` + tombol Info `(i)` (menampilkan dialog penjelasan bobot skor).
    - **Tab:** `Hari ini` | `Besok`.
    - **Chart Card:**
      - Skor tertinggi & rentang jam terbaik + dropdown interval (`1 jam`).
      - Bar chart interaktif: user bisa tap setiap batang jam untuk memilih jam yang ingin diinspeksi. Tampilkan
      garis putus-putus `Batas oke (60)` dan tooltip jam terpilih.
    - **Faktor Jam Terpilih:**
      - 4 kartu faktor: **Udara** (`AQI` & `PM2.5` + sub-skor), **Suhu** (`Terasa` & `lembap %` + sub-skor),
      **Hujan** (`Peluang %` & `mm` + sub-skor), **UV indeks** (+ sub-skor).
      - Catatan penjelas faktor mana yang paling menurunkan skor + info bobot aktif.
    - **Pill CTA:** `"Ingatkan saya jam [15 menit sebelum jam terbaik] >>"`.

    ### 6.4. Tab 3 — Riwayat (`HistoryScreen`)
    - **Top Bar:** `"Riwayat"` + filter periode (`Minggu ini v`).
    - **3 Kartu Statistik:** `Sesi (X kali)`, `Rata-rata (XX skor)`, `Jam sehat (X/Y)`.
    - **Streak Banner:** `"X sesi beruntun di jam sehat"` (jika ada).
    - **Grafik Mingguan (`Sen`–`Min`):** Membandingkan `Skor terbaik harian` vs `Sesimu` vs `Prakiraan`.
    - **Kartu Insight Kebiasaan:** Membandingkan jam user paling sering olahraga dengan rata-rata skor jam terbaik di
    lokasi utamanya + tombol `"Ingatkan jam [terbaik] >>"`.
    - **Daftar Sesi Terakhir:** Menampilkan tanggal, rentang jam, durasi, `% dari jam terbaik`, dan skor sesi +
    tombol `Lihat semua`.
    - **FAB `+`:** Membuka sheet/dialog untuk mencatat sesi baru (pilih tanggal, jam mulai–selesai, aktivitas, lokasi
    -> sistem otomatis menghitung `sessionScore` & `percentageOfBest` dari data `hourly_forecasts` / API, lalu simpan
    ke Room).

    ### 6.5. Tab 4 — Profil (`ProfileScreen`)
    - **Kartu User:** Avatar inisial, nama, lokasi utama, ringkasan (`Aktivitas`, `Sesi`, `Streak`).
    - **Aktivitas Utama:** Chip `Jalan` | `Jogging` | `Sepeda` + catatan efeknya pada bobot panas.
    - **Preferensi (semua tersimpan di Room & langsung memperbarui skor):**
      - `Mode sensitif` (Switch)
      - `Jam aktif` (Dialog range jam mulai–selesai)
      - `Hanya saat terang` (Switch)
      - `Ringkasan pagi` (Switch — aktifkan/matikan WorkManager jam 05.00)
      - `Udara buruk` (Switch — peringatan saat AQI > 150)
    - **Lokasi Tersimpan:** Daftar lokasi dari `saved_locations` (badge `Utama`) + `+ Tambah lokasi` (buka dialog
    pencarian Open-Meteo Geocoding).
    - **Footer:** Atribusi `"Data cuaca dan kualitas udara dari Open-Meteo.com (CC BY 4.0). Prakiraan berskala
    kota."`

    ---

    ## 7. Notifikasi & Background Work (WorkManager)
    1. **Ringkasan Pagi (Harian, ~05.00):** Fetch API untuk lokasi utama -> hitung jam terbaik -> kirim notifikasi:
    *"Pagi! Hari ini paling enak [aktivitas] jam [HH.00] (skor [XX])."*
    2. **Pengingat Jam Terbaik (One-time):** Dijadwalkan saat user tap `"Ingatkan saya jam ..."` -> muncul 15 menit
    sebelum jam terbaik.
    3. **Peringatan Udara Buruk:** Jika `badAirAlertEnabled == true` dan saat sync `us_aqi > 150`, kirim notifikasi
    peringatan.

    ---

    ## 8. Acceptance Criteria (Definition of Done)
    - [ ] Project berhasil di-build dan dijalankan di Android Emulator / Device tanpa error.
    - [ ] Data cuaca & kualitas udara benar-benar diambil dari Open-Meteo Air Quality & Weather API (bukan hardcoded
    dummy) dan di-cache ke Room SQLite.
    - [ ] Mengubah `Aktivitas utama`, `Mode sensitif`, `Jam aktif`, atau `Lokasi utama` langsung mengubah skor dan
    rekomendasi di `Beranda` & `Per jam`.
    - [ ] Menambah sesi lewat tombol `+` di `Riwayat` tersimpan permanen di Room SQLite dan memperbarui statistik
    mingguan.
    - [ ] Aplikasi tetap dapat menampilkan data terakhir dari Room ketika perangkat sedang offline.