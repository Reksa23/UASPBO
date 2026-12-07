package com.hotelreservation.model;

/**
 * Status operasional kamar hotel.
 */
public enum StatusKamar {
    TERSEDIA("Tersedia"),
    DIPESAN("Dipesan"),
    TERISI("Terisi");

    private final String label;

    StatusKamar(String label) {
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
