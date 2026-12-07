package com.hotelreservation.model;

import com.hotelreservation.exception.ValidasiInputException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Subclass Kamar bertipe Suite mewah dengan tarif 1.5x, layanan butler,
 * opsi VIP Lounge, dan fasilitas fleksibel.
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
        this(
                nomorKamar,
                (nomorKamar == null || nomorKamar.isBlank()) ? "" : "Suite " + nomorKamar.trim(),
                lantai,
                hargaDasar,
                kapasitas,
                biayaButler,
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
        super(
                nomorKamar,
                namaKamar,
                lantai,
                hargaDasar,
                kapasitas,
                (fasilitas == null || fasilitas.isEmpty()) ? fasilitasDefault() : fasilitas);
        setBiayaButler(biayaButler);
        this.aksesLoungeVIP = aksesLoungeVIP;
    }

    public static List<String> fasilitasDefault() {
        return List.of("AC", "Wi-Fi High-Speed", "Smart TV 55\"", "Jacuzzi", "Ruang Tamu Privat", "Layanan Butler");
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
        List<String> fasilitas = new ArrayList<>(getFasilitasDasar());
        if (aksesLoungeVIP && fasilitas.stream().noneMatch(f -> f.equalsIgnoreCase("Akses VIP Lounge"))) {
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
