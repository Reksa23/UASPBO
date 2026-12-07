package com.hotelreservation.exception;

/**
 * Exception untuk error validasi input pengguna (field kosong, format salah,
 * tanggal tidak valid, atau kapasitas kamar terlampaui).
 */
public class ValidasiInputException extends Exception {

    private static final long serialVersionUID = 1L;

    public ValidasiInputException(String message) {
        super(message);
    }
}
