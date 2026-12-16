package com.hotelreservation.exception;

/**
 * Custom exception tunggal untuk menangani kesalahan validasi input
 * dan aturan bisnis sistem reservasi hotel (Soal 2b).
 */
public class HotelException extends Exception {

    private static final long serialVersionUID = 1L;

    public HotelException(String message) {
        super(message);
    }
}
