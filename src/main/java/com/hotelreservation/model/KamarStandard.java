package com.hotelreservation.model;

import com.hotelreservation.exception.HotelException;

/**
 * Subclass Kamar tipe Standard dengan opsi sarapan pagi (+Rp75.000/malam).
 */
public class KamarStandard extends Kamar {

    public static final double BIAYA_SARAPAN = 75_000;

    private boolean termasukSarapan;

    public KamarStandard(String nomorKamar, int lantai, double hargaDasar, int kapasitas, boolean termasukSarapan)
            throws HotelException {
        super(nomorKamar, lantai, hargaDasar, kapasitas);
        this.termasukSarapan = termasukSarapan;
    }

    @Override
    public double hitungHargaPerMalam() {
        return getHargaDasar() + (termasukSarapan ? BIAYA_SARAPAN : 0);
    }

    @Override
    public String getTipeKamar() {
        return "Standard";
    }

    @Override
    public String getFasilitas() {
        return "AC, Wi-Fi, TV LED" + (termasukSarapan ? ", Sarapan Pagi" : "");
    }

    public boolean isTermasukSarapan() {
        return termasukSarapan;
    }

    public void setTermasukSarapan(boolean termasukSarapan) {
        this.termasukSarapan = termasukSarapan;
    }
}
