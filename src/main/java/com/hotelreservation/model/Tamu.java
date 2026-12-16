package com.hotelreservation.model;

import com.hotelreservation.exception.HotelException;

/**
 * Entitas Tamu dengan enkapsulasi ketat serta perhitungan diskon keanggotaan.
 */
public class Tamu {

    public static final String MEMBER_REGULER = "Reguler";
    public static final String MEMBER_MEMBER = "Member";
    public static final String MEMBER_VIP = "VIP";

    private final String idTamu;
    private String nama;
    private String nomorKtp;
    private String email;
    private String tipeMember;

    public Tamu(String idTamu, String nama, String nomorKtp, String email, String tipeMember)
            throws HotelException {
        if (idTamu == null || idTamu.isBlank()) {
            throw new HotelException("ID tamu wajib diisi.");
        }
        this.idTamu = idTamu.trim();
        setNama(nama);
        setNomorKtp(nomorKtp);
        setEmail(email);
        setTipeMember(tipeMember);
    }

    public double getDiskonMember() {
        if (MEMBER_VIP.equalsIgnoreCase(tipeMember)) {
            return 0.20;
        }
        if (MEMBER_MEMBER.equalsIgnoreCase(tipeMember)) {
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

    public String getTipeMember() {
        return tipeMember;
    }

    public final void setTipeMember(String tipeMember) throws HotelException {
        if (MEMBER_VIP.equalsIgnoreCase(tipeMember)) {
            this.tipeMember = MEMBER_VIP;
        } else if (MEMBER_MEMBER.equalsIgnoreCase(tipeMember)) {
            this.tipeMember = MEMBER_MEMBER;
        } else if (MEMBER_REGULER.equalsIgnoreCase(tipeMember)) {
            this.tipeMember = MEMBER_REGULER;
        } else {
            throw new HotelException("Keanggotaan harus Reguler, Member, atau VIP.");
        }
    }

    @Override
    public String toString() {
        return idTamu + " - " + nama + " (" + tipeMember + ")";
    }
}
