# Class Diagram — Sistem Reservasi Hotel (Grand Nusantara Hotel)

> **Mata Kuliah:** Pemrograman Berorientasi Objek (INF124308) — UAS Semester Ganjil TA. 2026/2027  
> **Cakupan:** Sinkron 100% dengan seluruh **15 file Java** proyek (**14 class** [1 `abstract class` + 13 concrete `class`] dan **1 interface** `Billable`).

---

## 1. Class Diagram Domain Model & Relasi OOP (Mermaid — Acuan Soal 1a & 2a/2b)

Diagram ini menampilkan **7 class domain utama** (`Hotel`, `abstract Kamar`, `KamarStandard`, `KamarSuite`, `Tamu`, `Reservasi`, `Pembayaran`) dan **1 interface** (`Billable`) beserta relasi **Inheritance**, **Realization**, **Aggregation**, **Composition**, dan **Association**.

```mermaid
classDiagram
    direction TB

    class Billable {
        <<interface>>
        +hitungTotalBiaya() double
        +getDeskripsiTagihan() String
    }

    class Hotel {
        -namaHotel: String
        -alamat: String
        -daftarKamar: List~Kamar~
        +tambahKamar(kamar: Kamar) void
        +hapusKamar(nomorKamar: String) boolean
        +cariKamarTersedia() List~Kamar~
        +hitungOkupansi() double
        +getDaftarKamar() List~Kamar~
    }

    class Kamar {
        <<abstract>>
        -nomorKamar: String
        -lantai: int
        -hargaDasar: double
        -kapasitas: int
        -status: String
        +hitungHargaPerMalam()* double
        +getTipeKamar()* String
        +getFasilitas()* String
        +isTersedia() boolean
        +tandaiDipesan() void
        +tandaiTerisi() void
        +tandaiTersedia() void
    }

    class KamarStandard {
        -termasukSarapan: boolean
        +hitungHargaPerMalam() double
        +getTipeKamar() String
        +getFasilitas() String
        +isTermasukSarapan() boolean
    }

    class KamarSuite {
        -biayaButler: double
        -aksesLoungeVIP: boolean
        +hitungHargaPerMalam() double
        +getTipeKamar() String
        +getFasilitas() String
        +getBiayaButler() double
        +isAksesLoungeVIP() boolean
    }

    class Tamu {
        -idTamu: String
        -nama: String
        -nomorKtp: String
        -email: String
        -tipeMember: String
        +getDiskonMember() double
        +setTipeMember(tipeMember: String) void
    }

    class Reservasi {
        -kodeReservasi: String
        -tamu: Tamu
        -kamar: Kamar
        -tanggalCheckIn: LocalDate
        -tanggalCheckOut: LocalDate
        -jumlahTamu: int
        -status: String
        -pembayaran: Pembayaran
        +hitungJumlahMalam() long
        +hitungBiayaKamar() double
        +hitungDiskon() double
        +hitungTotalBiaya() double
        +getDeskripsiTagihan() String
        +prosesPembayaran(id: String, metode: String, nominal: double) Pembayaran
        +checkIn() void
        +checkOut() void
        +batalkan() void
        +isBentrokDengan(checkInBaru: LocalDate, checkOutBaru: LocalDate) boolean
    }

    class Pembayaran {
        -idPembayaran: String
        -kodeReservasi: String
        -metode: String
        -totalTagihan: double
        -biayaAdmin: double
        -nominalBayar: double
        -tanggalBayar: LocalDateTime
        +hitungTotalDibayar() double
        +hitungKembalian() double
        +cetakKwitansi() String
    }

    Kamar <|-- KamarStandard
    Kamar <|-- KamarSuite
    Billable <|.. Reservasi
    Hotel "1" o-- "1..*" Kamar : mengelola
    Reservasi "1" *-- "0..1" Pembayaran : memiliki
    Reservasi "*" --> "1" Tamu : dipesan oleh
    Reservasi "*" --> "1" Kamar : menggunakan
```

---

## 2. Class Diagram Lengkap 15 File (PlantUML — Siap Ekspor ke Laporan)

