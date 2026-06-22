# 🎮 Mini Games Hub (Android Application)

Aplikasi **Mini Games Hub** adalah proyek game Android berbasis Kotlin yang menggabungkan tiga permainan populer, interaktif, dan berestetika modern ke dalam satu aplikasi tunggal. Proyek ini dikembangkan menggunakan **Android Studio** dengan target SDK terbaru (targetSdk 36) dan sistem UI berbasis XML Layout yang ceria, dinamis, serta bersih.

---

## 🕹️ Fitur & Game yang Tersedia

### 1. ❌⭕ Vanishing Tic-Tac-Toe
* **Deskripsi**: Modifikasi unik dari Tic-Tac-Toe klasik di mana pemain hanya dapat meletakkan maksimal 3 tanda di papan. Ketika tanda ke-4 ditaruh, tanda pertama (terlama) milik pemain tersebut akan menghilang secara bertahap.
* **Mode Bermain**: 
  * **Lawan Komputer (Bot)**: Bertanding melawan kecerdasan buatan (Bot) yang dapat memblokir kemenangan Anda dan mencari langkah terbaik secara otomatis.
  * **Lawan Teman (Lokal)**: Bermain berdua secara bergantian di satu perangkat layar yang sama.
* **Fitur Tambahan**: Efek suara bawaan (*beep sound effects*), visual memudar pada bidak yang akan hilang, serta dialog pop-up kemenangan yang cantik.

### 2. 🔢 2048 (Classic Edition)
* **Deskripsi**: Gabungkan ubin-ubin bernilai angka yang sama dengan menggeser papan (swipe atas, bawah, kiri, kanan) hingga Anda mencapai angka emas **2048**.
* **Fitur Utama**:
  * Papan permainan dinamis berbentuk persegi sempurna (1:1 aspect ratio) yang beradaptasi di semua resolusi layar ponsel.
  * Ubin ubin angka yang diwarnai menggunakan palet klasik yang kontras dan nyaman dipandang.
  * Penyimpanan skor tertinggi (*Best Score*) secara otomatis menggunakan SharedPreferences.

### 3. 🧠 Memory Card Match
* **Deskripsi**: Uji ingatan Anda dengan mencocokkan pasangan kartu bergambar hewan lucu dengan jumlah langkah dan waktu sesedikit mungkin.
* **Pilihan Kesulitan**:
  * **Mudah**: 6 pasang kartu (papan grid 3x4).
  * **Sedang**: 8 pasang kartu (papan grid 4x4).
  * **Sulit**: 10 pasang kartu (papan grid 4x5).
* **Fitur Utama**: Timer waktu nyata, penghitung langkah (*moves*), dan visual indikasi kartu yang telah cocok.

---

## 🛠️ Detail Teknis & Arsitektur Navigasi

Aplikasi ini menggunakan alur navigasi terpadu yang profesional:
1. **Splash Screen (`SplashActivity`)**: Layar pembuka beranimasi bounce selama 2,5 detik yang menampilkan logo controller game `🎮` dan daftar game.
2. **Menu Utama (`MenuActivity`)**: Pusat pemilihan game dengan visualisasi card minimalis yang modern, lengkap dengan efek transisi staggered fade-in.
3. **Papan Navigasi Universal**: Setiap game memiliki tombol **"← Kembali"** berbentuk kapsul transparan yang besar dan mudah ditekan untuk mempermudah navigasi kembali ke Menu Utama.

### Dependensi Utama:
* **Androidx GridLayout**: Digunakan untuk rendering papan grid yang rapi pada Memory Match.
* **View Binding**: Diaktifkan untuk manajemen pengikatan view yang aman dan terhindar dari null pointer.
* **Tone Generator**: Digunakan untuk menghasilkan efek suara instan pada Tic-Tac-Toe tanpa membebani ukuran APK dengan file audio MP3.

---

## 📂 Struktur Project Utama

```text
app/src/main/
├── java/com/example/game/
│   ├── SplashActivity.kt        # Logika layar pembuka (2.5 detik)
│   ├── MenuActivity.kt          # Logika menu utama & dialog pemilihan mode
│   ├── MainActivity.kt          # Logika permainan Tic-Tac-Toe (Bot & Player)
│   ├── Game2048Activity.kt      # Logika pergeseran ubin dan algoritma 2048
│   └── MemoryMatchActivity.kt   # Logika mencocokkan kartu & difficulty level
│
└── res/
    ├── anim/                    # Animasi bounce_in & fade_in_up
    ├── drawable/                # Aset visual latar belakang gradient & bentuk tombol
    ├── layout/                  # Desain tata letak XML untuk semua layar & dialog
    └── values/
        ├── colors.xml           # Palet warna permainan terpusat
        ├── strings.xml          # Definisi string aplikasi
        └── themes.xml           # Pengaturan tema dasar Material3 NoActionBar
```

---

## 🚀 Cara Menjalankan & Membangun Proyek

### Menggunakan Android Studio:
1. Buka Android Studio Anda.
2. Pilih **Open** dan arahkan ke direktori root project ini (`D:\Kuliah\Semester 6\Pembuatan Game\Game`).
3. Tunggu Gradle selesai melakukan sinkronisasi (*Sync*).
4. Hubungkan HP Android (aktifkan USB Debugging) atau gunakan Emulator.
5. Klik tombol **Run (ikon play hijau)** di toolbar atas.

### Menggunakan Command Line (CLI):
Untuk membangun file APK installer secara mandiri, buka terminal di folder root project dan jalankan perintah:

* **Windows**:
  ```cmd
  .\gradlew.bat assembleDebug
  ```
* **Linux / macOS**:
  ```bash
  ./gradlew assembleDebug
  ```

Output APK hasil build dapat ditemukan di direktori:
`app/build/outputs/apk/debug/app-debug.apk`
