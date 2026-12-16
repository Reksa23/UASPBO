package model;

import exception.HotelException;

/**
 * Subclass Kamar tipe Suite dengan tarif 1.5x harga dasar dan fasilitas ruang tamu.
 */
public class KamarSuite extends Kamar {

    public static final double FAKTOR_SUITE = 1.5;

    public KamarSuite(String nomorKamar, int lantai, double hargaDasar, int kapasitas)
            throws HotelException {
        super(nomorKamar, lantai, hargaDasar, kapasitas);
    }

    @Override
    public double hitungHargaPerMalam() {
        return getHargaDasar() * FAKTOR_SUITE;
    }

    @Override
    public String getTipeKamar() {
        return "Suite";
    }

    @Override
    public String getFasilitas() {
        return "AC, Wi-Fi, Smart TV, Ruang Tamu";
    }
}
