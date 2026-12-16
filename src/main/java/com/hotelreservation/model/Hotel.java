package com.hotelreservation.model;

import com.hotelreservation.exception.HotelException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Entitas Hotel yang mengelola koleksi kamar (Aggregation: Hotel o-- Kamar).
 */
public class Hotel {

    private final String namaHotel;
    private final String alamat;
    private final List<Kamar> daftarKamar = new ArrayList<>();

    public Hotel(String namaHotel, String alamat) {
        this.namaHotel = namaHotel;
        this.alamat = alamat;
    }

    public void tambahKamar(Kamar kamar) throws HotelException {
        if (kamar == null) {
            throw new HotelException("Objek kamar tidak boleh kosong.");
        }
        daftarKamar.add(kamar);
    }

    public boolean hapusKamar(String nomorKamar) {
        return daftarKamar.removeIf(k -> k.getNomorKamar().equalsIgnoreCase(nomorKamar));
    }

    public List<Kamar> cariKamarTersedia() {
        List<Kamar> hasil = new ArrayList<>();
        for (Kamar kamar : daftarKamar) {
            if (kamar.isTersedia()) {
                hasil.add(kamar);
            }
        }
        return hasil;
    }

    public double hitungOkupansi() {
        if (daftarKamar.isEmpty()) {
            return 0.0;
        }
        long tidakTersedia = daftarKamar.stream().filter(k -> !k.isTersedia()).count();
        return (tidakTersedia * 100.0) / daftarKamar.size();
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
