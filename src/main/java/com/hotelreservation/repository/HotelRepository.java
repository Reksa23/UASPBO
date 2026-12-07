package com.hotelreservation.repository;

import com.hotelreservation.model.Kamar;
import com.hotelreservation.model.Reservasi;
import com.hotelreservation.model.Tamu;

import java.util.List;
import java.util.Optional;

/**
 * Kontrak repository untuk menyimpan dan mengambil data Kamar, Tamu, dan Reservasi
 * agar HotelService bergantung pada abstraksi (Dependency Inversion Principle).
 */
public interface HotelRepository {

    void simpanKamar(Kamar kamar);

    Optional<Kamar> cariKamar(String nomorKamar);

    List<Kamar> ambilSemuaKamar();

    boolean hapusKamar(String nomorKamar);

    void simpanTamu(Tamu tamu);

    Optional<Tamu> cariTamu(String idTamu);

    List<Tamu> ambilSemuaTamu();

    boolean hapusTamu(String idTamu);

    void simpanReservasi(Reservasi reservasi);

    Optional<Reservasi> cariReservasi(String kodeReservasi);

    List<Reservasi> ambilSemuaReservasi();

    List<Reservasi> cariReservasiByKamar(String nomorKamar);
}
