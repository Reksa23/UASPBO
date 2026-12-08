package com.hotelreservation.model;

import com.hotelreservation.exception.ValidasiInputException;

import java.util.List;

/**
 * Subclass Kamar fleksibel untuk tipe kamar kustom (seperti Deluxe, Executive,
 * Family, Penthouse, atau kategori baru lainnya) dengan daftar fasilitas dinamis
 * serta opsi tambahan sarapan pagi dan akses VIP Lounge.
 */
public class KamarKustom extends Kamar {

    private String tipeKamar;
    private double biayaTambahan;

    public KamarKustom(
            String nomorKamar,
            String namaKamar,
            String tipeKamar,
            int lantai,
            double hargaDasar,
            int kapasitas,
            double biayaTambahan,
            List<String> fasilitas) throws ValidasiInputException {
        this(nomorKamar, namaKamar, tipeKamar, lantai, hargaDasar, kapasitas, biayaTambahan, false, false, fasilitas);
    }

    public KamarKustom(
            String nomorKamar,
            String namaKamar,
            String tipeKamar,
            int lantai,
            double hargaDasar,
            int kapasitas,
            double biayaTambahan,
            boolean termasukSarapan,
            boolean aksesLoungeVIP,
            List<String> fasilitas) throws ValidasiInputException {
        super(
                nomorKamar,
                namaKamar,
                lantai,
                hargaDasar,
                kapasitas,
                termasukSarapan,
                aksesLoungeVIP,
                (fasilitas == null || fasilitas.isEmpty()) ? fasilitasDefault() : fasilitas);
        setTipeKamar(tipeKamar);
        setBiayaTambahan(biayaTambahan);
    }

    public static List<String> fasilitasDefault() {
        return List.of("AC", "Wi-Fi High-Speed", "Smart TV", "Balkon Pribadi", "Mini Bar");
    }

    @Override
    public double hitungHargaPerMalam() {
        return getHargaDasar() + biayaTambahan + hitungBiayaOpsiTambahan();
    }

    @Override
    public String getTipeKamar() {
        return tipeKamar;
    }

    @Override
    public List<String> getFasilitas() {
        return gabungkanFasilitasOpsi();
    }

    public final void setTipeKamar(String tipeKamar) throws ValidasiInputException {
        if (tipeKamar == null || tipeKamar.isBlank()) {
            throw new ValidasiInputException("Tipe kamar wajib diisi.");
        }
        this.tipeKamar = tipeKamar.trim();
    }

    public double getBiayaTambahan() {
        return biayaTambahan;
    }

    public final void setBiayaTambahan(double biayaTambahan) throws ValidasiInputException {
        if (biayaTambahan < 0) {
            throw new ValidasiInputException("Biaya tambahan kamar tidak boleh negatif.");
        }
        this.biayaTambahan = biayaTambahan;
    }
}
