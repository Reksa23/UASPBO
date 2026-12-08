package com.hotelreservation.model;

import com.hotelreservation.exception.ValidasiInputException;

import java.util.List;

/**
 * Subclass Kamar bertipe Standard dengan opsi tambahan sarapan pagi,
 * akses VIP Lounge, serta daftar fasilitas fleksibel.
 */
public class KamarStandard extends Kamar {

    public static final double BIAYA_SARAPAN = Kamar.BIAYA_SARAPAN;

    public KamarStandard(
            String nomorKamar,
            int lantai,
            double hargaDasar,
            int kapasitas,
            boolean termasukSarapan) throws ValidasiInputException {
        this(
                nomorKamar,
                (nomorKamar == null || nomorKamar.isBlank()) ? "" : "Standard " + nomorKamar.trim(),
                lantai,
                hargaDasar,
                kapasitas,
                termasukSarapan,
                false,
                fasilitasDefault());
    }

    public KamarStandard(
            String nomorKamar,
            String namaKamar,
            int lantai,
            double hargaDasar,
            int kapasitas,
            boolean termasukSarapan,
            List<String> fasilitas) throws ValidasiInputException {
        this(nomorKamar, namaKamar, lantai, hargaDasar, kapasitas, termasukSarapan, false, fasilitas);
    }

    public KamarStandard(
            String nomorKamar,
            String namaKamar,
            int lantai,
            double hargaDasar,
            int kapasitas,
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
    }

    public static List<String> fasilitasDefault() {
        return List.of("AC", "Wi-Fi", "TV LED", "Shower Air Hangat");
    }

    @Override
    public double hitungHargaPerMalam() {
        return getHargaDasar() + hitungBiayaOpsiTambahan();
    }

    @Override
    public String getTipeKamar() {
        return "Standard";
    }

    @Override
    public List<String> getFasilitas() {
        return gabungkanFasilitasOpsi();
    }
}
