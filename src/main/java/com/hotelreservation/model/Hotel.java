package com.hotelreservation.model;

import com.hotelreservation.exception.ValidasiInputException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representasi properti hotel yang menaungi daftar kamar (relasi Aggregation).
 */
public class Hotel {

    private String namaHotel;
    private String alamat;
    private final List<Kamar> daftarKamar;

    public Hotel(String namaHotel, String alamat) throws ValidasiInputException {
        if (namaHotel == null || namaHotel.isBlank()) {
            throw new ValidasiInputException("Nama hotel wajib diisi.");
        }
        if (alamat == null || alamat.isBlank()) {
            throw new ValidasiInputException("Alamat hotel wajib diisi.");
        }
        this.namaHotel = namaHotel.trim();
        this.alamat = alamat.trim();
        this.daftarKamar = new ArrayList<>();
    }

    public void tambahKamar(Kamar kamar) throws ValidasiInputException {
        if (kamar == null) {
            throw new ValidasiInputException("Data kamar tidak boleh null.");
        }
        if (!daftarKamar.contains(kamar)) {
            daftarKamar.add(kamar);
        }
    }

    public boolean hapusKamar(String nomorKamar) {
        if (nomorKamar == null || nomorKamar.isBlank()) {
            return false;
        }
        return daftarKamar.removeIf(k -> k.getNomorKamar().equalsIgnoreCase(nomorKamar.trim()));
    }

    public List<Kamar> cariKamarTersedia() {
        List<Kamar> tersedia = new ArrayList<>();
        for (Kamar kamar : daftarKamar) {
            if (kamar.isTersedia()) {
                tersedia.add(kamar);
            }
        }
        return Collections.unmodifiableList(tersedia);
    }

    public double hitungOkupansi() {
        if (daftarKamar.isEmpty()) {
            return 0.0;
        }
        long terpakai = daftarKamar.stream()
                .filter(k -> k.getStatus() == StatusKamar.TERISI || k.getStatus() == StatusKamar.DIPESAN)
                .count();
        return (terpakai * 100.0) / daftarKamar.size();
    }

    public String getInfoHotel() {
        return String.format("%s - %s | Total Kamar: %d | Okupansi: %.1f%%",
                namaHotel, alamat, daftarKamar.size(), hitungOkupansi());
    }

    public String getNamaHotel() {
        return namaHotel;
    }

    public String getAlamat() {
        return alamat;
    }

    public List<Kamar> getDaftarKamar() {
        return Collections.unmodifiableList(daftarKamar);
    }
}
