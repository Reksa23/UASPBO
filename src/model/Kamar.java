package model;

import exception.HotelException;

/**
 * Kelas abstrak induk seluruh jenis kamar hotel (Soal 2a & 2b).
 */
public abstract class Kamar {

    public static final String STATUS_TERSEDIA = "Tersedia";
    public static final String STATUS_DIPESAN = "Dipesan";
    public static final String STATUS_TERISI = "Terisi";

    private String nomorKamar;
    private int lantai;
    private double hargaDasar;
    private int kapasitas;
    private String status;

    protected Kamar(String nomorKamar, int lantai, double hargaDasar, int kapasitas)
            throws HotelException {
        setNomorKamar(nomorKamar);
        setLantai(lantai);
        setHargaDasar(hargaDasar);
        setKapasitas(kapasitas);
        this.status = STATUS_TERSEDIA;
    }

    public abstract double hitungHargaPerMalam();

    public abstract String getTipeKamar();

    public abstract String getFasilitas();

    public boolean isTersedia() {
        return STATUS_TERSEDIA.equals(status);
    }

    public void tandaiDipesan() {
        this.status = STATUS_DIPESAN;
    }

    public void tandaiTerisi() {
        this.status = STATUS_TERISI;
    }

    public void tandaiTersedia() {
        this.status = STATUS_TERSEDIA;
    }

    public void pulihkanStatus(String status) throws HotelException {
        if (status == null || status.isBlank()) {
            throw new HotelException("Status kamar wajib diisi.");
        }
        String bersih = status.trim();
        if (STATUS_TERSEDIA.equalsIgnoreCase(bersih)) {
            this.status = STATUS_TERSEDIA;
        } else if (STATUS_DIPESAN.equalsIgnoreCase(bersih)) {
            this.status = STATUS_DIPESAN;
        } else if (STATUS_TERISI.equalsIgnoreCase(bersih)) {
            this.status = STATUS_TERISI;
        } else {
            throw new HotelException("Status kamar tidak valid: " + status);
        }
    }

    public String getNomorKamar() {
        return nomorKamar;
    }

    public final void setNomorKamar(String nomorKamar) throws HotelException {
        if (nomorKamar == null || nomorKamar.isBlank()) {
            throw new HotelException("Nomor kamar wajib diisi.");
        }
        this.nomorKamar = nomorKamar.trim();
    }

    public int getLantai() {
        return lantai;
    }

    public final void setLantai(int lantai) throws HotelException {
        if (lantai <= 0) {
            throw new HotelException("Lantai harus lebih dari 0.");
        }
        this.lantai = lantai;
    }

    public double getHargaDasar() {
        return hargaDasar;
    }

    public final void setHargaDasar(double hargaDasar) throws HotelException {
        if (hargaDasar <= 0) {
            throw new HotelException("Harga dasar harus lebih dari 0.");
        }
        this.hargaDasar = hargaDasar;
    }

    public int getKapasitas() {
        return kapasitas;
    }

    public final void setKapasitas(int kapasitas) throws HotelException {
        if (kapasitas <= 0) {
            throw new HotelException("Kapasitas kamar harus lebih dari 0.");
        }
        this.kapasitas = kapasitas;
    }

    public String getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "Kamar " + nomorKamar + " (" + getTipeKamar() + ") - Rp" + Math.round(hitungHargaPerMalam());
    }
}
