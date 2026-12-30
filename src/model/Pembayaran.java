package model;

import exception.HotelException;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Entitas Pembayaran (Komposisi dengan Reservasi).
 */
public class Pembayaran {

    public static final String METODE_TUNAI = "Tunai";
    public static final String METODE_TRANSFER = "Transfer Bank";
    public static final String METODE_KARTU = "Kartu Kredit";

    private final String idPembayaran;
    private final String kodeReservasi;
    private final String metode;
    private final double totalTagihan;
    private final double biayaAdmin;
    private final double nominalBayar;
    private final LocalDateTime tanggalBayar;

    public Pembayaran(
            String idPembayaran,
            String kodeReservasi,
            String metode,
            double totalTagihan,
            double nominalBayar) throws HotelException {
        this(idPembayaran, kodeReservasi, metode, totalTagihan, hitungBiayaAdmin(metode),
                nominalBayar, LocalDateTime.now());
    }

    private Pembayaran(
            String idPembayaran,
            String kodeReservasi,
            String metode,
            double totalTagihan,
            double biayaAdmin,
            double nominalBayar,
            LocalDateTime tanggalBayar) throws HotelException {
        if (idPembayaran == null || idPembayaran.isBlank() || kodeReservasi == null || kodeReservasi.isBlank()) {
            throw new HotelException("ID pembayaran dan kode reservasi wajib diisi.");
        }
        if (metode == null || (!METODE_TUNAI.equals(metode)
                && !METODE_TRANSFER.equals(metode)
                && !METODE_KARTU.equals(metode))) {
            throw new HotelException("Metode pembayaran tidak valid.");
        }
        if (totalTagihan < 0) {
            throw new HotelException("Total tagihan tidak boleh negatif.");
        }
        if (biayaAdmin < 0) {
            throw new HotelException("Biaya admin tidak boleh negatif.");
        }
        double totalHarusDibayar = totalTagihan + biayaAdmin;
        if (nominalBayar < totalHarusDibayar) {
            throw new HotelException("Nominal bayar kurang. Minimal: Rp" + Math.round(totalHarusDibayar));
        }
        if (tanggalBayar == null) {
            throw new HotelException("Tanggal bayar wajib diisi.");
        }
        this.idPembayaran = idPembayaran.trim();
        this.kodeReservasi = kodeReservasi.trim();
        this.metode = metode;
        this.totalTagihan = totalTagihan;
        this.biayaAdmin = biayaAdmin;
        this.nominalBayar = nominalBayar;
        this.tanggalBayar = tanggalBayar;
    }

    public static Pembayaran pulihkan(
            String idPembayaran,
            String kodeReservasi,
            String metode,
            double totalTagihan,
            double biayaAdmin,
            double nominalBayar,
            LocalDateTime tanggalBayar) throws HotelException {
        return new Pembayaran(idPembayaran, kodeReservasi, metode, totalTagihan, biayaAdmin,
                nominalBayar, tanggalBayar);
    }

    public static double hitungBiayaAdmin(String metode) {
        if (METODE_TRANSFER.equals(metode)) {
            return 5_000;
        }
        if (METODE_KARTU.equals(metode)) {
            return 15_000;
        }
        return 0;
    }

    public double hitungTotalDibayar() {
        return totalTagihan + biayaAdmin;
    }

    public double hitungKembalian() {
        return Math.max(0.0, nominalBayar - hitungTotalDibayar());
    }

    public String cetakKwitansi() {
        NumberFormat idr = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        idr.setMaximumFractionDigits(0);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        return "=== KWITANSI PEMBAYARAN ===\n"
                + "ID Pembayaran  : " + idPembayaran + "\n"
                + "Kode Reservasi : " + kodeReservasi + "\n"
                + "Tanggal Bayar  : " + tanggalBayar.format(fmt) + "\n"
                + "Metode         : " + metode + "\n"
                + "Tagihan Kamar  : " + idr.format(totalTagihan) + "\n"
                + "Biaya Admin    : " + idr.format(biayaAdmin) + "\n"
                + "Total Dibayar  : " + idr.format(hitungTotalDibayar()) + "\n"
                + "Nominal Bayar  : " + idr.format(nominalBayar) + "\n"
                + "Kembalian      : " + idr.format(hitungKembalian()) + "\n"
                + "Status         : LUNAS";
    }

    public String getIdPembayaran() {
        return idPembayaran;
    }

    public String getKodeReservasi() {
        return kodeReservasi;
    }

    public String getMetode() {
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
}
