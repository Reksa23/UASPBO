package com.hotelreservation.model;

import com.hotelreservation.exception.PembayaranGagalException;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Representasi catatan pembayaran milik satu Reservasi (relasi Composition).
 */
public class Pembayaran {

    private final String idPembayaran;
    private final String kodeReservasi;
    private final MetodePembayaran metode;
    private final double totalTagihan;
    private final double biayaAdmin;
    private final double nominalBayar;
    private final LocalDateTime tanggalBayar;
    private final boolean lunas;

    public Pembayaran(
            String idPembayaran,
            String kodeReservasi,
            MetodePembayaran metode,
            double totalTagihan,
            double nominalBayar) throws PembayaranGagalException {
        if (metode == null) {
            throw new PembayaranGagalException("Metode pembayaran wajib dipilih.");
        }
        if (totalTagihan <= 0) {
            throw new PembayaranGagalException("Total tagihan harus lebih besar dari 0.");
        }

        double admin = metode.getBiayaAdmin();
        double totalDibayar = totalTagihan + admin;

        if (nominalBayar < totalDibayar) {
            NumberFormat idr = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
            throw new PembayaranGagalException(String.format(
                    "Nominal bayar (%s) kurang dari total tagihan + admin (%s).",
                    idr.format(nominalBayar), idr.format(totalDibayar)));
        }

        this.idPembayaran = idPembayaran;
        this.kodeReservasi = kodeReservasi;
        this.metode = metode;
        this.totalTagihan = totalTagihan;
        this.biayaAdmin = admin;
        this.nominalBayar = nominalBayar;
        this.tanggalBayar = LocalDateTime.now();
        this.lunas = true;
    }

    public double hitungTotalDibayar() {
        return totalTagihan + biayaAdmin;
    }

    public double hitungKembalian() {
        return Math.max(0.0, nominalBayar - hitungTotalDibayar());
    }

    public String cetakKwitansi() {
        NumberFormat idr = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        return new StringBuilder()
                .append("=== KWITANSI PEMBAYARAN ===\n")
                .append("ID Pembayaran  : ").append(idPembayaran).append('\n')
                .append("Kode Reservasi : ").append(kodeReservasi).append('\n')
                .append("Tanggal Bayar  : ").append(tanggalBayar.format(fmt)).append('\n')
                .append("Metode         : ").append(metode.getLabel()).append('\n')
                .append("Tagihan Kamar  : ").append(idr.format(totalTagihan)).append('\n')
                .append("Biaya Admin    : ").append(idr.format(biayaAdmin)).append('\n')
                .append("Total Dibayar  : ").append(idr.format(hitungTotalDibayar())).append('\n')
                .append("Nominal Bayar  : ").append(idr.format(nominalBayar)).append('\n')
                .append("Kembalian      : ").append(idr.format(hitungKembalian())).append('\n')
                .append("Status         : ").append(lunas ? "LUNAS" : "BELUM LUNAS")
                .toString();
    }

    public String getIdPembayaran() {
        return idPembayaran;
    }

    public String getKodeReservasi() {
        return kodeReservasi;
    }

    public MetodePembayaran getMetode() {
        return metode;
    }

    public double getTotalTagihan() {
        return totalTagihan;
    }

    public double getBiayaAdmin() {
        return biayaAdmin;
    }

    public double getNominalBayar() {
        return nominalBayar;
    }

    public LocalDateTime getTanggalBayar() {
        return tanggalBayar;
    }

    public boolean isLunas() {
        return lunas;
    }
}
