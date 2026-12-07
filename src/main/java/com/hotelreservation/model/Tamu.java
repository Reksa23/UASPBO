package com.hotelreservation.model;

import com.hotelreservation.exception.ValidasiInputException;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Representasi data tamu hotel beserta tingkatan keanggotaannya
 * (Reguler 0%, Member 10%, VIP 20%).
 */
public class Tamu {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern TELEPON_PATTERN =
            Pattern.compile("^[0-9+\\-\\s]{8,20}$");

    private final String idTamu;
    private String nama;
    private String nomorKtp;
    private String email;
    private String nomorTelepon;
    private TipeMember tipeMember;

    public Tamu(
            String idTamu,
            String nama,
            String nomorKtp,
            String email,
            String nomorTelepon,
            TipeMember tipeMember) throws ValidasiInputException {
        if (idTamu == null || idTamu.isBlank()) {
            throw new ValidasiInputException("ID tamu wajib diisi.");
        }
        this.idTamu = idTamu.trim();
        setNama(nama);
        setNomorKtp(nomorKtp);
        setEmail(email);
        setNomorTelepon(nomorTelepon);
        setTipeMember(tipeMember);
    }

    public double getDiskonMember() {
        return tipeMember.getDiskon();
    }

    public String getIdTamu() {
        return idTamu;
    }

    public String getNama() {
        return nama;
    }

    public final void setNama(String nama) throws ValidasiInputException {
        if (nama == null || nama.isBlank()) {
            throw new ValidasiInputException("Nama tamu wajib diisi.");
        }
        this.nama = nama.trim();
    }

    public String getNomorKtp() {
        return nomorKtp;
    }

    public final void setNomorKtp(String nomorKtp) throws ValidasiInputException {
        if (nomorKtp == null || nomorKtp.trim().length() < 8) {
            throw new ValidasiInputException("Nomor KTP/identitas minimal 8 karakter.");
        }
        this.nomorKtp = nomorKtp.trim();
    }

    public String getEmail() {
        return email;
    }

    public final void setEmail(String email) throws ValidasiInputException {
        if (email == null || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new ValidasiInputException("Format email tidak valid.");
        }
        this.email = email.trim();
    }

    public String getNomorTelepon() {
        return nomorTelepon;
    }

    public final void setNomorTelepon(String nomorTelepon) throws ValidasiInputException {
        if (nomorTelepon == null || !TELEPON_PATTERN.matcher(nomorTelepon.trim()).matches()) {
            throw new ValidasiInputException("Nomor telepon harus berisi 8-20 digit.");
        }
        this.nomorTelepon = nomorTelepon.trim();
    }

    public TipeMember getTipeMember() {
        return tipeMember;
    }

    public final void setTipeMember(TipeMember tipeMember) throws ValidasiInputException {
        if (tipeMember == null) {
            throw new ValidasiInputException("Tipe keanggotaan tamu wajib dipilih.");
        }
        this.tipeMember = tipeMember;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Tamu other)) {
            return false;
        }
        return Objects.equals(idTamu, other.idTamu);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idTamu);
    }

    @Override
    public String toString() {
        return idTamu + " - " + nama + " (" + tipeMember.getLabel() + ")";
    }
}
