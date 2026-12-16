# Cetak Biru Arsitektur Sistem — Sistem Reservasi Hotel

> **Mata Kuliah:** Pemrograman Berorientasi Objek (INF124308) — UAS Semester Ganjil TA. 2026/2027  
> **Tema Proyek:** Sistem Reservasi Hotel (*Grand Nusantara Hotel*)  
> **Teknologi:** Java (JDK 21 LTS), JavaFX 21 + AtlantaFX (`CupertinoLight`), Maven (**tanpa** `module-info.java`)  
> **Ukuran Kode:** **15 file Java** (`14 class` [1 `abstract class` + 13 `class`] dan `1 interface` `Billable`)

---

## 1. Matriks Kepatuhan terhadap Soal UAS

| Kriteria UAS | Syarat Wajib | Pemetaan pada Proyek (15 File) |
| :--- | :--- | :--- |
| **Soal 1a** | Min. 6 class domain (state, behavior, responsibility) + Association, Aggregation, Composition | **7 class domain** (`Hotel`, `abstract Kamar`, `KamarStandard`, `KamarSuite`, `Tamu`, `Reservasi`, `Pembayaran`) + **1 interface** (`Billable`) dengan relasi Association, Aggregation, & Composition. |
| **Soal 1b** | Min. 3 prinsip SOLID dengan contoh class nyata & alasan desain | **3 prinsip SOLID:** **SRP** (`HotelService` vs View GUI), **OCP** (`abstract Kamar` mudah diperluas tanpa mengubah `Reservasi`), dan **LSP** (`KamarStandard` & `KamarSuite` dapat menggantikan `Kamar` di mana saja). |
| **Soal 2a** | Encapsulation, Inheritance (≥1 hierarki), Runtime Polymorphism | Field `private` + setter tervalidasi, hierarki `Kamar` → `KamarStandard` & `KamarSuite`, dan pemanggilan polimorfik `hitungHargaPerMalam()`, `getTipeKamar()`, `getFasilitas()`. |
| **Soal 2b** | ≥1 Abstract Class, ≥1 Interface, Exception Handling, Collection Framework | `abstract class Kamar`; interface `Billable`; custom exception `HotelException` (`throw` + `try-catch`); koleksi dinamis `LinkedHashMap` & `ArrayList` di `HotelService`. |
| **Soal 3a & 3b** | Min. 3 layar GUI rapi, validasi input, & event handler bebas logika bisnis | `TabPane` 3 tab polos (`KamarView`, `TamuView`, `ReservasiView`) memakai tema `CupertinoLight` & `Alert` bawaan JavaFX; event handler murni memanggil `HotelService`. |

---

## 2. Penerapan 3 Prinsip SOLID (Soal 1b)

1. **Single Responsibility Principle (SRP)**
   - **Penerapan:** Seluruh aturan bisnis dan validasi transaksi diletakkan di `HotelService` dan `model`, sedangkan `KamarView`, `TamuView`, dan `ReservasiView` hanya menangani form, tabel, dan popup `Alert`.
   - **Alasan Desain:** Perubahan tampilan GUI tidak berisiko merusak rumus tarif, cek bentrok, maupun perhitungan diskon.
2. **Open/Closed Principle (OCP)**
   - **Penerapan:** `Reservasi.hitungBiayaKamar()` menghitung biaya dengan `kamar.hitungHargaPerMalam()` lewat abstraksi `Kamar` tanpa percabangan `if/else` tipe kamar.
   - **Alasan Desain:** Jika hotel menambah tipe kamar baru (misalnya `KamarDeluxe extends Kamar`), kode di `Reservasi` tidak perlu diubah sama sekali.
3. **Liskov Substitution Principle (LSP)**
   - **Penerapan:** Objek `KamarStandard` dan `KamarSuite` dapat dimasukkan ke `Hotel.tambahKamar(Kamar)` maupun `Reservasi(..., Kamar, ...)` serta bekerja normal saat dipanggil melalui tipe induk `Kamar`.
   - **Alasan Desain:** Menjamin setiap subclass mematuhi kontrak `Kamar` tanpa menimbulkan perilaku aneh atau error.

---

## 3. Struktur Folder & Package (15 File Java)

```text
src/main/java/com/hotelreservation/
├── Launcher.java                # Entry point non-modular (memanggil HotelApp.main)
├── HotelApp.java                # Shell JavaFX: CupertinoLight, ringkasan, 3 TabPane, helper Alert & Rupiah
├── exception/
│   └── HotelException.java      # Custom exception tunggal untuk validasi input & aturan bisnis
├── model/
│   ├── Billable.java            # Interface kontrak tagihan (diimplementasikan Reservasi)
│   ├── Hotel.java               # Aggregation (Hotel o-- Kamar) & hitung okupansi
│   ├── Kamar.java               # Abstract class induk kamar & validasi dasar
│   ├── KamarStandard.java       # Subclass Standard (+ opsi Sarapan Pagi Rp75.000)
│   ├── KamarSuite.java          # Subclass Suite (1.5x + Butler + opsi VIP Lounge Rp200.000)
│   ├── Tamu.java                # Enkapsulasi identitas tamu & diskon Reguler/Member/VIP
│   ├── Reservasi.java           # Billable, Association (Tamu & Kamar), Composition (Pembayaran), anti-bentrok
│   └── Pembayaran.java          # Bukti bayar lunas, biaya admin metode & cetakKwitansi() teks
├── service/
│   └── HotelService.java        # Logika bisnis terpusat + LinkedHashMap/ArrayList + muatDataAwal()
└── view/
    ├── KamarView.java           # Tab 1: Form & Tabel Data Kamar
    ├── TamuView.java            # Tab 2: Form & Tabel Data Tamu + ubah keanggotaan
    └── ReservasiView.java       # Tab 3: Booking DatePicker, Cek Bentrok, Bayar, Check-In/Out & Kwitansi
```
