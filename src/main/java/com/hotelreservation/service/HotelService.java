package com.hotelreservation.service;

import com.hotelreservation.exception.HotelException;
import com.hotelreservation.model.Hotel;
import com.hotelreservation.model.Kamar;
import com.hotelreservation.model.KamarStandard;
import com.hotelreservation.model.KamarSuite;
import com.hotelreservation.model.Pembayaran;
import com.hotelreservation.model.Reservasi;
import com.hotelreservation.model.Tamu;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Service utama yang menyimpan koleksi data (Java Collection Framework)
 * dan menjalankan seluruh logika bisnis agar kode GUI bebas dari aturan bisnis (SRP & OCP).
 */
public class HotelService {

    private final Hotel hotel;
    private final Map<String, Kamar> dataKamar = new LinkedHashMap<>();
    private final Map<String, Tamu> dataTamu = new LinkedHashMap<>();
    private final Map<String, Reservasi> dataReservasi = new LinkedHashMap<>();

    private int counterTamu = 1;
    private int counterReservasi = 1;
    private int counterPembayaran = 1;

    public HotelService(Hotel hotel) {
        this.hotel = hotel;
    }

    public void muatDataAwal() {
        try {
            tambahKamarStandard("101", 1, 450_000, 2, false);
            tambahKamarStandard("102", 1, 450_000, 2, true);
            tambahKamarStandard("103", 1, 475_000, 2, true);
            tambahKamarSuite("201", 2, 1_100_000, 4, 150_000, true);
            tambahKamarSuite("202", 2, 1_100_000, 4, 150_000, true);
            tambahKamarSuite("203", 2, 1_050_000, 4, 100_000, false);

            Tamu tamu1 = daftarTamu("Reksa Mustofa", "3174011205060001", "reksa.mustofa@mail.com", Tamu.MEMBER_VIP);
            Tamu tamu2 = daftarTamu("Anargya Raffa Bumi Natara", "3174022308060002", "anargya.raffa@mail.com", Tamu.MEMBER_REGULER);
            Tamu tamu3 = daftarTamu("Rasya Aldrinov Aqil", "3275031401060003", "rasya.aldrinov@mail.com", Tamu.MEMBER_MEMBER);
            daftarTamu("Wildan Muttaqin Wijaya", "3171040511060004", "wildan.muttaqin@mail.com", Tamu.MEMBER_VIP);

            LocalDate hariIni = LocalDate.now();
            Reservasi r1 = buatReservasi(tamu1.getIdTamu(), "201", hariIni, hariIni.plusDays(2), 2);
            prosesPembayaran(r1.getKodeReservasi(), Pembayaran.METODE_KARTU,
                    hitungTotalDenganAdmin(r1.getKodeReservasi(), Pembayaran.METODE_KARTU));
            lakukanCheckIn(r1.getKodeReservasi());

            buatReservasi(tamu2.getIdTamu(), "102", hariIni.plusDays(1), hariIni.plusDays(3), 1);

            Reservasi r3 = buatReservasi(tamu3.getIdTamu(), "202", hariIni, hariIni.plusDays(3), 2);
            prosesPembayaran(r3.getKodeReservasi(), Pembayaran.METODE_TRANSFER,
                    hitungTotalDenganAdmin(r3.getKodeReservasi(), Pembayaran.METODE_TRANSFER));
        } catch (HotelException e) {
            throw new IllegalStateException("Gagal memuat data awal: " + e.getMessage(), e);
        }
    }

    // ================= KAMAR =================

    public Kamar tambahKamarStandard(String nomor, int lantai, double hargaDasar, int kapasitas, boolean sarapan)
            throws HotelException {
        Kamar kamar = new KamarStandard(nomor, lantai, hargaDasar, kapasitas, sarapan);
        simpanKamarBaru(kamar);
        return kamar;
    }

    public Kamar tambahKamarSuite(String nomor, int lantai, double hargaDasar, int kapasitas,
                                  double biayaButler, boolean loungeVip) throws HotelException {
        Kamar kamar = new KamarSuite(nomor, lantai, hargaDasar, kapasitas, biayaButler, loungeVip);
        simpanKamarBaru(kamar);
        return kamar;
    }

