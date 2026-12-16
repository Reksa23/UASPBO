package model;

/**
 * Kontrak interface untuk entitas yang memiliki perhitungan tagihan (Soal 2b).
 */
public interface Billable {

    double hitungTotalBiaya();

    String getDeskripsiTagihan();
}
