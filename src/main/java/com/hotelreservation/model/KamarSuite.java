package com.hotelreservation.model;

import com.hotelreservation.exception.HotelException;

/**
 * Subclass Kamar tipe Suite dengan tarif dasar 1.5x, layanan butler,
 * dan opsi akses VIP Lounge (+Rp200.000/malam).
 */
public class KamarSuite extends Kamar {

    public static final double FAKTOR_SUITE = 1.5;
    public static final double BIAYA_VIP_LOUNGE = 200_000;

    private double biayaButler;
    private boolean aksesLoungeVIP;

    public KamarSuite(
            String nomorKamar,
            int lantai,
            double hargaDasar,
            int kapasitas,
            double biayaButler,
            boolean aksesLoungeVIP) throws HotelException {
        super(nomorKamar, lantai, hargaDasar, kapasitas);
        setBiayaButler(biayaButler);
        this.aksesLoungeVIP = aksesLoungeVIP;
    }

    @Override
    public double hitungHargaPerMalam() {
        return (getHargaDasar() * FAKTOR_SUITE) + biayaButler + (aksesLoungeVIP ? BIAYA_VIP_LOUNGE : 0);
    }

    @Override
    public String getTipeKamar() {
        return "Suite";
    }

    @Override
    public String getFasilitas() {
        return "AC, Wi-Fi, Smart TV, Jacuzzi, Butler" + (aksesLoungeVIP ? ", VIP Lounge" : "");
    }

    public double getBiayaButler() {
        return biayaButler;
    }

    public final void setBiayaButler(double biayaButler) throws HotelException {
        if (biayaButler < 0) {
            throw new HotelException("Biaya butler tidak boleh negatif.");
        }
        this.biayaButler = biayaButler;
    }

    public boolean isAksesLoungeVIP() {
        return aksesLoungeVIP;
    }

    public void setAksesLoungeVIP(boolean aksesLoungeVIP) {
        this.aksesLoungeVIP = aksesLoungeVIP;
    }
}
