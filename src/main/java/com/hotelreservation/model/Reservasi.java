package com.hotelreservation.model;

import com.hotelreservation.exception.HotelException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Entitas Reservasi:
 * - Realization: implements Billable
 * - Association: merujuk ke Tamu & Kamar
 * - Composition: menciptakan dan memiliki Pembayaran
 */
public class Reservasi implements Billable {

    public static final String STATUS_MENUNGGU = "Menunggu Bayar";
    public static final String STATUS_TERKONFIRMASI = "Terkonfirmasi";
    public static final String STATUS_CHECK_IN = "Check-In";
    public static final String STATUS_CHECK_OUT = "Check-Out";
    public static final String STATUS_DIBATALKAN = "Dibatalkan";

    private final String kodeReservasi;
    private final Tamu tamu;
    private final Kamar kamar;
    private final LocalDate tanggalCheckIn;
    private final LocalDate tanggalCheckOut;
    private final int jumlahTamu;
    private String status;
    private Pembayaran pembayaran;

    public Reservasi(
            String kodeReservasi,
            Tamu tamu,
            Kamar kamar,
            LocalDate tanggalCheckIn,
            LocalDate tanggalCheckOut,
            int jumlahTamu) throws HotelException {
        if (kodeReservasi == null || kodeReservasi.isBlank() || tamu == null || kamar == null) {
            throw new HotelException("Kode reservasi, tamu, dan kamar wajib diisi.");
        }
        if (tanggalCheckIn == null || tanggalCheckOut == null || !tanggalCheckOut.isAfter(tanggalCheckIn)) {
            throw new HotelException("Tanggal check-out harus setelah check-in.");
        }
        if (jumlahTamu < 1 || jumlahTamu > kamar.getKapasitas()) {
            throw new HotelException("Jumlah tamu harus antara 1 s.d. " + kamar.getKapasitas() + " orang.");
        }
        this.kodeReservasi = kodeReservasi.trim();
        this.tamu = tamu;
        this.kamar = kamar;
        this.tanggalCheckIn = tanggalCheckIn;
        this.tanggalCheckOut = tanggalCheckOut;
        this.jumlahTamu = jumlahTamu;
        this.status = STATUS_MENUNGGU;
    }

    public long hitungJumlahMalam() {
        return ChronoUnit.DAYS.between(tanggalCheckIn, tanggalCheckOut);
    }

    public double hitungBiayaKamar() {
        // Runtime polymorphism: memanggil override hitungHargaPerMalam() sesuai tipe kamar nyata
        return kamar.hitungHargaPerMalam() * hitungJumlahMalam();
    }

    public double hitungDiskon() {
        return hitungBiayaKamar() * tamu.getDiskonMember();
    }

    @Override
    public double hitungTotalBiaya() {
        return hitungBiayaKamar() - hitungDiskon();
    }

    @Override
    public String getDeskripsiTagihan() {
        return "Kamar " + kamar.getNomorKamar() + " (" + kamar.getTipeKamar() + ") x " + hitungJumlahMalam() + " malam";
    }

    public boolean isBentrokDengan(LocalDate checkInBaru, LocalDate checkOutBaru) {
        if (STATUS_CHECK_OUT.equals(status) || STATUS_DIBATALKAN.equals(status)) {
            return false;
        }
        return checkInBaru.isBefore(tanggalCheckOut) && checkOutBaru.isAfter(tanggalCheckIn);
    }

    public Pembayaran prosesPembayaran(String idPembayaran, String metode, double nominalBayar)
            throws HotelException {
        if (STATUS_DIBATALKAN.equals(status)) {
            throw new HotelException("Reservasi yang sudah dibatalkan tidak dapat dibayar.");
        }
        if (pembayaran != null) {
            throw new HotelException("Reservasi " + kodeReservasi + " sudah lunas.");
        }
        // Composition: objek Pembayaran diciptakan langsung di dalam Reservasi
        Pembayaran bukti = new Pembayaran(idPembayaran, kodeReservasi, metode, hitungTotalBiaya(), nominalBayar);
        this.pembayaran = bukti;
        if (STATUS_MENUNGGU.equals(status)) {
            this.status = STATUS_TERKONFIRMASI;
        }
        return bukti;
    }

    public void checkIn() throws HotelException {
        if (!STATUS_TERKONFIRMASI.equals(status)) {
            throw new HotelException("Check-in hanya bisa dilakukan untuk reservasi berstatus Terkonfirmasi (sudah lunas).");
        }
        this.status = STATUS_CHECK_IN;
        kamar.tandaiTerisi();
    }

    public void checkOut() throws HotelException {
        if (!STATUS_CHECK_IN.equals(status)) {
            throw new HotelException("Check-out hanya bisa dilakukan untuk tamu yang sedang Check-In.");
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

    public LocalDate getTanggalCheckIn() {
        return tanggalCheckIn;
    }

    public LocalDate getTanggalCheckOut() {
        return tanggalCheckOut;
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
