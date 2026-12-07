# Cetak Biru Arsitektur Sistem — Sistem Reservasi Hotel

> **Mata Kuliah:** Pemrograman Berorientasi Objek (INF124308) — UAS Semester Ganjil TA. 2026/2027  
> **Tema Proyek:** Sistem Reservasi Hotel (*Grand Nusantara Hotel*)  
> **Teknologi:** Java (JDK 21 LTS), JavaFX 21 + AtlantaFX (`CupertinoLight`), Apache Maven (**tanpa** `module-info.java`)
> **Dokumen:** Blueprint Arsitektur Berorientasi Objek (Acuan Soal No. 1, No. 2, dan No. 3b pada `UASPBO.md`)

---

## Daftar Isi
1. [Ringkasan Arsitektur & Peta Kepatuhan Kriteria UAS](#1-ringkasan-arsitektur--peta-kepatuhan-kriteria-uas)
2. [Daftar Class Domain Utama, Hierarki OOP, dan Interface (Soal 1a, 2a, 2b)](#2-daftar-class-domain-utama-hierarki-oop-dan-interface-soal-1a-2a-2b)
3. [Pemetaan Relasi Antar-Objek: Association, Aggregation, & Composition (Soal 1a)](#3-pemetaan-relasi-antar-objek-association-aggregation--composition-soal-1a)
4. [Rancangan Custom Exception Handling (Soal 2b)](#4-rancangan-custom-exception-handling-soal-2b)
5. [Penerapan Prinsip Desain SOLID (Soal 1b)](#5-penerapan-prinsip-desain-solid-soal-1b)
6. [Struktur Folder & Package Proyek Maven Non-Modular (Soal 3a & 3b)](#6-struktur-folder--package-proyek-maven-non-modular-soal-3a--3b)
7. [Class Diagram Lengkap (PlantUML & Mermaid)](#7-class-diagram-lengkap-plantuml--mermaid)

---

## 1. Ringkasan Arsitektur & Peta Kepatuhan Kriteria UAS

Aplikasi **Sistem Reservasi Hotel** dirancang dengan struktur ringkas, natural, dan mudah dipahami seluruh anggota kelompok menggunakan **3 lapis utama** (*View/GUI → Service/Repository → Model/Domain*). Setiap aksi di JavaFX GUI memanggil `HotelService`, lalu diproses pada objek domain OOP, dan disimpan menggunakan **Java Collection Framework** (`LinkedHashMap` dan `ArrayList`).

### Matriks Kepatuhan terhadap `UASPBO.md`

| Kriteria UAS | Syarat Wajib | Pemetaan dalam Arsitektur Ini |
| :--- | :--- | :--- |
| **Soal 1a** | Minimal 6 class domain (state, behavior, responsibility) + relasi Association, Aggregation, Composition | **7 class domain utama** (`Hotel`, `abstract class Kamar`, `KamarStandard`, `KamarSuite`, `Tamu`, `Reservasi`, `Pembayaran`) + **1 interface** (`Billable`) + **4 enum** (`StatusKamar`, `StatusReservasi`, `MetodePembayaran`, `TipeMember`) dengan pemetaan eksplisit Association, Aggregation, dan Composition. |
| **Soal 1b** | Minimal 3 prinsip SOLID dengan contoh class nyata & alasan desain | **3 prinsip SOLID** diterapkan eksplisit dan mudah dijelaskan: **SRP**, **OCP**, dan **DIP**. |
| **Soal 2a** | Encapsulation, Inheritance (≥1 hierarki), Runtime Polymorphism | Enkapsulasi penuh (`private` fields + validasi di constructor/setter), hierarki `Kamar` → `KamarStandard` & `KamarSuite`, serta pemanggilan polimorfik `hitungHargaPerMalam()`, `getTipeKamar()`, `getFasilitas()`, dan `Billable.hitungTotalBiaya()`. |
| **Soal 2b** | ≥1 Abstract Class, ≥1 Interface, Exception Handling, Collection Framework | `abstract class Kamar`; interface `Billable` & `HotelRepository`; **3 Custom Exception** (`ValidasiInputException`, `KamarTidakTersediaException`, `PembayaranGagalException`); penyimpanan dinamis dengan `LinkedHashMap` dan `ArrayList`. |
| **Soal 3a** | Minimal 3 form/layar GUI rapi, konsisten, dengan validasi input | **5 layar GUI JavaFX modern (Modern Clean Light)** berbasis **AtlantaFX (`CupertinoLight`) + `style.css`** lengkap dengan *Modal Dialog* form input, *Room Listing Cards*, dan *Toast Notification*: `DashboardPanel`, `KamarPanel`, `TamuPanel`, `ReservasiPanel`, dan `PembayaranPanel`. |
| **Soal 3b** | Event handler terhubung ke class OOP tanpa logika bisnis di dalam handler | Controller JavaFX hanya menangkap input (lewat modal/form), memanggil `HotelService`, menangkap exception untuk ditampilkan lewat *Toast Notification* in-app, dan memperbarui tampilan. |

---

## 2. Daftar Class Domain Utama, Hierarki OOP, dan Interface (Soal 1a, 2a, 2b)

### 2.1 Interface & Enum Pendukung

- **Interface `Billable`**
  - `+ hitungTotalBiaya(): double`
  - `+ getDeskripsiTagihan(): String`
  - Diimplementasikan oleh `Reservasi` untuk standarisasi objek yang memiliki nilai tagihan dan deskripsi rincian biaya.
- **Enum `StatusKamar`**: `TERSEDIA`, `DIPESAN`, `TERISI`
- **Enum `StatusReservasi`**: `MENUNGGU_PEMBAYARAN`, `TERKONFIRMASI`, `CHECK_IN`, `CHECK_OUT`, `DIBATALKAN`
- **Enum `MetodePembayaran`**: `TUNAI` (admin Rp0), `TRANSFER_BANK` (admin Rp5.000), `KARTU_KREDIT` (admin Rp15.000)
- **Enum `TipeMember`**: `REGULER` (diskon 0%), `MEMBER` (diskon 10%), `VIP` (diskon 20%)

---

### 2.2 Daftar 7 Class Domain Utama

#### 1. `Hotel`
- **Responsibility:** Mengelola profil hotel, menaungi koleksi seluruh kamar yang dimiliki hotel (*Aggregation*), serta menghitung tingkat okupansi kamar.
- **State (Atribut):**
  - `- namaHotel: String`
  - `- alamat: String`
  - `- daftarKamar: List<Kamar>` *(ArrayList — Aggregation)*
- **Behavior (Method):**
  - `+ tambahKamar(Kamar kamar): void`
  - `+ hapusKamar(String nomorKamar): boolean`
  - `+ cariKamarTersedia(): List<Kamar>`
  - `+ hitungOkupansi(): double`
  - `+ getInfoHotel(): String`
  - `+ getNamaHotel(): String`, `+ getAlamat(): String`, `+ getDaftarKamar(): List<Kamar>` (`Collections.unmodifiableList`)

#### 2. `abstract class Kamar` *(Abstract Class — Induk Hierarki)*
- **Responsibility:** Menyediakan atribut umum, validasi enkapsulasi, serta pengelolaan status dasar untuk semua tipe kamar, sekaligus memaksa subclass menentukan formula tarif dan daftar fasilitasnya sendiri.
- **State (Atribut):**
  - `- nomorKamar: String`
  - `- lantai: int`
  - `- hargaDasar: double`
  - `- kapasitas: int`
  - `- status: StatusKamar`
- **Behavior (Method):**
  - `+ abstract hitungHargaPerMalam(): double` *(Polymorphic method)*
  - `+ abstract getTipeKamar(): String` *(Polymorphic method)*
  - `+ abstract getFasilitas(): List<String>` *(Polymorphic method)*
  - `+ isTersedia(): boolean`
  - `+ tandaiDipesan(): void`
  - `+ tandaiTerisi(): void`
  - `+ tandaiTersedia(): void`
  - `+ getRingkasan(): String` *(memanggil `getTipeKamar()` dan `hitungHargaPerMalam()` secara polimorfik)*
  - Getter dan setter tervalidasi untuk `nomorKamar`, `lantai`, `hargaDasar`, `kapasitas`, dan `status`.

#### 3. `KamarStandard extends Kamar` *(Subclass 1)*
- **Responsibility:** Merepresentasikan kamar tipe standar dengan opsi tambahan sarapan pagi (`+Rp75.000/malam`).
- **State (Atribut Tambahan):**
  - `- termasukSarapan: boolean`
- **Behavior (Method Override & Spesifik):**
  - `+ @Override hitungHargaPerMalam(): double` → `hargaDasar + (termasukSarapan ? 75_000 : 0)`
  - `+ @Override getTipeKamar(): String` → `"Standard"`
  - `+ @Override getFasilitas(): List<String>` → AC, Wi-Fi, TV LED, Shower Air Hangat (+ Sarapan Pagi jika aktif)
  - `+ isTermasukSarapan(): boolean`, `+ setTermasukSarapan(boolean): void`

#### 4. `KamarSuite extends Kamar` *(Subclass 2)*
- **Responsibility:** Merepresentasikan kamar tipe mewah dengan tarif dasar `1.5x`, layanan butler, dan opsi akses VIP Lounge (`+Rp200.000/malam`).
- **State (Atribut Tambahan):**
  - `- biayaButler: double`
  - `- aksesLoungeVIP: boolean`
- **Behavior (Method Override & Spesifik):**
  - `+ @Override hitungHargaPerMalam(): double` → `(hargaDasar * 1.50) + biayaButler + (aksesLoungeVIP ? 200_000 : 0)`
  - `+ @Override getTipeKamar(): String` → `"Suite"`
  - `+ @Override getFasilitas(): List<String>` → AC, Wi-Fi High-Speed, Smart TV 55", Jacuzzi, Ruang Tamu Privat, Layanan Butler (+ Akses VIP Lounge jika aktif)
  - `+ getBiayaButler(): double`, `+ setBiayaButler(double): void`, `+ isAksesLoungeVIP(): boolean`, `+ setAksesLoungeVIP(boolean): void`

#### 5. `Tamu`
- **Responsibility:** Menyimpan identitas tamu hotel, kontak tervalidasi, serta tingkatan keanggotaan (`TipeMember`) untuk hak diskon kamar.
- **State (Atribut):**
  - `- idTamu: String`
  - `- nama: String`
  - `- nomorKtp: String`
  - `- email: String`
  - `- nomorTelepon: String`
  - `- tipeMember: TipeMember`
- **Behavior (Method):**
  - `+ getDiskonMember(): double` *(0.0 untuk `REGULER`, 0.10 untuk `MEMBER`, 0.20 untuk `VIP`)*
  - Getter dan setter tervalidasi untuk `nama`, `nomorKtp`, `email`, `nomorTelepon`, `tipeMember`.

#### 6. `Reservasi implements Billable`
- **Responsibility:** Mencatat pemesanan kamar oleh seorang tamu untuk rentang tanggal tertentu, menghitung total tagihan secara polimorfik, mengelola status reservasi (*check-in*, *check-out*, batal), dan menaungi objek `Pembayaran`.
- **State (Atribut):**
  - `- kodeReservasi: String`
  - `- tamu: Tamu` *(Association)*
  - `- kamar: Kamar` *(Association — referensi polimorfik)*
  - `- tanggalCheckIn: LocalDate`
  - `- tanggalCheckOut: LocalDate`
  - `- jumlahTamu: int`
  - `- status: StatusReservasi`
  - `- pembayaran: Pembayaran` *(Composition, 0..1)*
- **Behavior (Method):**
  - `+ hitungJumlahMalam(): long`
  - `+ hitungBiayaKamar(): double` → memanggil `kamar.hitungHargaPerMalam() * hitungJumlahMalam()` (**Runtime Polymorphism**)
  - `+ hitungDiskon(): double` → `Math.round(hitungBiayaKamar() * tamu.getDiskonMember())`
  - `+ @Override hitungTotalBiaya(): double` → `hitungBiayaKamar() - hitungDiskon()`
  - `+ @Override getDeskripsiTagihan(): String`
  - `+ prosesPembayaran(String idPembayaran, MetodePembayaran metode, double nominalBayar): Pembayaran`
  - `+ checkIn(): void`, `+ checkOut(): void`, `+ batalkan(): void`
  - `+ isBentrokDengan(LocalDate checkInBaru, LocalDate checkOutBaru): boolean`

#### 7. `Pembayaran`
- **Responsibility:** Menyimpan bukti pelunasan untuk satu reservasi, menghitung biaya admin sesuai `MetodePembayaran` dan kembalian, serta mencetak teks kwitansi.
- **State (Atribut):**
  - `- idPembayaran: String`
  - `- kodeReservasi: String`
  - `- metode: MetodePembayaran`
  - `- totalTagihan: double`
  - `- biayaAdmin: double`
  - `- nominalBayar: double`
  - `- tanggalBayar: LocalDateTime`
  - `- lunas: boolean`
- **Behavior (Method):**
  - `+ hitungTotalDibayar(): double` → `totalTagihan + biayaAdmin`
  - `+ hitungKembalian(): double` → `nominalBayar - hitungTotalDibayar()`
  - `+ cetakKwitansi(): String`

---

### 2.3 Titik Runtime Polymorphism (Soal 2a)
1. Saat `Reservasi.hitungBiayaKamar()` atau `Kamar.getRingkasan()` memanggil `kamar.hitungHargaPerMalam()`, `kamar.getTipeKamar()`, dan `kamar.getFasilitas()`, JVM mengeksekusi implementasi milik **`KamarStandard`** atau **`KamarSuite`** secara dinamis sesuai objek aktual yang tersimpan pada referensi bertipe `Kamar`.
2. Objek `Reservasi` dapat diperlakukan sebagai **`Billable`** untuk menghitung tagihan melalui `hitungTotalBiaya()` dan `getDeskripsiTagihan()`.

---

## 3. Pemetaan Relasi Antar-Objek: Association, Aggregation, & Composition (Soal 1a)

| Class Sumber | Jenis Relasi | Multiplisitas | Class Target | Alasan Desain |
| :--- | :--- | :---: | :--- | :--- |
| **`Hotel`** | **Aggregation** (`o--`) | `1` — `1..*` | **`Kamar`** | `Hotel` menaungi kumpulan `Kamar` sebagai bagian dari properti (*whole-part* lemah), tetapi objek `Kamar` tetap dapat dibuat, dicari, dan disimpan secara mandiri di `HotelRepository`. |
| **`Reservasi`** | **Composition** (`*--`) | `1` — `0..1` | **`Pembayaran`** | *Whole-part* kuat: `Pembayaran` diciptakan di dalam `Reservasi.prosesPembayaran(...)` untuk melunasi reservasi tersebut dan tidak bermakna berdiri sendiri tanpa `Reservasi` induknya. |
| **`Reservasi`** | **Association** (`-->`) | `*` — `1` | **`Tamu`** | `Reservasi` merujuk pada objek `Tamu` yang memesan kamar; setelah transaksi selesai atau dibatalkan, data `Tamu` tetap eksis dan bisa memesan lagi. |
| **`Reservasi`** | **Association** (`-->`) | `*` — `1` | **`Kamar`** | `Reservasi` hanya memakai satu `Kamar` untuk rentang tanggal tertentu; setelah `checkOut()` atau `batalkan()`, objek `Kamar` tetap ada untuk dipesan tamu berikutnya. |
| **`KamarStandard`, `KamarSuite`** | **Inheritance** (`--|>`) | — | **`Kamar`** | Hubungan *is-a* yang mewarisi state dasar dan meng-override tarif serta fasilitas. |
| **`Reservasi`** | **Realization** (`..|>`) | — | **`Billable`** | Mengimplementasikan kontrak penagihan standar. |

---

## 4. Rancangan Custom Exception Handling (Soal 2b)

| Nama Exception | Parent | Kapan Dilempar | Penanganan di GUI |
| :--- | :--- | :--- | :--- |
| **`ValidasiInputException`** | `Exception` | Field wajib kosong, email/telepon/KTP tidak valid, tanggal check-in di masa lalu, check-out ≤ check-in, harga/kapasitas ≤ 0, atau jumlah tamu melebihi kapasitas kamar. | Ditangkap di Controller untuk menampilkan dialog peringatan (*Warning Alert*). |
| **`KamarTidakTersediaException`** | `Exception` | Nomor kamar duplikat, jadwal reservasi bentrok dengan reservasi aktif lain, kamar belum siap check-in/check-out, atau mencoba menghapus kamar/tamu yang masih punya reservasi aktif. | Ditangkap di Controller untuk meminta pengguna memilih kamar/tanggal lain. |
| **`PembayaranGagalException`** | `Exception` | Nominal bayar kurang dari total tagihan + biaya admin, reservasi sudah lunas, atau status reservasi sudah dibatalkan/check-out. | Ditangkap di Controller agar pengguna memperbaiki nominal pembayaran. |

---

## 5. Penerapan Prinsip Desain SOLID (Soal 1b)

| Prinsip SOLID | Penerapan Nyata | Alasan Desain |
| :--- | :--- | :--- |
| **1. Single Responsibility Principle (SRP)** | • `Kamar`, `Tamu`, `Reservasi`, `Pembayaran` hanya menyimpan data & aturan domain masing-masing.<br>• `InMemoryHotelRepository` hanya mengelola penyimpanan Collection (`LinkedHashMap`).<br>• `HotelService` hanya mengatur alur bisnis.<br>• Controller JavaFX hanya mengatur tampilan & event tombol. | Perubahan pada tampilan JavaFX tidak menyentuh perhitungan harga di model maupun logika di `HotelService`. |
| **2. Open/Closed Principle (OCP)** | `abstract class Kamar` diturunkan menjadi `KamarStandard` dan `KamarSuite`. | Jika hotel menambah tipe baru (mis. `KamarDeluxe`), cukup membuat subclass baru yang meng-override `hitungHargaPerMalam()`, `getTipeKamar()`, dan `getFasilitas()` tanpa mengubah `Reservasi` ataupun `HotelService`. |
| **3. Dependency Inversion Principle (DIP)** | `HotelService` bergantung pada interface **`HotelRepository`** (disuntikkan lewat constructor), bukan langsung ke class konkret `InMemoryHotelRepository`. | Memudahkan pergantian media penyimpanan (mis. dari *in-memory* ke file/database) tanpa mengubah kode logika bisnis di `HotelService`. |

---

## 6. Struktur Folder & Package Proyek Maven Non-Modular (Soal 3a & 3b)

```text
hotel-reservation-system/
├── pom.xml                                      # Maven (Java 21 LTS, JavaFX 21, AtlantaFX 2.0.1, tanpa module-info.java)
├── ARCHITECTURE.md                              # Blueprint arsitektur sistem (dokumen ini)
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── hotelreservation/
        │           ├── Launcher.java            # Entry point non-modular
        │           ├── HotelApp.java            # Subclass javafx.application.Application (AtlantaFX CupertinoLight + Overlay Modal/Toast)
        │           ├── exception/
        │           │   ├── ValidasiInputException.java
        │           │   ├── KamarTidakTersediaException.java
        │           │   └── PembayaranGagalException.java
        │           ├── model/
        │           │   ├── Billable.java        # Interface
        │           │   ├── StatusKamar.java
        │           │   ├── StatusReservasi.java
        │           │   ├── MetodePembayaran.java
        │           │   ├── TipeMember.java
        │           │   ├── Kamar.java           # Abstract Class
        │           │   ├── KamarStandard.java
        │           │   ├── KamarSuite.java
        │           │   ├── Hotel.java
        │           │   ├── Tamu.java
        │           │   ├── Reservasi.java
        │           │   └── Pembayaran.java
        │           ├── repository/
        │           │   ├── HotelRepository.java         # Interface (DIP)
        │           │   └── InMemoryHotelRepository.java # LinkedHashMap + ArrayList
        │           ├── service/
        │           │   └── HotelService.java            # Orkestrasi bisnis + muatDataAwal()
        │           └── view/
        │               ├── DashboardPanel.java      # Layar 1: Bento KPI, Status Kamar Real-Time, Reservasi Terbaru
        │               ├── KamarPanel.java          # Layar 2: Room Listing Cards + Modal Tambah Kamar
        │               ├── TamuPanel.java           # Layar 3: Direktori Avatar Tamu + Upgrade VIP + Modal Registrasi
        │               ├── ReservasiPanel.java      # Layar 4: Transaksi Reservasi + Modal Booking + Check-In/Out
        │               ├── PembayaranPanel.java     # Layar 5: Checkout + Visual Boutique Invoice + Riwayat
        │               ├── IconFactory.java         # Ikon vektor SVGPath seragam (zero dependency)
        │               └── UiHelper.java            # Modal & Toast in-app, avatar, filter pill, format & animasi
        └── resources/
            └── com/
                └── hotelreservation/
                    └── css/
                        └── style.css                # Tema Modern Clean Light (Airbnb / Apple macOS style)
```

---

## 7. Class Diagram Lengkap (PlantUML & Mermaid)

### 7.1 Kode PlantUML

```plantuml
@startuml SistemReservasiHotel
skinparam classAttributeIconSize 0
skinparam linetype ortho
skinparam shadowing false
skinparam packageStyle rectangle

title Class Diagram — Sistem Reservasi Hotel (Versi Ringkas & SOLID)

package "model" {
    interface Billable {
        + hitungTotalBiaya(): double
        + getDeskripsiTagihan(): String
    }

    enum StatusKamar {
        TERSEDIA
        DIPESAN
        TERISI
    }

    enum StatusReservasi {
        MENUNGGU_PEMBAYARAN
        TERKONFIRMASI
        CHECK_IN
        CHECK_OUT
        DIBATALKAN
    }

    enum MetodePembayaran {
        TUNAI
        TRANSFER_BANK
        KARTU_KREDIT
        --
        + getBiayaAdmin(): double
    }

    enum TipeMember {
        REGULER
        MEMBER
        VIP
        --
        + getDiskon(): double
    }

    class Hotel {
        - namaHotel: String
        - alamat: String
        - daftarKamar: List<Kamar>
        --
        + tambahKamar(kamar: Kamar): void
        + hapusKamar(nomorKamar: String): boolean
        + cariKamarTersedia(): List<Kamar>
        + hitungOkupansi(): double
        + getInfoHotel(): String
        + getDaftarKamar(): List<Kamar>
    }

    abstract class Kamar {
        - nomorKamar: String
        - lantai: int
        - hargaDasar: double
        - kapasitas: int
        - status: StatusKamar
        --
        + {abstract} hitungHargaPerMalam(): double
        + {abstract} getTipeKamar(): String
        + {abstract} getFasilitas(): List<String>
        + isTersedia(): boolean
        + tandaiDipesan(): void
        + tandaiTerisi(): void
        + tandaiTersedia(): void
        + getRingkasan(): String
    }

    class KamarStandard {
        - termasukSarapan: boolean
        --
        + hitungHargaPerMalam(): double
        + getTipeKamar(): String
        + getFasilitas(): List<String>
        + isTermasukSarapan(): boolean
    }

    class KamarSuite {
        - biayaButler: double
        - aksesLoungeVIP: boolean
        --
        + hitungHargaPerMalam(): double
        + getTipeKamar(): String
        + getFasilitas(): List<String>
        + getBiayaButler(): double
        + isAksesLoungeVIP(): boolean
    }

    class Tamu {
        - idTamu: String
        - nama: String
        - nomorKtp: String
        - email: String
        - nomorTelepon: String
        - tipeMember: TipeMember
        --
        + getDiskonMember(): double
        + getIdTamu(): String
        + getNama(): String
        + getTipeMember(): TipeMember
    }

    class Reservasi {
        - kodeReservasi: String
        - tamu: Tamu
        - kamar: Kamar
        - tanggalCheckIn: LocalDate
        - tanggalCheckOut: LocalDate
        - jumlahTamu: int
        - status: StatusReservasi
        - pembayaran: Pembayaran
        --
        + hitungJumlahMalam(): long
        + hitungBiayaKamar(): double
        + hitungDiskon(): double
        + hitungTotalBiaya(): double
        + getDeskripsiTagihan(): String
        + prosesPembayaran(id: String, metode: MetodePembayaran, nominal: double): Pembayaran
        + checkIn(): void
        + checkOut(): void
        + batalkan(): void
        + isBentrokDengan(checkInBaru: LocalDate, checkOutBaru: LocalDate): boolean
    }

    class Pembayaran {
        - idPembayaran: String
        - kodeReservasi: String
        - metode: MetodePembayaran
        - totalTagihan: double
        - biayaAdmin: double
        - nominalBayar: double
        - tanggalBayar: LocalDateTime
        - lunas: boolean
        --
        + hitungTotalDibayar(): double
        + hitungKembalian(): double
        + cetakKwitansi(): String
    }
}

package "repository" {
    interface HotelRepository {
        + simpanKamar(kamar: Kamar): void
        + cariKamar(nomorKamar: String): Optional<Kamar>
        + ambilSemuaKamar(): List<Kamar>
        + hapusKamar(nomorKamar: String): boolean
        + simpanTamu(tamu: Tamu): void
        + cariTamu(idTamu: String): Optional<Tamu>
        + ambilSemuaTamu(): List<Tamu>
        + hapusTamu(idTamu: String): boolean
        + simpanReservasi(reservasi: Reservasi): void
        + cariReservasi(kodeReservasi: String): Optional<Reservasi>
        + ambilSemuaReservasi(): List<Reservasi>
        + cariReservasiByKamar(nomorKamar: String): List<Reservasi>
    }

    class InMemoryHotelRepository {
        - dataKamar: Map<String, Kamar>
        - dataTamu: Map<String, Tamu>
        - dataReservasi: Map<String, Reservasi>
    }
}

package "service" {
    class HotelService {
        - hotel: Hotel
        - repository: HotelRepository
        --
        + muatDataAwal(): void
        + tambahKamar(kamar: Kamar): void
        + hapusKamar(nomorKamar: String): void
        + daftarTamu(nama: String, ktp: String, email: String, telp: String, tipe: TipeMember): Tamu
        + ubahTipeMember(idTamu: String, tipeBaru: TipeMember): Tamu
        + buatReservasi(idTamu: String, noKamar: String, in: LocalDate, out: LocalDate, jml: int): Reservasi
        + lakukanCheckIn(kodeReservasi: String): void
        + lakukanCheckOut(kodeReservasi: String): void
        + batalkanReservasi(kodeReservasi: String): void
        + prosesPembayaran(kodeReservasi: String, metode: MetodePembayaran, nominal: double): Pembayaran
    }
}

KamarStandard --|> Kamar
KamarSuite --|> Kamar
Reservasi ..|> Billable

Hotel "1" o-- "1..*" Kamar : mengelola >
Reservasi "1" *-- "0..1" Pembayaran : memiliki >
Reservasi "*" --> "1" Tamu : dipesan oleh >
Reservasi "*" --> "1" Kamar : menggunakan >

Kamar --> StatusKamar
Tamu --> TipeMember
Reservasi --> StatusReservasi
Pembayaran --> MetodePembayaran

HotelRepository <|.. InMemoryHotelRepository
HotelService --> Hotel
HotelService --> HotelRepository
@enduml
```

### 7.2 Kode Mermaid

```mermaid
classDiagram
    direction TB

    class Billable {
        <<interface>>
        +hitungTotalBiaya() double
        +getDeskripsiTagihan() String
    }

    class StatusKamar {
        <<enumeration>>
        TERSEDIA
        DIPESAN
        TERISI
    }

    class StatusReservasi {
        <<enumeration>>
        MENUNGGU_PEMBAYARAN
        TERKONFIRMASI
        CHECK_IN
        CHECK_OUT
        DIBATALKAN
    }

    class MetodePembayaran {
        <<enumeration>>
        TUNAI
        TRANSFER_BANK
        KARTU_KREDIT
        +getBiayaAdmin() double
    }

    class TipeMember {
        <<enumeration>>
        REGULER
        MEMBER
        VIP
        +getDiskon() double
    }

    class Hotel {
        -namaHotel: String
        -alamat: String
        -daftarKamar: List~Kamar~
        +tambahKamar(kamar: Kamar) void
        +hapusKamar(nomorKamar: String) boolean
        +cariKamarTersedia() List~Kamar~
        +hitungOkupansi() double
        +getInfoHotel() String
    }

    class Kamar {
        <<abstract>>
        -nomorKamar: String
        -lantai: int
        -hargaDasar: double
        -kapasitas: int
        -status: StatusKamar
        +hitungHargaPerMalam()* double
        +getTipeKamar()* String
        +getFasilitas()* List~String~
        +isTersedia() boolean
        +tandaiDipesan() void
        +tandaiTerisi() void
        +tandaiTersedia() void
        +getRingkasan() String
    }

    class KamarStandard {
        -termasukSarapan: boolean
        +hitungHargaPerMalam() double
        +getTipeKamar() String
        +getFasilitas() List~String~
    }

    class KamarSuite {
        -biayaButler: double
        -aksesLoungeVIP: boolean
        +hitungHargaPerMalam() double
        +getTipeKamar() String
        +getFasilitas() List~String~
    }

    class Tamu {
        -idTamu: String
        -nama: String
        -nomorKtp: String
        -email: String
        -nomorTelepon: String
        -tipeMember: TipeMember
        +getDiskonMember() double
    }

    class Reservasi {
        -kodeReservasi: String
        -tamu: Tamu
        -kamar: Kamar
        -tanggalCheckIn: LocalDate
        -tanggalCheckOut: LocalDate
        -jumlahTamu: int
        -status: StatusReservasi
        -pembayaran: Pembayaran
        +hitungJumlahMalam() long
        +hitungBiayaKamar() double
        +hitungDiskon() double
        +hitungTotalBiaya() double
        +getDeskripsiTagihan() String
        +prosesPembayaran(id: String, metode: MetodePembayaran, nominal: double) Pembayaran
        +checkIn() void
        +checkOut() void
        +batalkan() void
        +isBentrokDengan(checkInBaru: LocalDate, checkOutBaru: LocalDate) boolean
    }

    class Pembayaran {
        -idPembayaran: String
        -kodeReservasi: String
        -metode: MetodePembayaran
        -totalTagihan: double
        -biayaAdmin: double
        -nominalBayar: double
        -tanggalBayar: LocalDateTime
        -lunas: boolean
        +hitungTotalDibayar() double
        +hitungKembalian() double
        +cetakKwitansi() String
    }

    class HotelRepository {
        <<interface>>
        +simpanKamar(kamar: Kamar) void
        +ambilSemuaKamar() List~Kamar~
        +simpanTamu(tamu: Tamu) void
        +ambilSemuaTamu() List~Tamu~
        +simpanReservasi(reservasi: Reservasi) void
        +ambilSemuaReservasi() List~Reservasi~
    }

    class InMemoryHotelRepository {
        -dataKamar: Map~String, Kamar~
        -dataTamu: Map~String, Tamu~
        -dataReservasi: Map~String, Reservasi~
    }

    class HotelService {
        -hotel: Hotel
        -repository: HotelRepository
        +muatDataAwal() void
        +tambahKamar(kamar: Kamar) void
        +daftarTamu(...) Tamu
        +buatReservasi(...) Reservasi
        +lakukanCheckIn(kodeReservasi: String) void
        +lakukanCheckOut(kodeReservasi: String) void
        +batalkanReservasi(kodeReservasi: String) void
        +prosesPembayaran(...) Pembayaran
    }

    Kamar <|-- KamarStandard
    Kamar <|-- KamarSuite
    Billable <|.. Reservasi

    Hotel "1" o-- "1..*" Kamar : mengelola
    Reservasi "1" *-- "0..1" Pembayaran : memiliki
    Reservasi "*" --> "1" Tamu : dipesan oleh
    Reservasi "*" --> "1" Kamar : menggunakan

    Kamar --> StatusKamar
    Tamu --> TipeMember
    Reservasi --> StatusReservasi
    Pembayaran --> MetodePembayaran

    HotelRepository <|.. InMemoryHotelRepository
    HotelService --> Hotel
    HotelService --> HotelRepository
```
