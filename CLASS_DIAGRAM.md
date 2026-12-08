# Class Diagram — Sistem Reservasi Hotel (Grand Nusantara Hotel)

> **Mata Kuliah:** Pemrograman Berorientasi Objek (INF124308) — UAS Semester Ganjil TA. 2026/2027  
> **Cakupan:** Sinkron 100% dengan seluruh **30 file Java** final pada proyek (`model`, `exception`, `repository`, `service`, `view`, `HotelApp`, `Launcher`).  
> **Cara Render:**
> - **Mermaid:** Buka file ini di GitHub, Notion, Mermaid Live Editor (`mermaid.live`), atau VS Code Markdown Preview (dengan ekstensi Mermaid).
> - **PlantUML:** Salin blok PlantUML ke `planttext.com` atau ekstensi PlantUML di VS Code / IntelliJ untuk ekspor PNG/SVG resolusi tinggi ke laporan.

---

## 1. Class Diagram Domain Model & Relasi OOP (Mermaid — Acuan Soal 1a & 2a/2b)

Diagram ini menyoroti **8 class domain utama** (`Hotel`, `abstract Kamar`, `KamarStandard`, `KamarSuite`, `KamarKustom`, `Tamu`, `Reservasi`, `Pembayaran`), **1 interface** (`Billable`), dan **4 enum** (`StatusKamar`, `StatusReservasi`, `MetodePembayaran`, `TipeMember`) beserta seluruh relasi **Inheritance**, **Realization**, **Aggregation**, **Composition**, dan **Association**.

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
        -label: String
        +getLabel() String
    }

    class StatusReservasi {
        <<enumeration>>
        MENUNGGU_PEMBAYARAN
        TERKONFIRMASI
        CHECK_IN
        CHECK_OUT
        DIBATALKAN
        -label: String
        +getLabel() String
    }

    class MetodePembayaran {
        <<enumeration>>
        TUNAI
        TRANSFER_BANK
        KARTU_KREDIT
        -label: String
        -biayaAdmin: double
        +getLabel() String
        +getBiayaAdmin() double
    }

    class TipeMember {
        <<enumeration>>
        REGULER
        MEMBER
        VIP
        -label: String
        -diskon: double
        +getLabel() String
        +getDiskon() double
        +getLabelBadge() String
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
        +getDaftarKamar() List~Kamar~
    }

    class Kamar {
        <<abstract>>
        -nomorKamar: String
        -namaKamar: String
        -lantai: int
        -hargaDasar: double
        -kapasitas: int
        -daftarFasilitas: List~String~
        -status: StatusKamar
        +hitungHargaPerMalam()* double
        +getTipeKamar()* String
        +getFasilitas()* List~String~
        +getNamaKamar() String
        +setDaftarFasilitas(fasilitas: List~String~) void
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
        +isTermasukSarapan() boolean
    }

    class KamarSuite {
        -biayaButler: double
        -aksesLoungeVIP: boolean
        +hitungHargaPerMalam() double
        +getTipeKamar() String
        +getFasilitas() List~String~
        +getBiayaButler() double
        +isAksesLoungeVIP() boolean
    }

    class KamarKustom {
        -tipeKamar: String
        -biayaTambahan: double
        +hitungHargaPerMalam() double
        +getTipeKamar() String
        +getFasilitas() List~String~
        +getBiayaTambahan() double
        +setTipeKamar(tipeKamar: String) void
    }

    class Tamu {
        -idTamu: String
        -nama: String
        -nomorKtp: String
        -email: String
        -nomorTelepon: String
        -tipeMember: TipeMember
        +getDiskonMember() double
        +getIdTamu() String
        +getNama() String
        +getTipeMember() TipeMember
        +setTipeMember(tipeMember: TipeMember) void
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

    %% Inheritance (Generalization)
    Kamar <|-- KamarStandard
    Kamar <|-- KamarSuite
    Kamar <|-- KamarKustom

    %% Interface Realization
    Billable <|.. Reservasi

    %% Aggregation (Whole-Part lemah)
    Hotel "1" o-- "1..*" Kamar : mengelola

    %% Composition (Whole-Part kuat)
    Reservasi "1" *-- "0..1" Pembayaran : memiliki

    %% Association
    Reservasi "*" --> "1" Tamu : dipesan oleh
    Reservasi "*" --> "1" Kamar : menggunakan

    %% Relasi ke Enum
    Kamar --> StatusKamar
    Tamu --> TipeMember
    Reservasi --> StatusReservasi
    Pembayaran --> MetodePembayaran
```

---

## 2. Class Diagram Arsitektur Lapisan Sistem (Mermaid — Acuan Soal 1b, 2b, & 3b)

Diagram ini memperlihatkan penerapan **SOLID (SRP & DIP)**, **Custom Exception Handling**, **Java Collection Framework**, serta pemisahan tegas antara lapisan **GUI (`view`)** dan lapisan **Business Logic (`service`)**.

```mermaid
classDiagram
    direction TB

    class Exception
    class ValidasiInputException
    class KamarTidakTersediaException
    class PembayaranGagalException

    Exception <|-- ValidasiInputException
    Exception <|-- KamarTidakTersediaException
    Exception <|-- PembayaranGagalException

    class HotelRepository {
        <<interface>>
        +simpanKamar(kamar: Kamar) void
        +cariKamar(nomorKamar: String) Optional~Kamar~
        +ambilSemuaKamar() List~Kamar~
        +hapusKamar(nomorKamar: String) boolean
        +simpanTamu(tamu: Tamu) void
        +cariTamu(idTamu: String) Optional~Tamu~
        +ambilSemuaTamu() List~Tamu~
        +hapusTamu(idTamu: String) boolean
        +simpanReservasi(reservasi: Reservasi) void
        +cariReservasi(kodeReservasi: String) Optional~Reservasi~
        +ambilSemuaReservasi() List~Reservasi~
        +cariReservasiByKamar(nomorKamar: String) List~Reservasi~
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
        +tambahKamarStandard(...) Kamar
        +tambahKamarSuite(...) Kamar
        +tambahKamarKustom(...) Kamar
        +tambahKamarFleksibel(...) Kamar
        +ambilDaftarTipeKamar() List~String~
        +cariKamar(kataKunci: String, filterTipe: String) List~Kamar~
        +cariKamarTersedia(checkIn: LocalDate, checkOut: LocalDate) List~Kamar~
        +hapusKamar(nomorKamar: String) void
        +daftarTamu(...) Tamu
        +ubahTipeMember(idTamu: String, tipeBaru: TipeMember) Tamu
        +cariTamu(kataKunci: String) List~Tamu~
        +hapusTamu(idTamu: String) void
        +buatReservasi(...) Reservasi
        +lakukanCheckIn(kodeReservasi: String) void
        +lakukanCheckOut(kodeReservasi: String) void
        +batalkanReservasi(kodeReservasi: String) void
        +cariReservasiByStatus(status: StatusReservasi) List~Reservasi~
        +cariReservasi(kataKunci: String, status: StatusReservasi) List~Reservasi~
        +ambilReservasiBelumLunas() List~Reservasi~
        +hitungEstimasiTotalBayar(kode: String, metode: MetodePembayaran) double
        +prosesPembayaran(kode: String, metode: MetodePembayaran, nominal: double) Pembayaran
        +ambilRiwayatPembayaran() List~Pembayaran~
        +eksporKwitansiPdf(kodeReservasi: String, targetFile: Path) Path
        +hitungJumlahKamarTersedia() int
        +hitungJumlahReservasiAktif() long
        +hitungTotalPendapatan() double
    }

    class KwitansiPdfExporter {
        +eksporPdf(hotel: Hotel, reservasi: Reservasi, pembayaran: Pembayaran, targetFile: Path) Path
    }

    class Launcher {
        +main(args: String[]) void
    }

    class HotelApp {
        -service: HotelService
        +start(stage: Stage) void
        +main(args: String[]) void
    }

    class DashboardPanel {
        -service: HotelService
        +refresh() void
    }

    class KamarPanel {
        -service: HotelService
        +refresh() void
    }

    class TamuPanel {
        -service: HotelService
        +refresh() void
    }

    class ReservasiPanel {
        -service: HotelService
        +refresh() void
    }

    class DateRangeCalendar {
        -bulanTampil: YearMonth
        -checkIn: LocalDate
        -checkOut: LocalDate
        +pilihTanggal(tanggal: LocalDate) void
        +getCheckIn() LocalDate
        +getCheckOut() LocalDate
        +isRentangLengkap() boolean
    }

    class PembayaranPanel {
        -service: HotelService
        +refresh() void
    }

    class UiHelper {
        +initOverlay(modal: StackPane, toast: VBox) void
        +info(pesan: String) void
        +peringatan(pesan: String) void
        +error(pesan: String) void
        +bukaModal(...) void
        +konfirmasi(...) void
    }

    class IconFactory {
        +buat(svgData: String, ukuran: double) StackPane
        +buatKotakKpi(svgData: String, styleClass: String) StackPane
    }

    HotelRepository <|.. InMemoryHotelRepository
    HotelService --> HotelRepository : DIP
    HotelService ..> KwitansiPdfExporter : PDF 1.4
    HotelService ..> ValidasiInputException : throws
    HotelService ..> KamarTidakTersediaException : throws
    HotelService ..> PembayaranGagalException : throws

    Launcher ..> HotelApp : calls
    HotelApp *-- DashboardPanel
    HotelApp *-- KamarPanel
    HotelApp *-- TamuPanel
    HotelApp *-- ReservasiPanel
    HotelApp *-- PembayaranPanel
    HotelApp --> HotelService

    DashboardPanel --> HotelService
    KamarPanel --> HotelService
    TamuPanel --> HotelService
    ReservasiPanel --> HotelService
ReservasiPanel *-- DateRangeCalendar
    PembayaranPanel --> HotelService

    DashboardPanel ..> UiHelper
    KamarPanel ..> UiHelper
    TamuPanel ..> UiHelper
    ReservasiPanel ..> UiHelper
    ReservasiPanel *-- DateRangeCalendar
    PembayaranPanel ..> UiHelper
    UiHelper ..> IconFactory
```

---

## 3. Kode PlantUML Lengkap (Siap Ekspor PNG/SVG untuk Laporan)

```plantuml
@startuml SistemReservasiHotel_Lengkap
skinparam classAttributeIconSize 0
skinparam linetype ortho
skinparam shadowing false
skinparam packageStyle rectangle

title Class Diagram Lengkap — Sistem Reservasi Hotel (Grand Nusantara Hotel)

package "com.hotelreservation.exception" {
    class ValidasiInputException extends Exception {
        + ValidasiInputException(message: String)
    }
    class KamarTidakTersediaException extends Exception {
        + KamarTidakTersediaException(message: String)
    }
    class PembayaranGagalException extends Exception {
        + PembayaranGagalException(message: String)
    }
}

package "com.hotelreservation.model" {
    interface Billable {
        + hitungTotalBiaya(): double
        + getDeskripsiTagihan(): String
    }

    enum StatusKamar {
        TERSEDIA
        DIPESAN
        TERISI
        --
        - label: String
        + getLabel(): String
    }

    enum StatusReservasi {
        MENUNGGU_PEMBAYARAN
        TERKONFIRMASI
        CHECK_IN
        CHECK_OUT
        DIBATALKAN
        --
        - label: String
        + getLabel(): String
    }

    enum MetodePembayaran {
        TUNAI
        TRANSFER_BANK
        KARTU_KREDIT
        --
        - label: String
        - biayaAdmin: double
        + getLabel(): String
        + getBiayaAdmin(): double
    }

    enum TipeMember {
        REGULER
        MEMBER
        VIP
        --
        - label: String
        - diskon: double
        + getLabel(): String
        + getDiskon(): double
        + getLabelBadge(): String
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
        - namaKamar: String
        - lantai: int
        - hargaDasar: double
        - kapasitas: int
        - daftarFasilitas: List<String>
        - status: StatusKamar
        --
        + {abstract} hitungHargaPerMalam(): double
        + {abstract} getTipeKamar(): String
        + {abstract} getFasilitas(): List<String>
        + getNamaKamar(): String
        + setDaftarFasilitas(fasilitas: List<String>): void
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

    class KamarKustom {
        - tipeKamar: String
        - biayaTambahan: double
        --
        + hitungHargaPerMalam(): double
        + getTipeKamar(): String
        + getFasilitas(): List<String>
        + getBiayaTambahan(): double
        + setTipeKamar(tipeKamar: String): void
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
        + setTipeMember(tipeMember: TipeMember): void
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

package "com.hotelreservation.repository" {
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

package "com.hotelreservation.service" {
    class HotelService {
        - hotel: Hotel
        - repository: HotelRepository
        --
        + muatDataAwal(): void
        + tambahKamar(kamar: Kamar): void
        + tambahKamarStandard(...): Kamar
        + tambahKamarSuite(...): Kamar
        + tambahKamarKustom(...): Kamar
        + tambahKamarFleksibel(...): Kamar
        + ambilDaftarTipeKamar(): List<String>
        + cariKamar(kataKunci: String, filterTipe: String): List<Kamar>
        + cariKamarTersedia(checkIn: LocalDate, checkOut: LocalDate): List<Kamar>
        + hapusKamar(nomorKamar: String): void
        + daftarTamu(...): Tamu
        + ubahTipeMember(idTamu: String, tipeBaru: TipeMember): Tamu
        + cariTamu(kataKunci: String): List<Tamu>
        + hapusTamu(idTamu: String): void
        + buatReservasi(...): Reservasi
        + lakukanCheckIn(kodeReservasi: String): void
        + lakukanCheckOut(kodeReservasi: String): void
        + batalkanReservasi(kodeReservasi: String): void
        + cariReservasiByStatus(status: StatusReservasi): List<Reservasi>
        + cariReservasi(kataKunci: String, status: StatusReservasi): List<Reservasi>
        + ambilReservasiBelumLunas(): List<Reservasi>
        + hitungEstimasiTotalBayar(kode: String, metode: MetodePembayaran): double
        + prosesPembayaran(kode: String, metode: MetodePembayaran, nominal: double): Pembayaran
        + ambilRiwayatPembayaran(): List<Pembayaran>
        + eksporKwitansiPdf(kodeReservasi: String, targetFile: Path): Path
        + hitungJumlahKamarTersedia(): int
        + hitungJumlahReservasiAktif(): long
        + hitungTotalPendapatan(): double
    }

    class KwitansiPdfExporter {
        + {static} eksporPdf(hotel: Hotel, reservasi: Reservasi, pembayaran: Pembayaran, targetFile: Path): Path
    }
}

package "com.hotelreservation.view" {
    class DashboardPanel {
        - service: HotelService
        + refresh(): void
    }
    class KamarPanel {
        - service: HotelService
        + refresh(): void
    }
    class TamuPanel {
        - service: HotelService
        + refresh(): void
    }
    class ReservasiPanel {
        - service: HotelService
        + refresh(): void
    }
    class DateRangeCalendar {
        - bulanTampil: YearMonth
        - checkIn: LocalDate
        - checkOut: LocalDate
        + pilihTanggal(tanggal: LocalDate): void
        + getCheckIn(): LocalDate
        + getCheckOut(): LocalDate
        + isRentangLengkap(): boolean
    }
    class PembayaranPanel {
        - service: HotelService
        + refresh(): void
    }
    class UiHelper {
        + {static} initOverlay(modal: StackPane, toast: VBox): void
        + {static} info(pesan: String): void
        + {static} peringatan(pesan: String): void
        + {static} error(pesan: String): void
        + {static} bukaModal(...): void
        + {static} konfirmasi(...): void
    }
    class IconFactory {
        + {static} buat(svgData: String, ukuran: double): StackPane
        + {static} buatKotakKpi(svgData: String, styleClass: String): StackPane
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

' ===== RELASI OOP DOMAIN =====
KamarStandard --|> Kamar
KamarSuite --|> Kamar
KamarKustom --|> Kamar
Reservasi ..|> Billable

Hotel "1" o-- "1..*" Kamar : mengelola >
Reservasi "1" *-- "0..1" Pembayaran : memiliki >
Reservasi "*" --> "1" Tamu : dipesan oleh >
Reservasi "*" --> "1" Kamar : menggunakan >

Kamar --> StatusKamar
Tamu --> TipeMember
Reservasi --> StatusReservasi
Pembayaran --> MetodePembayaran

' ===== RELASI REPOSITORY, SERVICE, & EXCEPTION =====
HotelRepository <|.. InMemoryHotelRepository
HotelService --> Hotel
HotelService --> HotelRepository
HotelService ..> KwitansiPdfExporter : PDF 1.4
HotelService ..> ValidasiInputException : throws
HotelService ..> KamarTidakTersediaException : throws
HotelService ..> PembayaranGagalException : throws

' ===== RELASI GUI (VIEW -> SERVICE) =====
Launcher ..> HotelApp : memanggil
HotelApp *-- DashboardPanel
HotelApp *-- KamarPanel
HotelApp *-- TamuPanel
HotelApp *-- ReservasiPanel
HotelApp *-- PembayaranPanel
HotelApp --> HotelService

DashboardPanel --> HotelService
KamarPanel --> HotelService
TamuPanel --> HotelService
ReservasiPanel --> HotelService
ReservasiPanel *-- DateRangeCalendar
PembayaranPanel --> HotelService
UiHelper ..> IconFactory
@enduml
```

---

## 4. Legenda Singkat Relasi UML (Untuk Narasi Laporan)

| Simbol UML | Jenis Relasi | Contoh di Proyek Ini |
| :---: | :--- | :--- |
| **`--\|>`** | **Inheritance (*is-a*)** | `KamarStandard`, `KamarSuite`, & `KamarKustom` mewarisi `abstract class Kamar` |
| **`..\|>`** | **Realization (Interface)** | `Reservasi` mengimplementasikan `Billable`; `InMemoryHotelRepository` mengimplementasikan `HotelRepository` |
| **`o--`** | **Aggregation (*whole-part* lemah)** | `Hotel` (`1`) menaungi `Kamar` (`1..*`) |
| **`*--`** | **Composition (*whole-part* kuat)** | `Reservasi` (`1`) memiliki `Pembayaran` (`0..1`) |
| **`-->`** | **Association (*uses/references*)** | `Reservasi` (`*`) merujuk pada `Tamu` (`1`) dan `Kamar` (`1`) |
