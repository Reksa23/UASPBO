package com.hotelreservation.model;

/**
 * Pilihan metode pembayaran beserta biaya administrasi masing-masing.
 */
public enum MetodePembayaran {
    TUNAI("Tunai", 0.0),
    TRANSFER_BANK("Transfer Bank", 5_000.0),
    KARTU_KREDIT("Kartu Kredit", 15_000.0);

    private final String label;
    private final double biayaAdmin;

    MetodePembayaran(String label, double biayaAdmin) {
        this.label = label;
        this.biayaAdmin = biayaAdmin;
    }

    public String getLabel() {
        return label;
    }

    public double getBiayaAdmin() {
        return biayaAdmin;
    }

    @Override
    public String toString() {
        return label;
    }
}
