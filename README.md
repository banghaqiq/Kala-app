# Kala 📅

A highly customizable, responsive, and visually polished iOS-style schedule and calendar application built using **Native Android (Kotlin & Jetpack Compose)** with glowing neon accents, customizable categories, and offline-first robust local persistence.

---

## 🚀 Architectural Mapping (Penting / Crucial)

Aplikasi ini berjalan dalam lingkungan runtime **Native Android OS**. Untuk memberikan kinerja optimal, efisiensi maksimal, dan mematuhi standardisasi platform AI Studio, kami mengonversikan tumpukan teknologi (tech stack) yang Anda ajukan ke padanan teknologi native performa tinggi:

| Requested Tech Stack | Native High-Performance Equivalent (Implemented) |
| :--- | :--- |
| **Flutter** | **Kotlin & Jetpack Compose** (Native UI modern, rendering secepat kilat) |
| **Isar DB** | **Room Database (SQLite KSP)** (Penyimpanan lokal relasional native yang aman & dioptimalkan) |
| **Riverpod** | **ViewModel & MutableStateFlow** (State management native Jetpack dengan siklus hidup aman) |

---

## 🛠️ Panduan Setup Proyek (Project Setup & Installation)

Ikuti langkah-langkah di bawah ini untuk memulai pengembangan atau menjalankan aplikasi di mesin lokal Anda:

### 1. Prasyarat (Prerequisites)
- **JDK 17** (Diperlukan untuk Gradle modern).
- **Android Studio (Ladybug atau yang lebih baru)**.
- **Android SDK** (API Level 24 hingga 36).

### 2. Instalasi Dependensi & Sinkronisasi (Dependency Installation)
Aplikasi ini menggunakan **Gradle Version Catalog (`gradle/libs.versions.toml`)** untuk manajemen dependensi yang bersih dan terpusat.

Untuk menginstal semua pustaka dan melakukan sinkronisasi proyek:
1. Buka proyek menggunakan **Android Studio**.
2. Android Studio akan mendeteksi file konfigurasi Gradle secara otomatis.
3. Klik tombol **"Sync Project with Gradle Files"** (ikon gajah) di baris menu atas.
4. Gradle akan mengunduh semua paket yang diperlukan (Jetpack Compose, Room Database, Navigation, Coil, dll.) secara otomatis.

---

## 🔒 Konfigurasi Lingkungan Aman (`.env`)

Aplikasi ini menggunakan **Secrets Gradle Plugin** untuk menjaga kerahasiaan variabel lingkungan Anda secara aman tanpa mengeksposnya ke repositori Git publik.

1. Buat berkas baru bernama `.env` di direktori root proyek (sejajar dengan `build.gradle.kts` tingkat proyek).
2. Salin isi dari `.env.example` ke `.env` Anda:
   ```env
   GEMINI_API_KEY=AI_STUDIO_INJECTED_SECURE_KEY
   DATABASE_ENCRYPTION_KEY=secure_room_sqlite_salt_key_placeholder
   STAGING_SERVER_URL=https://staging.aistudio.dailyschedule.com/api
   ```
3. Pustaka Gradle akan secara otomatis membuat kelas `BuildConfig` berisi variabel-variabel ini pada saat kompilasi.

---

## 🧪 Panduan Menjalankan Pengujian (Running Tests)

Kami telah menyertakan contoh pengujian unit JVM lokal untuk menjamin kualitas kode utilitas warna dinamis tetap terjaga.

### Jalankan Pengujian via Terminal:
```bash
gradle :app:testDebugUnitTest
```

### Kode Pengujian Unit yang Tersedia (`/app/src/test/java/com/example/ExampleUnitTest.kt`):
- `test_color_parsing_success()`: Memverifikasi keberhasilan konversi kode hex string ke objek warna (`Color`).
- `test_color_parsing_fallback()`: Memverifikasi mekanisme cadangan (fallback) jika diberikan format warna yang tidak valid.

---

## 🔄 Otomatisasi CI/CD & Deploy Staging

Untuk mempermudah pengiriman aplikasi ke lingkungan pementasan (staging), kami menyediakan dua metode otomatisasi:

### 1. Skrip Otomatisasi Lokal (`/deploy-staging.sh`)
Skrip Bash lokal yang mengotomatiskan pembersihan cache, memuat variabel lingkungan `.env`, menjalankan seluruh rangkaian pengujian, dan mengompilasi APK staging.

**Cara Menjalankan:**
```bash
chmod +x deploy-staging.sh
./deploy-staging.sh
```

### 2. Alur Kerja GitHub Actions (`.github/workflows/staging-deploy.yml`)
Alur kerja integrasi berkelanjutan (CI/CD) yang dipicu setiap kali ada push ke cabang `main` atau `staging`.
- Membangun lingkungan dengan JDK 17.
- Membaca rahasia (secrets) repositori GitHub secara aman.
- Menjalankan pengujian unit otomatis.
- Mengompilasi APK debug/staging.
- Mengunggah berkas APK ke artefak GitHub.
- Menyebarkan build APK langsung ke Firebase App Distribution secara aman.
