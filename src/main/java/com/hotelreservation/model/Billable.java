package com.hotelreservation.model;

/**
 * Kontrak interface bagi entitas yang memiliki perhitungan tagihan dan deskripsi biaya.
 */
public interface Billable {

    double hitungTotalBiaya();

    String getDeskripsiTagihan();
}
