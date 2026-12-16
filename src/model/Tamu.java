package model;

import exception.HotelException;

/**
 * Entitas Tamu dengan enkapsulasi ketat serta perhitungan diskon keanggotaan.
 */
public class Tamu {

    public static final String JENIS_REGULER = "Reguler";
    public static final String JENIS_MEMBER = "Member";
    public static final String JENIS_VIP = "VIP";

    private final String idTamu;
    private String nama;
    private String nomorKtp;
    private String email;
    private String jenisAnggota;

    public Tamu(String idTamu, String nama, String nomorKtp, String email, String jenisAnggota)
            throws HotelException {
        if (idTamu == null || idTamu.isBlank()) {
            throw new HotelException("ID tamu wajib diisi.");
        }
        this.idTamu = idTamu.trim();
        setNama(nama);
        setNomorKtp(nomorKtp);
        setEmail(email);
        setJenisAnggota(jenisAnggota);
    }

    public double getDiskonAnggota() {
        if (JENIS_VIP.equalsIgnoreCase(jenisAnggota)) {
            return 0.20;
        }
        if (JENIS_MEMBER.equalsIgnoreCase(jenisAnggota)) {
            return 0.10;
        }
        return 0.0;
    }

    public String getIdTamu() {
        return idTamu;
    }

    public String getNama() {
        return nama;
    }

    public final void setNama(String nama) throws HotelException {
        if (nama == null || nama.isBlank()) {
            throw new HotelException("Nama tamu wajib diisi.");
        }
        this.nama = nama.trim();
    }

    public String getNomorKtp() {
        return nomorKtp;
    }

    public final void setNomorKtp(String nomorKtp) throws HotelException {
        if (nomorKtp == null || nomorKtp.trim().length() < 8) {
            throw new HotelException("Nomor KTP minimal 8 karakter.");
        }
        this.nomorKtp = nomorKtp.trim();
    }

    public String getEmail() {
        return email;
    }

    public final void setEmail(String email) throws HotelException {
        if (email == null || !email.contains("@")) {
            throw new HotelException("Email harus mengandung '@'.");
        }
        this.email = email.trim();
    }

    public String getJenisAnggota() {
        return jenisAnggota;
    }

    public final void setJenisAnggota(String jenisAnggota) throws HotelException {
        if (JENIS_VIP.equalsIgnoreCase(jenisAnggota)) {
            this.jenisAnggota = JENIS_VIP;
        } else if (JENIS_MEMBER.equalsIgnoreCase(jenisAnggota)) {
            this.jenisAnggota = JENIS_MEMBER;
        } else if (JENIS_REGULER.equalsIgnoreCase(jenisAnggota)) {
            this.jenisAnggota = JENIS_REGULER;
        } else {
            throw new HotelException("Keanggotaan harus Reguler, Member, atau VIP.");
        }
    }

    @Override
    public String toString() {
        return idTamu + " - " + nama + " (" + jenisAnggota + ")";
    }
}
