package model;

import exception.HotelException;

/**
 * Subkelas Kamar tipe VIP dengan tarif 1,5x harga dasar dan fasilitas ruang tamu.
 */
public class KamarVIP extends Kamar {

    public static final double FAKTOR_VIP = 1.5;

    public KamarVIP(String nomorKamar, int lantai, double hargaDasar, int kapasitas)
            throws HotelException {
        super(nomorKamar, lantai, hargaDasar, kapasitas);
    }

    @Override
    public double hitungHargaPerMalam() {
        return getHargaDasar() * FAKTOR_VIP;
    }

    @Override
    public String getTipeKamar() {
        return "VIP";
    }

    @Override
    public String getFasilitas() {
        return "AC, Wi-Fi, TV Pintar, Ruang Tamu";
    }
}
