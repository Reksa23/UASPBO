package com.hotelreservation.model;

import com.hotelreservation.exception.KamarTidakTersediaException;
import com.hotelreservation.exception.ValidasiInputException;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * Abstract class induk untuk seluruh tipe kamar hotel.
 * Menerapkan enkapsulasi atribut dan method abstrak untuk runtime polymorphism.
 */
public abstract class Kamar {

    public static final double BIAYA_SARAPAN = 75_000.0;
    public static final double BIAYA_VIP_LOUNGE = 200_000.0;

    private String nomorKamar;
    private String namaKamar;
    private int lantai;
    private double hargaDasar;
    private int kapasitas;
    private boolean termasukSarapan;
    private boolean aksesLoungeVIP;
    private final List<String> daftarFasilitas = new ArrayList<>();
    private StatusKamar status;

    protected Kamar(String nomorKamar, int lantai, double hargaDasar, int kapasitas)
            throws ValidasiInputException {
        setNomorKamar(nomorKamar);
        setNamaKamar("Kamar " + this.nomorKamar);
        setLantai(lantai);
        setHargaDasar(hargaDasar);
        setKapasitas(kapasitas);
        this.status = StatusKamar.TERSEDIA;
    }

    protected Kamar(
            String nomorKamar,
            String namaKamar,
            int lantai,
            double hargaDasar,
            int kapasitas,
            List<String> fasilitas) throws ValidasiInputException {
        this(nomorKamar, namaKamar, lantai, hargaDasar, kapasitas, false, false, fasilitas);
    }

    protected Kamar(
            String nomorKamar,
            String namaKamar,
            int lantai,
            double hargaDasar,
            int kapasitas,
            boolean termasukSarapan,
            boolean aksesLoungeVIP,
            List<String> fasilitas) throws ValidasiInputException {
        setNomorKamar(nomorKamar);
        setNamaKamar(namaKamar);
        setLantai(lantai);
        setHargaDasar(hargaDasar);
        setKapasitas(kapasitas);
        setTermasukSarapan(termasukSarapan);
        setAksesLoungeVIP(aksesLoungeVIP);
        setDaftarFasilitas(fasilitas);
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
        return String.format("[%s] %s - Kamar %s (Lt.%d, Maks %d org) - %s/malam [%s]",
                getTipeKamar(), namaKamar, nomorKamar, lantai, kapasitas,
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

    public String getNamaKamar() {
        return namaKamar;
    }

    public final void setNamaKamar(String namaKamar) throws ValidasiInputException {
        if (namaKamar == null || namaKamar.isBlank()) {
            throw new ValidasiInputException("Nama kamar wajib diisi.");
        }
        this.namaKamar = namaKamar.trim();
    }

    protected List<String> getFasilitasDasar() {
        return Collections.unmodifiableList(daftarFasilitas);
    }

    protected List<String> gabungkanFasilitasOpsi() {
        List<String> fasilitas = new ArrayList<>(daftarFasilitas);
        if (termasukSarapan && fasilitas.stream().noneMatch(f -> f.equalsIgnoreCase("Sarapan Pagi"))) {
            fasilitas.add("Sarapan Pagi");
        }
        if (aksesLoungeVIP && fasilitas.stream().noneMatch(f -> f.equalsIgnoreCase("Akses VIP Lounge"))) {
            fasilitas.add("Akses VIP Lounge");
        }
        return Collections.unmodifiableList(fasilitas);
    }

    protected double hitungBiayaOpsiTambahan() {
        return (termasukSarapan ? BIAYA_SARAPAN : 0.0)
                + (aksesLoungeVIP ? BIAYA_VIP_LOUNGE : 0.0);
    }

    public boolean isTermasukSarapan() {
        return termasukSarapan;
    }

    public final void setTermasukSarapan(boolean termasukSarapan) {
        this.termasukSarapan = termasukSarapan;
    }

    public boolean isAksesLoungeVIP() {
        return aksesLoungeVIP;
    }

    public final void setAksesLoungeVIP(boolean aksesLoungeVIP) {
        this.aksesLoungeVIP = aksesLoungeVIP;
    }

    public final void setDaftarFasilitas(List<String> fasilitas) throws ValidasiInputException {
        Set<String> seenLower = new LinkedHashSet<>();
        List<String> bersih = new ArrayList<>();
        if (fasilitas != null) {
            for (String item : fasilitas) {
                if (item != null && !item.isBlank()) {
                    String rapi = item.trim();
                    if (seenLower.add(rapi.toLowerCase(Locale.ROOT))) {
                        bersih.add(rapi);
                    }
                }
            }
        }
        if (bersih.isEmpty()) {
            throw new ValidasiInputException("Minimal 1 fasilitas kamar wajib diisi.");
        }
        this.daftarFasilitas.clear();
        this.daftarFasilitas.addAll(bersih);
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
        if (kapasitas <= 0) {
            throw new ValidasiInputException("Kapasitas kamar harus lebih besar dari 0.");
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
