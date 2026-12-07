package com.hotelreservation.exception;

/**
 * Exception untuk error proses pembayaran (nominal kurang, sudah lunas,
 * atau reservasi sudah dibatalkan/check-out).
 */
public class PembayaranGagalException extends Exception {

    private static final long serialVersionUID = 1L;

    public PembayaranGagalException(String message) {
        super(message);
    }
}
