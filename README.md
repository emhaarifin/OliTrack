# OliTrack: Odometer Manual & Pengingat Ganti Oli

Tugas mata kuliah **Pemrograman Bergerak**. Aplikasi Android dibuat dengan **Java dan XML**, berdasarkan materi Pertemuan 1–5 (*Android Developer Fundamentals*).

## 1. Latar belakang
Odometer motor rusak, sehingga jarak tempuh tidak tercatat dan jadwal ganti oli sulit diketahui. OliTrack menggantikan fungsi itu: pengguna mencatat jarak tempuh secara manual, lalu aplikasi menghitung sisa kilometer menuju ganti oli.

## 2. Tujuan
- Menerapkan materi Pertemuan 1–5 dalam satu aplikasi yang utuh.
- Mencatat total kilometer motor secara manual.
- Menghitung sisa kilometer menuju ganti oli dan menampilkan statusnya.
- Menguji logika perhitungan dengan unit test JUnit.

## 3. Fitur
| Fitur | Keterangan | Activity |
|---|---|---|
| Dashboard | 4 kartu: Status Oli, Motor Saya, Odometer, Jadwal Ganti Oli | `MainActivity` |
| Pengaturan Motor | Nama pemilik, merek, tipe, interval ganti oli | `MotorActivity` |
| Catat Jarak Tempuh | Menambah km secara manual | `TripActivity` |
| Sudah Ganti Oli | Mencatat ganti oli setelah konfirmasi AlertDialog | `MainActivity` |
| Validasi input | Menolak isian kosong, bukan angka, 0, dan negatif | `MotorActivity`, `TripActivity` |
| Penyimpanan | Data tetap ada setelah aplikasi ditutup | `MainActivity` |

## 4. Cara kerja perhitungan
Logika ada di `OilCalculator.java`. File ini berisi class Java biasa (bukan Activity), sehingga bisa diuji dengan unit test.

```
Sisa km                 = interval − (total km − km terakhir ganti oli)
Ganti oli berikutnya di = km terakhir ganti oli + interval
```

| Sisa km | Status |
|---|---|
| lebih dari 500 | Aman |
| 1 – 500 | Segera ganti oli |
| 0 atau kurang | Sudah waktunya ganti oli |

**Contoh** (interval 2.000 km, terakhir ganti oli di 0 km):

| Langkah | Total | Sisa | Status |
|---|---|---|---|
| Catat 1.500 km | 1.500 km | 500 km | Segera ganti oli |
| Catat 25 km | 1.525 km | 475 km | Segera ganti oli |
| Catat 500 km | 2.025 km | Terlewat 25 km | Sudah waktunya ganti oli |
| Sudah ganti oli | 2.025 km | 2.000 km | Aman |

## 5. Penerapan materi
| Pertemuan | Materi | Penerapan |
|---|---|---|
| 1. Introduction to Android | Struktur aplikasi: Java, resource, manifest, Gradle | Struktur proyek `OliTrack/` |
| 2. Build your first app | LinearLayout, ScrollView, TextView, EditText, Button, resource strings/colors/dimens, `setOnClickListener`, `Log.d` | Ketiga layout dan semua tombol |
| 3. Activities and intents | 3 Activity, explicit Intent dan extras, `startActivityForResult`, `setResult`, `onActivityResult`, Up navigation, lifecycle dan rotasi | Alur Dashboard ↔ form |
| 4. Testing & support library | JUnit 4 (`@RunWith`, `@Before`, `@Test`, `assertThat`), Logcat, AppCompat | `OilCalculatorTest` (15 test), `AppCompatActivity` |
| 5. User interaction | Input controls dan `inputType`, options menu, AlertDialog, Back/Up navigation | Form, menu ⋮, konfirmasi ganti oli |

## 6. Struktur proyek
```
app/src/main/java/com/example/olitrack/
├── MainActivity.java     Dashboard, navigasi, AlertDialog, simpan/baca data
├── MotorActivity.java    Form pengaturan motor
├── TripActivity.java     Form catat jarak tempuh
└── OilCalculator.java    Logika perhitungan
app/src/main/res/         Layout, menu, strings, colors, dimens, themes, ikon
app/src/test/java/…/OilCalculatorTest.java   Unit test
```

## 7. Cara menjalankan
**Kebutuhan:** Android Studio versi terbaru, Android SDK Platform 37, dan emulator atau HP dengan Android 8.0 (API 26) ke atas.

1. Di Android Studio, buka **File > Open**, lalu pilih folder `OliTrack/`.
2. Tunggu **Gradle Sync** selesai. Sync pertama butuh internet.
3. Pilih emulator atau HP, lalu klik **Run ▶**.

**Unit test:** klik kanan `OilCalculatorTest.java`, lalu pilih **Run 'OilCalculatorTest'**. Bisa juga lewat terminal dengan `./gradlew testDebugUnitTest`. Hasilnya 15 test lolos.

## 8. Batasan
- Hanya untuk satu motor dan satu pengguna.
- Tidak ada histori perjalanan maupun histori ganti oli.
- Jarak tempuh yang sudah tersimpan tidak bisa dibatalkan.
- Tidak ada notifikasi. Status hanya terlihat saat aplikasi dibuka.
