package model;

/**
 * Kontrak antarmuka untuk entitas yang memiliki perhitungan tagihan (Soal 2b).
 */
public interface HitungBiaya {

    double hitungTotalBiaya();

    String getDeskripsiTagihan();
}
