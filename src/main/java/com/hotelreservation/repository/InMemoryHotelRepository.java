package com.hotelreservation.repository;

import com.hotelreservation.model.Kamar;
import com.hotelreservation.model.Reservasi;
import com.hotelreservation.model.Tamu;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Implementasi penyimpanan in-memory berbasis Java Collection Framework
 * (LinkedHashMap untuk pencarian cepat & urutan konsisten, ArrayList untuk daftar hasil).
 */
public class InMemoryHotelRepository implements HotelRepository {

    private final Map<String, Kamar> dataKamar = new LinkedHashMap<>();
    private final Map<String, Tamu> dataTamu = new LinkedHashMap<>();
    private final Map<String, Reservasi> dataReservasi = new LinkedHashMap<>();

    @Override
    public void simpanKamar(Kamar kamar) {
        dataKamar.put(normalisasi(kamar.getNomorKamar()), kamar);
    }

    @Override
    public Optional<Kamar> cariKamar(String nomorKamar) {
        if (nomorKamar == null || nomorKamar.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(dataKamar.get(normalisasi(nomorKamar)));
    }

    @Override
    public List<Kamar> ambilSemuaKamar() {
        return new ArrayList<>(dataKamar.values());
    }

    @Override
    public boolean hapusKamar(String nomorKamar) {
        if (nomorKamar == null || nomorKamar.isBlank()) {
            return false;
        }
        return dataKamar.remove(normalisasi(nomorKamar)) != null;
    }

    @Override
    public void simpanTamu(Tamu tamu) {
        dataTamu.put(normalisasi(tamu.getIdTamu()), tamu);
    }

    @Override
    public Optional<Tamu> cariTamu(String idTamu) {
        if (idTamu == null || idTamu.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(dataTamu.get(normalisasi(idTamu)));
    }

    @Override
    public List<Tamu> ambilSemuaTamu() {
        return new ArrayList<>(dataTamu.values());
    }

    @Override
    public boolean hapusTamu(String idTamu) {
        if (idTamu == null || idTamu.isBlank()) {
            return false;
        }
        return dataTamu.remove(normalisasi(idTamu)) != null;
    }

    @Override
    public void simpanReservasi(Reservasi reservasi) {
        dataReservasi.put(normalisasi(reservasi.getKodeReservasi()), reservasi);
    }

    @Override
    public Optional<Reservasi> cariReservasi(String kodeReservasi) {
        if (kodeReservasi == null || kodeReservasi.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(dataReservasi.get(normalisasi(kodeReservasi)));
    }

    @Override
    public List<Reservasi> ambilSemuaReservasi() {
        return new ArrayList<>(dataReservasi.values());
    }

    @Override
    public List<Reservasi> cariReservasiByKamar(String nomorKamar) {
        List<Reservasi> hasil = new ArrayList<>();
        if (nomorKamar == null || nomorKamar.isBlank()) {
            return hasil;
        }
        for (Reservasi reservasi : dataReservasi.values()) {
            if (reservasi.getKamar().getNomorKamar().equalsIgnoreCase(nomorKamar.trim())) {
                hasil.add(reservasi);
            }
        }
        return hasil;
    }

    private String normalisasi(String kunci) {
        return kunci.trim().toUpperCase(Locale.ROOT);
    }
}
