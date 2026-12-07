package com.hotelreservation.model;

import com.hotelreservation.exception.ValidasiInputException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Subclass Kamar bertipe Standard dengan opsi tambahan sarapan pagi dan fasilitas fleksibel.
 */
public class KamarStandard extends Kamar {

    public static final double BIAYA_SARAPAN = 75_000.0;

    private boolean termasukSarapan;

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
        super(
                nomorKamar,
                namaKamar,
                lantai,
                hargaDasar,
                kapasitas,
                (fasilitas == null || fasilitas.isEmpty()) ? fasilitasDefault() : fasilitas);
        this.termasukSarapan = termasukSarapan;
    }

    public static List<String> fasilitasDefault() {
        return List.of("AC", "Wi-Fi", "TV LED", "Shower Air Hangat");
    }

    @Override
    public double hitungHargaPerMalam() {
        return getHargaDasar() + (termasukSarapan ? BIAYA_SARAPAN : 0.0);
    }

    @Override
    public String getTipeKamar() {
        return "Standard";
    }

    @Override
    public List<String> getFasilitas() {
        List<String> fasilitas = new ArrayList<>(getFasilitasDasar());
        if (termasukSarapan && fasilitas.stream().noneMatch(f -> f.equalsIgnoreCase("Sarapan Pagi"))) {
            fasilitas.add("Sarapan Pagi");
        }
        return Collections.unmodifiableList(fasilitas);
    }

    public boolean isTermasukSarapan() {
        return termasukSarapan;
    }

    public void setTermasukSarapan(boolean termasukSarapan) {
        this.termasukSarapan = termasukSarapan;
    }
}
