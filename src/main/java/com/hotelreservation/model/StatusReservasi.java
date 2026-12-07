package com.hotelreservation.model;

/**
 * Status siklus hidup transaksi reservasi kamar.
 */
public enum StatusReservasi {
    MENUNGGU_PEMBAYARAN("Menunggu Pembayaran"),
    TERKONFIRMASI("Terkonfirmasi"),
    CHECK_IN("Check-In"),
    CHECK_OUT("Check-Out"),
    DIBATALKAN("Dibatalkan");

    private final String label;

    StatusReservasi(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
