package com.hotelreservation.model;

import com.hotelreservation.exception.KamarTidakTersediaException;
import com.hotelreservation.exception.PembayaranGagalException;
import com.hotelreservation.exception.ValidasiInputException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Transaksi reservasi kamar yang menghubungkan Tamu dan Kamar (Association),
 * memiliki Pembayaran (Composition 0..1), serta mengimplementasikan Billable.
 */
public class Reservasi implements Billable {

    private final String kodeReservasi;
    private final Tamu tamu;
    private final Kamar kamar;
    private final LocalDate tanggalCheckIn;
    private final LocalDate tanggalCheckOut;
    private final int jumlahTamu;
    private StatusReservasi status;
    private Pembayaran pembayaran;

    public Reservasi(
            String kodeReservasi,
            Tamu tamu,
            Kamar kamar,
            LocalDate tanggalCheckIn,
            LocalDate tanggalCheckOut,
            int jumlahTamu) throws ValidasiInputException {
        if (kodeReservasi == null || kodeReservasi.isBlank()) {
            throw new ValidasiInputException("Kode reservasi wajib diisi.");
        }
        if (tamu == null || kamar == null) {
            throw new ValidasiInputException("Tamu dan kamar wajib dipilih.");
        }
        if (tanggalCheckIn == null || tanggalCheckOut == null || !tanggalCheckOut.isAfter(tanggalCheckIn)) {
            throw new ValidasiInputException("Tanggal check-out harus setelah tanggal check-in.");
        }
        if (jumlahTamu <= 0) {
            throw new ValidasiInputException("Jumlah tamu minimal 1 orang.");
        }
        if (jumlahTamu > kamar.getKapasitas()) {
            throw new ValidasiInputException(String.format(
                    "Jumlah tamu (%d) melebihi kapasitas kamar %s (%d orang).",
                    jumlahTamu, kamar.getNomorKamar(), kamar.getKapasitas()));
        }

        this.kodeReservasi = kodeReservasi.trim();
        this.tamu = tamu;
        this.kamar = kamar;
        this.tanggalCheckIn = tanggalCheckIn;
        this.tanggalCheckOut = tanggalCheckOut;
        this.jumlahTamu = jumlahTamu;
        this.status = StatusReservasi.MENUNGGU_PEMBAYARAN;
    }

    public long hitungJumlahMalam() {
        return ChronoUnit.DAYS.between(tanggalCheckIn, tanggalCheckOut);
    }

    /**
     * Memanggil hitungHargaPerMalam() secara polimorfik ke KamarStandard atau KamarSuite.
     */
    public double hitungBiayaKamar() {
        return kamar.hitungHargaPerMalam() * hitungJumlahMalam();
    }

    public double hitungDiskon() {
        return Math.round(hitungBiayaKamar() * tamu.getDiskonMember());
    }

    @Override
    public double hitungTotalBiaya() {
        return hitungBiayaKamar() - hitungDiskon();
    }

    @Override
    public String getDeskripsiTagihan() {
        return String.format("%s - Kamar %s (%s) x %d malam",
                kodeReservasi, kamar.getNomorKamar(), kamar.getTipeKamar(), hitungJumlahMalam());
    }

    /**
     * Menciptakan objek Pembayaran yang siklus hidupnya terikat pada Reservasi (Composition).
     */
    public Pembayaran prosesPembayaran(String idPembayaran, MetodePembayaran metode, double nominalBayar)
            throws PembayaranGagalException {
        if (status == StatusReservasi.DIBATALKAN || status == StatusReservasi.CHECK_OUT) {
            throw new PembayaranGagalException(
                    "Tidak dapat membayar reservasi berstatus " + status.getLabel() + ".");
        }
        if (pembayaran != null && pembayaran.isLunas()) {
            throw new PembayaranGagalException(
                    "Reservasi " + kodeReservasi + " sudah dibayar lunas.");
        }
        Pembayaran bukti = new Pembayaran(idPembayaran, kodeReservasi, metode, hitungTotalBiaya(), nominalBayar);
        this.pembayaran = bukti;
        if (status == StatusReservasi.MENUNGGU_PEMBAYARAN) {
            this.status = StatusReservasi.TERKONFIRMASI;
        }
        return bukti;
    }

    public void checkIn() throws KamarTidakTersediaException {
        if (status != StatusReservasi.TERKONFIRMASI) {
            throw new KamarTidakTersediaException(
                    "Check-In hanya bisa dilakukan jika status Terkonfirmasi (saat ini: "
                            + status.getLabel() + ").");
        }
        kamar.tandaiTerisi();
        this.status = StatusReservasi.CHECK_IN;
    }

    public void checkOut() throws KamarTidakTersediaException {
        if (status != StatusReservasi.CHECK_IN) {
            throw new KamarTidakTersediaException(
                    "Check-Out hanya bisa dilakukan jika status Check-In (saat ini: "
                            + status.getLabel() + ").");
        }
        kamar.tandaiTersedia();
        this.status = StatusReservasi.CHECK_OUT;
    }

    public void batalkan() throws KamarTidakTersediaException {
        if (status != StatusReservasi.MENUNGGU_PEMBAYARAN && status != StatusReservasi.TERKONFIRMASI) {
            throw new KamarTidakTersediaException(
                    "Reservasi berstatus " + status.getLabel() + " tidak dapat dibatalkan.");
        }
        this.status = StatusReservasi.DIBATALKAN;
    }

    public boolean isBentrokDengan(LocalDate checkInBaru, LocalDate checkOutBaru) {
        if (status == StatusReservasi.DIBATALKAN || status == StatusReservasi.CHECK_OUT) {
            return false;
        }
        return checkInBaru.isBefore(tanggalCheckOut) && checkOutBaru.isAfter(tanggalCheckIn);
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

    public StatusReservasi getStatus() {
        return status;
    }

    public Pembayaran getPembayaran() {
        return pembayaran;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Reservasi other)) {
            return false;
        }
        return Objects.equals(kodeReservasi, other.kodeReservasi);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kodeReservasi);
    }

    @Override
    public String toString() {
        return String.format("%s | %s | Kamar %s (%s s.d. %s) [%s]",
                kodeReservasi, tamu.getNama(), kamar.getNomorKamar(),
                tanggalCheckIn, tanggalCheckOut, status.getLabel());
    }
}
