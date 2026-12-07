package com.hotelreservation.model;

import com.hotelreservation.exception.ValidasiInputException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Subclass Kamar bertipe Standard dengan opsi tambahan sarapan pagi.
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
        super(nomorKamar, lantai, hargaDasar, kapasitas);
        this.termasukSarapan = termasukSarapan;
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
        List<String> fasilitas = new ArrayList<>();
        fasilitas.add("AC");
        fasilitas.add("Wi-Fi");
        fasilitas.add("TV LED");
        fasilitas.add("Shower Air Hangat");
        if (termasukSarapan) {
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
