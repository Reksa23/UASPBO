package com.hotelreservation.model;

import com.hotelreservation.exception.KamarTidakTersediaException;
import com.hotelreservation.exception.ValidasiInputException;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Abstract class induk untuk seluruh tipe kamar hotel.
 * Menerapkan enkapsulasi atribut dan method abstrak untuk runtime polymorphism.
 */
public abstract class Kamar {

    private String nomorKamar;
    private int lantai;
    private double hargaDasar;
    private int kapasitas;
    private StatusKamar status;

    protected Kamar(String nomorKamar, int lantai, double hargaDasar, int kapasitas)
            throws ValidasiInputException {
        setNomorKamar(nomorKamar);
        setLantai(lantai);
        setHargaDasar(hargaDasar);
        setKapasitas(kapasitas);
        this.status = StatusKamar.TERSEDIA;
    }

    public abstract double hitungHargaPerMalam();

    public abstract String getTipeKamar();

    public abstract List<String> getFasilitas();

    public boolean isTersedia() {
        return status == StatusKamar.TERSEDIA;
    }

    public void tandaiDipesan() throws KamarTidakTersediaException {
        if (status != StatusKamar.TERSEDIA) {
            throw new KamarTidakTersediaException(
                    "Kamar " + nomorKamar + " tidak tersedia (status: " + status.getLabel() + ").");
        }
        this.status = StatusKamar.DIPESAN;
    }

    public void tandaiTerisi() throws KamarTidakTersediaException {
        if (status == StatusKamar.TERISI) {
            throw new KamarTidakTersediaException("Kamar " + nomorKamar + " sedang terisi.");
        }
        this.status = StatusKamar.TERISI;
    }

    public void tandaiTersedia() {
        this.status = StatusKamar.TERSEDIA;
    }

    public String getRingkasan() {
        NumberFormat idr = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        return String.format("[%s] Kamar %s (Lt.%d, Maks %d org) - %s/malam [%s]",
                getTipeKamar(), nomorKamar, lantai, kapasitas,
                idr.format(hitungHargaPerMalam()), status.getLabel());
    }

    public String getNomorKamar() {
        return nomorKamar;
    }

    public final void setNomorKamar(String nomorKamar) throws ValidasiInputException {
        if (nomorKamar == null || nomorKamar.isBlank()) {
            throw new ValidasiInputException("Nomor kamar wajib diisi.");
        }
        this.nomorKamar = nomorKamar.trim().toUpperCase(Locale.ROOT);
    }

    public int getLantai() {
        return lantai;
    }

    public final void setLantai(int lantai) throws ValidasiInputException {
        if (lantai <= 0) {
            throw new ValidasiInputException("Lantai kamar harus lebih besar dari 0.");
        }
        this.lantai = lantai;
    }

    public double getHargaDasar() {
        return hargaDasar;
    }

    public final void setHargaDasar(double hargaDasar) throws ValidasiInputException {
        if (hargaDasar <= 0) {
            throw new ValidasiInputException("Harga dasar kamar harus lebih besar dari 0.");
        }
        this.hargaDasar = hargaDasar;
    }

    public int getKapasitas() {
        return kapasitas;
    }

    public final void setKapasitas(int kapasitas) throws ValidasiInputException {
        if (kapasitas <= 0 || kapasitas > 10) {
            throw new ValidasiInputException("Kapasitas kamar harus antara 1 sampai 10 orang.");
        }
        this.kapasitas = kapasitas;
    }

    public StatusKamar getStatus() {
        return status;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Kamar other)) {
            return false;
        }
        return Objects.equals(nomorKamar, other.nomorKamar);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nomorKamar);
    }

    @Override
    public String toString() {
        return getRingkasan();
    }
}