```plantuml
@startuml SistemReservasiHotel_Minimal15
skinparam classAttributeIconSize 0
skinparam linetype ortho
skinparam shadowing false
skinparam packageStyle rectangle

title Class Diagram Lengkap — Sistem Reservasi Hotel (15 File Java)

package "com.hotelreservation.exception" {
    class HotelException extends Exception {
        + HotelException(message: String)
    }
}

package "com.hotelreservation.model" {
    interface Billable {
        + hitungTotalBiaya(): double
        + getDeskripsiTagihan(): String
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
        + getDaftarKamar(): List<Kamar>
    }

    abstract class Kamar {
        - nomorKamar: String
        - lantai: int
        - hargaDasar: double
        - kapasitas: int
        - status: String
        --
        + {abstract} hitungHargaPerMalam(): double
        + {abstract} getTipeKamar(): String
        + {abstract} getFasilitas(): String
        + isTersedia(): boolean
        + tandaiDipesan(): void
        + tandaiTerisi(): void
        + tandaiTersedia(): void
    }

    class KamarStandard {
        - termasukSarapan: boolean
        --
        + hitungHargaPerMalam(): double
        + getTipeKamar(): String
        + getFasilitas(): String
    }

    class KamarSuite {
        - biayaButler: double
        - aksesLoungeVIP: boolean
        --
        + hitungHargaPerMalam(): double
        + getTipeKamar(): String
        + getFasilitas(): String
    }

    class Tamu {
        - idTamu: String
        - nama: String
        - nomorKtp: String
        - email: String
        - tipeMember: String
        --
        + getDiskonMember(): double
        + setTipeMember(tipeMember: String): void
    }

    class Reservasi {
        - kodeReservasi: String
        - tamu: Tamu
        - kamar: Kamar
        - tanggalCheckIn: LocalDate
        - tanggalCheckOut: LocalDate
        - jumlahTamu: int
        - status: String
        - pembayaran: Pembayaran
        --
        + hitungJumlahMalam(): long
        + hitungBiayaKamar(): double
        + hitungDiskon(): double
        + hitungTotalBiaya(): double
        + getDeskripsiTagihan(): String
        + prosesPembayaran(id: String, metode: String, nominal: double): Pembayaran
        + checkIn(): void
        + checkOut(): void
        + batalkan(): void
        + isBentrokDengan(checkInBaru: LocalDate, checkOutBaru: LocalDate): boolean
    }

    class Pembayaran {
        - idPembayaran: String
        - kodeReservasi: String
        - metode: String
        - totalTagihan: double
        - biayaAdmin: double
        - nominalBayar: double
        - tanggalBayar: LocalDateTime
        --
        + hitungTotalDibayar(): double
        + hitungKembalian(): double
        + cetakKwitansi(): String
    }
}

package "com.hotelreservation.service" {
    class HotelService {
        - hotel: Hotel
        - dataKamar: Map<String, Kamar>
        - dataTamu: Map<String, Tamu>
        - dataReservasi: Map<String, Reservasi>
        --
        + muatDataAwal(): void
        + tambahKamarStandard(...): Kamar
        + tambahKamarSuite(...): Kamar
        + hapusKamar(nomorKamar: String): void
        + ambilSemuaKamar(): List<Kamar>
        + cariKamarTersedia(checkIn: LocalDate, checkOut: LocalDate): List<Kamar>
        + daftarTamu(...): Tamu
        + ubahTipeMember(idTamu: String, tipeBaru: String): Tamu
        + hapusTamu(idTamu: String): void
        + ambilSemuaTamu(): List<Tamu>
        + buatReservasi(...): Reservasi
        + lakukanCheckIn(kode: String): void
        + lakukanCheckOut(kode: String): void
        + batalkanReservasi(kode: String): void
        + ambilSemuaReservasi(): List<Reservasi>
        + hitungTotalDenganAdmin(kode: String, metode: String): double
        + prosesPembayaran(kode: String, metode: String, nominal: double): Pembayaran
        + hitungTotalPendapatan(): double
    }
}

package "com.hotelreservation.view" {
    class KamarView {
        - service: HotelService
        + refresh(): void
    }
    class TamuView {
        - service: HotelService
        + refresh(): void
    }
    class ReservasiView {
        - service: HotelService
        + refresh(): void
    }
}

package "com.hotelreservation" {
    class Launcher {
        + {static} main(args: String[]): void
    }
    class HotelApp {
        - service: HotelService
        + start(stage: Stage): void
        + {static} main(args: String[]): void
    }
}

KamarStandard --|> Kamar
KamarSuite --|> Kamar
Reservasi ..|> Billable
Hotel "1" o-- "1..*" Kamar : mengelola >
Reservasi "1" *-- "0..1" Pembayaran : memiliki >
Reservasi "*" --> "1" Tamu : dipesan oleh >
Reservasi "*" --> "1" Kamar : menggunakan >

HotelService --> Hotel
HotelService ..> HotelException : throws
Launcher ..> HotelApp : calls
HotelApp *-- KamarView
HotelApp *-- TamuView
HotelApp *-- ReservasiView
HotelApp --> HotelService
KamarView --> HotelService
TamuView --> HotelService
ReservasiView --> HotelService
@enduml
```

---

## 3. Legenda Relasi UML (Untuk Narasi Laporan)

| Simbol UML | Jenis Relasi | Contoh di Proyek Ini |
| :---: | :--- | :--- |
| **`--\|>`** | **Inheritance (*is-a*)** | `KamarStandard` dan `KamarSuite` mewarisi `abstract class Kamar` |
| **`..\|>`** | **Realization (Interface)** | `Reservasi` mengimplementasikan `Billable` |
| **`o--`** | **Aggregation (*whole-part* lemah)** | `Hotel` (`1`) menaungi `Kamar` (`1..*`) |
| **`*--`** | **Composition (*whole-part* kuat)** | `Reservasi` (`1`) menciptakan dan memiliki `Pembayaran` (`0..1`) |
| **`-->`** | **Association (*uses/references*)** | `Reservasi` (`*`) merujuk pada `Tamu` (`1`) dan `Kamar` (`1`) |
