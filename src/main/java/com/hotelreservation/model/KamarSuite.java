package com.hotelreservation.model;

import com.hotelreservation.exception.ValidasiInputException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Subclass Kamar bertipe Suite mewah dengan tarif 1.5x, layanan butler, dan opsi VIP Lounge.
 */
public class KamarSuite extends Kamar {

    public static final double FAKTOR_SUITE = 1.50;
    public static final double BIAYA_VIP_LOUNGE = 200_000.0;

    private double biayaButler;
    private boolean aksesLoungeVIP;

    public KamarSuite(
            String nomorKamar,
            int lantai,
            double hargaDasar,
            int kapasitas,
            double biayaButler,
            boolean aksesLoungeVIP) throws ValidasiInputException {
        super(nomorKamar, lantai, hargaDasar, kapasitas);
        setBiayaButler(biayaButler);
        this.aksesLoungeVIP = aksesLoungeVIP;
    }

    @Override
    public double hitungHargaPerMalam() {
        return (getHargaDasar() * FAKTOR_SUITE)
                + biayaButler
                + (aksesLoungeVIP ? BIAYA_VIP_LOUNGE : 0.0);
    }

    @Override
    public String getTipeKamar() {
        return "Suite";
    }

    @Override
    public List<String> getFasilitas() {
        List<String> fasilitas = new ArrayList<>();
        fasilitas.add("AC");
        fasilitas.add("Wi-Fi High-Speed");
        fasilitas.add("Smart TV 55\"");
        fasilitas.add("Jacuzzi");
        fasilitas.add("Ruang Tamu Privat");
        fasilitas.add("Layanan Butler");
        if (aksesLoungeVIP) {
            fasilitas.add("Akses VIP Lounge");
        }
        return Collections.unmodifiableList(fasilitas);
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

    public boolean isAksesLoungeVIP() {
        return aksesLoungeVIP;
    }

    public void setAksesLoungeVIP(boolean aksesLoungeVIP) {
        this.aksesLoungeVIP = aksesLoungeVIP;
    }
}
