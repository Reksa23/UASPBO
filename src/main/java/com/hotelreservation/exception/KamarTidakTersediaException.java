package com.hotelreservation.exception;

/**
 * Exception untuk error ketersediaan kamar, jadwal bentrok, nomor kamar duplikat,
 * atau aksi yang melanggar status kamar/reservasi saat ini.
 */
public class KamarTidakTersediaException extends Exception {

    private static final long serialVersionUID = 1L;

    public KamarTidakTersediaException(String message) {
        super(message);
    }
}