    private void simpanKamarBaru(Kamar kamar) throws HotelException {
        if (dataKamar.containsKey(kamar.getNomorKamar())) {
            throw new HotelException("Nomor kamar " + kamar.getNomorKamar() + " sudah terdaftar.");
        }
        hotel.tambahKamar(kamar);
        dataKamar.put(kamar.getNomorKamar(), kamar);
    }

    public void hapusKamar(String nomorKamar) throws HotelException {
        Kamar kamar = dataKamar.get(nomorKamar);
        if (kamar == null) {
            throw new HotelException("Kamar " + nomorKamar + " tidak ditemukan.");
        }
        boolean adaAktif = dataReservasi.values().stream()
                .filter(r -> r.getKamar().getNomorKamar().equalsIgnoreCase(kamar.getNomorKamar()))
                .anyMatch(r -> !Reservasi.STATUS_CHECK_OUT.equals(r.getStatus())
                        && !Reservasi.STATUS_DIBATALKAN.equals(r.getStatus()));
        if (adaAktif) {
            throw new HotelException("Kamar " + nomorKamar + " tidak dapat dihapus karena masih punya reservasi aktif.");
        }
        hotel.hapusKamar(kamar.getNomorKamar());
        dataKamar.remove(kamar.getNomorKamar());
    }

    public List<Kamar> ambilSemuaKamar() {
        return new ArrayList<>(dataKamar.values());
    }

    public List<Kamar> cariKamarTersedia(LocalDate checkIn, LocalDate checkOut) throws HotelException {
        validasiRentangTanggal(checkIn, checkOut);
        List<Kamar> hasil = new ArrayList<>();
        for (Kamar kamar : dataKamar.values()) {
            boolean bentrok = dataReservasi.values().stream()
                    .filter(r -> r.getKamar().getNomorKamar().equalsIgnoreCase(kamar.getNomorKamar()))
                    .anyMatch(r -> r.isBentrokDengan(checkIn, checkOut));
            if (!bentrok) {
                hasil.add(kamar);
            }
        }
        return hasil;
    }

    // ================= TAMU =================

    public Tamu daftarTamu(String nama, String nomorKtp, String email, String tipeMember)
            throws HotelException {
        if (nomorKtp == null || nomorKtp.isBlank()) {
            throw new HotelException("Nomor KTP wajib diisi.");
        }
        boolean duplikatKtp = dataTamu.values().stream()
                .anyMatch(t -> t.getNomorKtp().equalsIgnoreCase(nomorKtp.trim()));
        if (duplikatKtp) {
            throw new HotelException("Nomor KTP '" + nomorKtp.trim() + "' sudah terdaftar.");
        }
        String idBaru = String.format("TM-%03d", counterTamu++);
        Tamu tamu = new Tamu(idBaru, nama, nomorKtp, email, tipeMember);
        dataTamu.put(idBaru, tamu);
        return tamu;
    }

    public Tamu ubahTipeMember(String idTamu, String tipeBaru) throws HotelException {
        Tamu tamu = dataTamu.get(idTamu);
        if (tamu == null) {
            throw new HotelException("Tamu " + idTamu + " tidak ditemukan.");
        }
        tamu.setTipeMember(tipeBaru);
        return tamu;
    }

    public void hapusTamu(String idTamu) throws HotelException {
        Tamu tamu = dataTamu.get(idTamu);
        if (tamu == null) {
            throw new HotelException("Tamu " + idTamu + " tidak ditemukan.");
        }
        boolean adaAktif = dataReservasi.values().stream()
                .filter(r -> r.getTamu().getIdTamu().equalsIgnoreCase(tamu.getIdTamu()))
                .anyMatch(r -> !Reservasi.STATUS_CHECK_OUT.equals(r.getStatus())
                        && !Reservasi.STATUS_DIBATALKAN.equals(r.getStatus()));
        if (adaAktif) {
            throw new HotelException("Tamu " + tamu.getNama() + " tidak dapat dihapus karena masih punya reservasi aktif.");
        }
        dataTamu.remove(tamu.getIdTamu());
    }

    public List<Tamu> ambilSemuaTamu() {
        return new ArrayList<>(dataTamu.values());
    }

    // ================= RESERVASI & PEMBAYARAN =================

