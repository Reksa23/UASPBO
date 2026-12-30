package model;

import exception.HotelException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Entitas Reservasi:
 * - Realisasi: implements HitungBiaya
 * - Asosiasi: merujuk ke Tamu & Kamar
 * - Komposisi: menciptakan dan memiliki Pembayaran
 */
public class Reservasi implements HitungBiaya {

    public static final String STATUS_MENUNGGU = "Menunggu Bayar";
    public static final String STATUS_TERKONFIRMASI = "Terkonfirmasi";
    public static final String STATUS_CHECK_IN = "Check-In";
    public static final String STATUS_CHECK_OUT = "Check-Out";
    public static final String STATUS_DIBATALKAN = "Dibatalkan";

    private final String kodeReservasi;
    private final Tamu tamu;
    private final Kamar kamar;
    private final LocalDate tanggalMasuk;
    private final LocalDate tanggalKeluar;
    private final int jumlahTamu;
    private String status;
    private Pembayaran pembayaran;

    public Reservasi(
            String kodeReservasi,
            Tamu tamu,
            Kamar kamar,
            LocalDate tanggalMasuk,
            LocalDate tanggalKeluar,
            int jumlahTamu) throws HotelException {
        if (kodeReservasi == null || kodeReservasi.isBlank() || tamu == null || kamar == null) {
            throw new HotelException("Kode reservasi, tamu, dan kamar wajib diisi.");
        }
        if (tanggalMasuk == null || tanggalKeluar == null || !tanggalKeluar.isAfter(tanggalMasuk)) {
            throw new HotelException("Tanggal keluar harus setelah tanggal masuk.");
        }
        if (jumlahTamu < 1 || jumlahTamu > kamar.getKapasitas()) {
            throw new HotelException("Jumlah tamu harus antara 1 s.d. " + kamar.getKapasitas() + " orang.");
        }
        this.kodeReservasi = kodeReservasi.trim();
        this.tamu = tamu;
        this.kamar = kamar;
        this.tanggalMasuk = tanggalMasuk;
        this.tanggalKeluar = tanggalKeluar;
        this.jumlahTamu = jumlahTamu;
        this.status = STATUS_MENUNGGU;
    }

    public static Reservasi pulihkan(
            String kodeReservasi,
            Tamu tamu,
            Kamar kamar,
            LocalDate tanggalMasuk,
            LocalDate tanggalKeluar,
            int jumlahTamu,
            String status,
            Pembayaran pembayaran) throws HotelException {
        Reservasi r = new Reservasi(kodeReservasi, tamu, kamar, tanggalMasuk, tanggalKeluar, jumlahTamu);
        String statusValid = validasiDanNormalisasiStatus(status);
        if (pembayaran != null && !pembayaran.getKodeReservasi().equals(r.getKodeReservasi())) {
            throw new HotelException("Kode reservasi pada pembayaran (" + pembayaran.getKodeReservasi()
                    + ") tidak cocok dengan reservasi " + r.getKodeReservasi() + ".");
        }
        r.status = statusValid;
        r.pembayaran = pembayaran;
        return r;
    }

    private static String validasiDanNormalisasiStatus(String status) throws HotelException {
        if (status == null || status.isBlank()) {
            throw new HotelException("Status reservasi wajib diisi.");
        }
        String bersih = status.trim();
        if (STATUS_MENUNGGU.equalsIgnoreCase(bersih)) {
            return STATUS_MENUNGGU;
        }
        if (STATUS_TERKONFIRMASI.equalsIgnoreCase(bersih)) {
            return STATUS_TERKONFIRMASI;
        }
        if (STATUS_CHECK_IN.equalsIgnoreCase(bersih)) {
            return STATUS_CHECK_IN;
        }
        if (STATUS_CHECK_OUT.equalsIgnoreCase(bersih)) {
            return STATUS_CHECK_OUT;
        }
        if (STATUS_DIBATALKAN.equalsIgnoreCase(bersih)) {
            return STATUS_DIBATALKAN;
        }
        throw new HotelException("Status reservasi tidak valid: " + status);
    }

    public long hitungJumlahMalam() {
        return ChronoUnit.DAYS.between(tanggalMasuk, tanggalKeluar);
    }

    public double hitungBiayaKamar() {
        // Polimorfisme runtime: memanggil override hitungHargaPerMalam() sesuai jenis kamar
        return kamar.hitungHargaPerMalam() * hitungJumlahMalam();
    }

    public double hitungDiskon() {
        return hitungBiayaKamar() * tamu.getDiskonAnggota();
    }

    @Override
    public double hitungTotalBiaya() {
        return hitungBiayaKamar() - hitungDiskon();
    }

    @Override
    public String getDeskripsiTagihan() {
        return "Kamar " + kamar.getNomorKamar() + " (" + kamar.getTipeKamar() + ") x " + hitungJumlahMalam() + " malam";
    }

    public boolean isBentrokDengan(LocalDate masukBaru, LocalDate keluarBaru) {
        if (STATUS_CHECK_OUT.equals(status) || STATUS_DIBATALKAN.equals(status)) {
            return false;
        }
        return masukBaru.isBefore(tanggalKeluar) && keluarBaru.isAfter(tanggalMasuk);
    }

    public Pembayaran prosesPembayaran(String idPembayaran, String metode, double nominalBayar)
            throws HotelException {
        if (STATUS_DIBATALKAN.equals(status)) {
            throw new HotelException("Reservasi yang sudah dibatalkan tidak dapat dibayar.");
        }
        if (pembayaran != null) {
            throw new HotelException("Reservasi " + kodeReservasi + " sudah lunas.");
        }
        Pembayaran bukti = new Pembayaran(idPembayaran, kodeReservasi, metode, hitungTotalBiaya(), nominalBayar);
        this.pembayaran = bukti;
        if (STATUS_MENUNGGU.equals(status)) {
            this.status = STATUS_TERKONFIRMASI;
        }
        return bukti;
    }

    public void checkIn() throws HotelException {
        if (!STATUS_TERKONFIRMASI.equals(status)) {
            throw new HotelException("Check-in hanya untuk reservasi berstatus Terkonfirmasi (sudah lunas).");
        }
        this.status = STATUS_CHECK_IN;
        kamar.tandaiTerisi();
    }

    public void checkOut() throws HotelException {
        if (!STATUS_CHECK_IN.equals(status)) {
            throw new HotelException("Check-out hanya untuk tamu yang sedang Check-In.");
        }
        this.status = STATUS_CHECK_OUT;
        kamar.tandaiTersedia();
    }

    public void batalkan() throws HotelException {
        if (STATUS_CHECK_IN.equals(status) || STATUS_CHECK_OUT.equals(status) || STATUS_DIBATALKAN.equals(status)) {
            throw new HotelException("Reservasi berstatus '" + status + "' tidak dapat dibatalkan.");
        }
        this.status = STATUS_DIBATALKAN;
    }

    public String getKodeReservasi() {
        return kodeReservasi;
    }

    public Tamu getTamu() {
        return tamu;
    }

    public Kamar getKamar() {
        return kamar;
    }

    public LocalDate getTanggalMasuk() {
        return tanggalMasuk;
    }

    public LocalDate getTanggalKeluar() {
        return tanggalKeluar;
    }

    public int getJumlahTamu() {
        return jumlahTamu;
    }

    public String getStatus() {
        return status;
    }

    public Pembayaran getPembayaran() {
        return pembayaran;
    }

    @Override
    public String toString() {
        return kodeReservasi + " - " + tamu.getNama() + " (Kamar " + kamar.getNomorKamar() + ")";
    }
}
