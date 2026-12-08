package com.hotelreservation.model;

import com.hotelreservation.exception.ValidasiInputException;

import java.util.List;

/**
 * Subclass Kamar bertipe Suite mewah dengan tarif 1.5x, layanan butler,
 * opsi sarapan pagi, akses VIP Lounge, dan fasilitas fleksibel.
 */
public class KamarSuite extends Kamar {

    public static final double FAKTOR_SUITE = 1.50;
    public static final double BIAYA_VIP_LOUNGE = Kamar.BIAYA_VIP_LOUNGE;

    private double biayaButler;

    public KamarSuite(
            String nomorKamar,
            int lantai,
            double hargaDasar,
            int kapasitas,
            double biayaButler,
            boolean aksesLoungeVIP) throws ValidasiInputException {
        this(
                nomorKamar,
                (nomorKamar == null || nomorKamar.isBlank()) ? "" : "Suite " + nomorKamar.trim(),
                lantai,
                hargaDasar,
                kapasitas,
                biayaButler,
                false,
                aksesLoungeVIP,
                fasilitasDefault());
    }

    public KamarSuite(
            String nomorKamar,
            String namaKamar,
            int lantai,
            double hargaDasar,
            int kapasitas,
            double biayaButler,
            boolean aksesLoungeVIP,
            List<String> fasilitas) throws ValidasiInputException {
        this(nomorKamar, namaKamar, lantai, hargaDasar, kapasitas, biayaButler, false, aksesLoungeVIP, fasilitas);
    }

    public KamarSuite(
            String nomorKamar,
            String namaKamar,
            int lantai,
            double hargaDasar,
            int kapasitas,
            double biayaButler,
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
        setBiayaButler(biayaButler);
    }

    public static List<String> fasilitasDefault() {
        return List.of("AC", "Wi-Fi High-Speed", "Smart TV 55\"", "Jacuzzi", "Ruang Tamu Privat", "Layanan Butler");
    }

    @Override
    public double hitungHargaPerMalam() {
        return (getHargaDasar() * FAKTOR_SUITE)
                + biayaButler
                + hitungBiayaOpsiTambahan();
    }

    @Override
    public String getTipeKamar() {
        return "Suite";
    }

    @Override
    public List<String> getFasilitas() {
        return gabungkanFasilitasOpsi();
    }

    public double getBiayaButler() {
        return biayaButler;
    }

    public final void setBiayaButler(double biayaButler) throws ValidasiInputException {
        if (biayaButler < 0) {
            throw new ValidasiInputException("Biaya layanan butler tidak boleh negatif.");
        }
        this.biayaButler = biayaButler;
    }
}