    public Reservasi buatReservasi(
            String idTamu,
            String nomorKamar,
            LocalDate checkIn,
            LocalDate checkOut,
            int jumlahTamu) throws HotelException {
        validasiRentangTanggal(checkIn, checkOut);
        Tamu tamu = dataTamu.get(idTamu);
        if (tamu == null) {
            throw new HotelException("Tamu '" + idTamu + "' tidak ditemukan.");
        }
        Kamar kamar = dataKamar.get(nomorKamar);
        if (kamar == null) {
            throw new HotelException("Kamar '" + nomorKamar + "' tidak ditemukan.");
        }

        boolean bentrok = dataReservasi.values().stream()
                .filter(r -> r.getKamar().getNomorKamar().equalsIgnoreCase(kamar.getNomorKamar()))
                .anyMatch(r -> r.isBentrokDengan(checkIn, checkOut));
        if (bentrok) {
            throw new HotelException("Kamar " + kamar.getNomorKamar() + " sudah dipesan pada tanggal tersebut.");
        }

        String kodeBaru = String.format("RSV-%03d", counterReservasi++);
        Reservasi reservasi = new Reservasi(kodeBaru, tamu, kamar, checkIn, checkOut, jumlahTamu);
        if (kamar.isTersedia()) {
            kamar.tandaiDipesan();
        }
        dataReservasi.put(kodeBaru, reservasi);
        return reservasi;
    }

    public void lakukanCheckIn(String kodeReservasi) throws HotelException {
        cariReservasi(kodeReservasi).checkIn();
    }

    public void lakukanCheckOut(String kodeReservasi) throws HotelException {
        Reservasi r = cariReservasi(kodeReservasi);
        r.checkOut();
        sinkronkanStatusKamar(r.getKamar());
    }

    public void batalkanReservasi(String kodeReservasi) throws HotelException {
        Reservasi r = cariReservasi(kodeReservasi);
        r.batalkan();
        sinkronkanStatusKamar(r.getKamar());
    }

    public List<Reservasi> ambilSemuaReservasi() {
        return new ArrayList<>(dataReservasi.values());
    }

    public double hitungTotalDenganAdmin(String kodeReservasi, String metode) throws HotelException {
        Reservasi r = cariReservasi(kodeReservasi);
        return r.hitungTotalBiaya() + Pembayaran.hitungBiayaAdmin(metode);
    }

    public Pembayaran prosesPembayaran(String kodeReservasi, String metode, double nominalBayar)
            throws HotelException {
        Reservasi r = cariReservasi(kodeReservasi);
        String idBayar = String.format("PAY-%03d", counterPembayaran++);
        return r.prosesPembayaran(idBayar, metode, nominalBayar);
    }

    public double hitungTotalPendapatan() {
        double total = 0.0;
        for (Reservasi r : dataReservasi.values()) {
            if (r.getPembayaran() != null) {
                total += r.getPembayaran().hitungTotalDibayar();
            }
        }
        return total;
    }

    public Hotel getHotel() {
        return hotel;
    }

    private Reservasi cariReservasi(String kodeReservasi) throws HotelException {
        if (kodeReservasi == null || !dataReservasi.containsKey(kodeReservasi)) {
            throw new HotelException("Reservasi '" + kodeReservasi + "' tidak ditemukan.");
        }
        return dataReservasi.get(kodeReservasi);
    }

    private void sinkronkanStatusKamar(Kamar kamar) {
        if (Kamar.STATUS_TERISI.equals(kamar.getStatus())) {
            return;
        }
        boolean adaBookingAktif = dataReservasi.values().stream()
                .filter(r -> r.getKamar().getNomorKamar().equalsIgnoreCase(kamar.getNomorKamar()))
                .anyMatch(r -> Reservasi.STATUS_MENUNGGU.equals(r.getStatus())
                        || Reservasi.STATUS_TERKONFIRMASI.equals(r.getStatus()));
        if (adaBookingAktif) {
            if (kamar.isTersedia()) {
                kamar.tandaiDipesan();
            }
        } else {
            kamar.tandaiTersedia();
        }
    }

    private void validasiRentangTanggal(LocalDate checkIn, LocalDate checkOut) throws HotelException {
        if (checkIn == null || checkOut == null) {
            throw new HotelException("Tanggal check-in dan check-out wajib dipilih.");
        }
        if (checkIn.isBefore(LocalDate.now())) {
            throw new HotelException("Tanggal check-in tidak boleh di masa lalu.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new HotelException("Tanggal check-out harus setelah check-in.");
        }
    }
}
