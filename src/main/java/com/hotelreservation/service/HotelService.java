package com.hotelreservation.service;

import com.hotelreservation.exception.KamarTidakTersediaException;
import com.hotelreservation.exception.PembayaranGagalException;
import com.hotelreservation.exception.ValidasiInputException;
import com.hotelreservation.model.Hotel;
import com.hotelreservation.model.Kamar;
import com.hotelreservation.model.KamarKustom;
import com.hotelreservation.model.KamarStandard;
import com.hotelreservation.model.KamarSuite;
import com.hotelreservation.model.MetodePembayaran;
import com.hotelreservation.model.Pembayaran;
import com.hotelreservation.model.Reservasi;
import com.hotelreservation.model.StatusKamar;
import com.hotelreservation.model.StatusReservasi;
import com.hotelreservation.model.Tamu;
import com.hotelreservation.model.TipeMember;
import com.hotelreservation.repository.HotelRepository;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Service utama yang mengorkestrasi seluruh logika bisnis hotel, tamu, reservasi,
 * dan pembayaran sehingga controller GUI bebas dari logika bisnis (SRP & DIP).
 */
public class HotelService {

    private final Hotel hotel;
    private final HotelRepository repository;
    private int counterTamu = 1;
    private int counterReservasi = 1;
    private int counterPembayaran = 1;

    public HotelService(Hotel hotel, HotelRepository repository) {
        this.hotel = hotel;
        this.repository = repository;
    }

    /**
     * Mengisi data awal untuk demonstrasi aplikasi (6 kamar, 4 tamu, 3 reservasi).
     */
    public void muatDataAwal() {
        try {
            tambahKamar(new KamarStandard("101", "Nusantara Cozy Standard", 1, 450_000, 2, false, KamarStandard.fasilitasDefault()));
            tambahKamar(new KamarStandard("102", "Garden View Standard", 1, 450_000, 2, true, KamarStandard.fasilitasDefault()));
            tambahKamar(new KamarStandard("103", "City Comfort Standard", 1, 475_000, 2, true, KamarStandard.fasilitasDefault()));
            tambahKamar(new KamarSuite("201", "Grand Heritage Suite", 2, 1_100_000, 4, 150_000, true, KamarSuite.fasilitasDefault()));
            tambahKamar(new KamarSuite("202", "Royal Panorama Suite", 2, 1_100_000, 4, 150_000, true, KamarSuite.fasilitasDefault()));
            tambahKamar(new KamarSuite("203", "Executive Terrace Suite", 2, 1_050_000, 4, 100_000, false, KamarSuite.fasilitasDefault()));

            Tamu tamu1 = daftarTamu("Reksa Mustofa", "3174011205060001", "reksa.mustofa@mail.com", "081288001101", TipeMember.VIP);
            Tamu tamu2 = daftarTamu("Anargya Raffa Bumi Natara", "3174022308060002", "anargya.raffa@mail.com", "081288002202", TipeMember.REGULER);
            Tamu tamu3 = daftarTamu("Rasya Aldrinov Aqil", "3275031401060003", "rasya.aldrinov@mail.com", "085688003303", TipeMember.MEMBER);
            daftarTamu("Wildan Muttaqin Wijaya", "3171040511060004", "wildan.muttaqin@mail.com", "087888004404", TipeMember.VIP);

            LocalDate hariIni = LocalDate.now();
            // RSV-001: Suite 201 — sudah lunas & Check-In (siap demo Check-Out & lihat kwitansi)
            Reservasi rsv1 = buatReservasi(tamu1.getIdTamu(), "201", hariIni, hariIni.plusDays(2), 2);
            double tagihanRsv1 = hitungEstimasiTotalBayar(rsv1.getKodeReservasi(), MetodePembayaran.KARTU_KREDIT);
            prosesPembayaran(rsv1.getKodeReservasi(), MetodePembayaran.KARTU_KREDIT, tagihanRsv1);
            lakukanCheckIn(rsv1.getKodeReservasi());

            // RSV-002: Standard 102 — Menunggu Pembayaran (siap demo proses Pembayaran)
            buatReservasi(tamu2.getIdTamu(), "102", hariIni.plusDays(1), hariIni.plusDays(3), 1);

            // RSV-003: Suite 202 — sudah lunas & Terkonfirmasi (siap demo Check-In langsung)
            Reservasi rsv3 = buatReservasi(tamu3.getIdTamu(), "202", hariIni, hariIni.plusDays(3), 2);
            double tagihanRsv3 = hitungEstimasiTotalBayar(rsv3.getKodeReservasi(), MetodePembayaran.TRANSFER_BANK);
            prosesPembayaran(rsv3.getKodeReservasi(), MetodePembayaran.TRANSFER_BANK, tagihanRsv3);
        } catch (ValidasiInputException | KamarTidakTersediaException | PembayaranGagalException e) {
            throw new IllegalStateException("Gagal memuat data awal: " + e.getMessage(), e);
        }
    }

    // ================= MANAJEMEN KAMAR =================

    public void tambahKamar(Kamar kamar) throws ValidasiInputException, KamarTidakTersediaException {
        if (kamar == null) {
            throw new ValidasiInputException("Data kamar tidak boleh null.");
        }
        if (repository.cariKamar(kamar.getNomorKamar()).isPresent()) {
            throw new KamarTidakTersediaException(
                    "Nomor kamar " + kamar.getNomorKamar() + " sudah terdaftar.");
        }
        hotel.tambahKamar(kamar);
        repository.simpanKamar(kamar);
    }

    public Kamar tambahKamarStandard(String nomor, int lantai, double hargaDasar, int kapasitas, boolean sarapan)
            throws ValidasiInputException, KamarTidakTersediaException {
        return tambahKamarStandard(
                nomor,
                (nomor == null || nomor.isBlank()) ? "" : "Standard " + nomor.trim(),
                lantai,
                hargaDasar,
                kapasitas,
                sarapan,
                KamarStandard.fasilitasDefault());
    }

    public Kamar tambahKamarStandard(
            String nomor,
            String namaKamar,
            int lantai,
            double hargaDasar,
            int kapasitas,
            boolean sarapan,
            List<String> fasilitas) throws ValidasiInputException, KamarTidakTersediaException {
        return tambahKamarStandard(nomor, namaKamar, lantai, hargaDasar, kapasitas, sarapan, false, fasilitas);
    }

    public Kamar tambahKamarStandard(
            String nomor,
            String namaKamar,
            int lantai,
            double hargaDasar,
            int kapasitas,
            boolean sarapan,
            boolean loungeVip,
            List<String> fasilitas) throws ValidasiInputException, KamarTidakTersediaException {
        Kamar kamar = new KamarStandard(nomor, namaKamar, lantai, hargaDasar, kapasitas, sarapan, loungeVip, fasilitas);
        tambahKamar(kamar);
        return kamar;
    }

    public Kamar tambahKamarSuite(String nomor, int lantai, double hargaDasar, int kapasitas,
                                  double biayaButler, boolean loungeVip)
            throws ValidasiInputException, KamarTidakTersediaException {
        return tambahKamarSuite(
                nomor,
                (nomor == null || nomor.isBlank()) ? "" : "Suite " + nomor.trim(),
                lantai,
                hargaDasar,
                kapasitas,
                biayaButler,
                loungeVip,
                KamarSuite.fasilitasDefault());
    }

    public Kamar tambahKamarSuite(
            String nomor,
            String namaKamar,
            int lantai,
            double hargaDasar,
            int kapasitas,
            double biayaButler,
            boolean loungeVip,
            List<String> fasilitas) throws ValidasiInputException, KamarTidakTersediaException {
        return tambahKamarSuite(nomor, namaKamar, lantai, hargaDasar, kapasitas, biayaButler, false, loungeVip, fasilitas);
    }

    public Kamar tambahKamarSuite(
            String nomor,
            String namaKamar,
            int lantai,
            double hargaDasar,
            int kapasitas,
            double biayaButler,
            boolean sarapan,
            boolean loungeVip,
            List<String> fasilitas) throws ValidasiInputException, KamarTidakTersediaException {
        Kamar kamar = new KamarSuite(
                nomor, namaKamar, lantai, hargaDasar, kapasitas, biayaButler, sarapan, loungeVip, fasilitas);
        tambahKamar(kamar);
        return kamar;
    }

    public Kamar tambahKamarKustom(
            String nomor,
            String namaKamar,
            String tipeKamar,
            int lantai,
            double hargaDasar,
            int kapasitas,
            double biayaTambahan,
            List<String> fasilitas) throws ValidasiInputException, KamarTidakTersediaException {
        return tambahKamarKustom(
                nomor, namaKamar, tipeKamar, lantai, hargaDasar, kapasitas, biayaTambahan, false, false, fasilitas);
    }

    public Kamar tambahKamarKustom(
            String nomor,
            String namaKamar,
            String tipeKamar,
            int lantai,
            double hargaDasar,
            int kapasitas,
            double biayaTambahan,
            boolean sarapan,
            boolean loungeVip,
            List<String> fasilitas) throws ValidasiInputException, KamarTidakTersediaException {
        Kamar kamar = new KamarKustom(
                nomor, namaKamar, tipeKamar, lantai, hargaDasar, kapasitas, biayaTambahan, sarapan, loungeVip, fasilitas);
        tambahKamar(kamar);
        return kamar;
    }

    /**
     * Memilih implementasi subclass Kamar secara fleksibel berdasarkan tipe kamar yang dimasukkan.
     */
    public Kamar tambahKamarFleksibel(
            String nomor,
            String namaKamar,
            String tipeKamar,
            int lantai,
            double hargaDasar,
            int kapasitas,
            double biayaTambahan,
            boolean opsiKhusus,
            List<String> fasilitas) throws ValidasiInputException, KamarTidakTersediaException {
        validasiTeksWajib(tipeKamar, "Tipe kamar");
        String tipeRapi = tipeKamar.trim();
        if ("Standard".equalsIgnoreCase(tipeRapi)) {
            return tambahKamarStandard(nomor, namaKamar, lantai, hargaDasar, kapasitas, opsiKhusus, false, fasilitas);
        }
        if ("Suite".equalsIgnoreCase(tipeRapi)) {
            return tambahKamarSuite(nomor, namaKamar, lantai, hargaDasar, kapasitas, biayaTambahan, false, opsiKhusus, fasilitas);
        }
        return tambahKamarKustom(nomor, namaKamar, tipeRapi, lantai, hargaDasar, kapasitas, biayaTambahan, false, false, fasilitas);
    }

    /**
     * Memilih implementasi subclass Kamar secara fleksibel dengan opsi Sarapan Pagi
     * dan Akses VIP Lounge yang tersedia untuk seluruh tipe kamar.
     */
    public Kamar tambahKamarFleksibel(
            String nomor,
            String namaKamar,
            String tipeKamar,
            int lantai,
            double hargaDasar,
            int kapasitas,
            double biayaTambahan,
            boolean termasukSarapan,
            boolean aksesLoungeVIP,
            List<String> fasilitas) throws ValidasiInputException, KamarTidakTersediaException {
        validasiTeksWajib(tipeKamar, "Tipe kamar");
        String tipeRapi = tipeKamar.trim();
        if ("Standard".equalsIgnoreCase(tipeRapi)) {
            return tambahKamarStandard(
                    nomor, namaKamar, lantai, hargaDasar, kapasitas, termasukSarapan, aksesLoungeVIP, fasilitas);
        }
        if ("Suite".equalsIgnoreCase(tipeRapi)) {
            return tambahKamarSuite(
                    nomor, namaKamar, lantai, hargaDasar, kapasitas, biayaTambahan, termasukSarapan, aksesLoungeVIP, fasilitas);
        }
        return tambahKamarKustom(
                nomor, namaKamar, tipeRapi, lantai, hargaDasar, kapasitas, biayaTambahan,
                termasukSarapan, aksesLoungeVIP, fasilitas);
    }

    public double estimasiHargaPerMalam(String tipeKamar, double hargaDasar, double biayaTambahan, boolean opsiKhusus) {
        String rapi = (tipeKamar == null) ? "" : tipeKamar.trim();
        boolean sarapan = "Standard".equalsIgnoreCase(rapi) && opsiKhusus;
        boolean lounge = "Suite".equalsIgnoreCase(rapi) && opsiKhusus;
        return estimasiHargaPerMalam(tipeKamar, hargaDasar, biayaTambahan, sarapan, lounge);
    }

    public double estimasiHargaPerMalam(
            String tipeKamar,
            double hargaDasar,
            double biayaTambahan,
            boolean termasukSarapan,
            boolean aksesLoungeVIP) {
        if (hargaDasar <= 0) {
            return 0.0;
        }
        double tambahan = Math.max(0.0, biayaTambahan);
        double biayaOpsi = (termasukSarapan ? Kamar.BIAYA_SARAPAN : 0.0)
                + (aksesLoungeVIP ? Kamar.BIAYA_VIP_LOUNGE : 0.0);
        String rapi = (tipeKamar == null) ? "" : tipeKamar.trim();
        if ("Standard".equalsIgnoreCase(rapi)) {
            return hargaDasar + biayaOpsi;
        }
        if ("Suite".equalsIgnoreCase(rapi)) {
            return (hargaDasar * KamarSuite.FAKTOR_SUITE) + tambahan + biayaOpsi;
        }
        return hargaDasar + tambahan + biayaOpsi;
    }

    public List<String> ambilDaftarTipeKamar() {
        Set<String> tipeUnik = new LinkedHashSet<>();
        for (Kamar kamar : repository.ambilSemuaKamar()) {
            tipeUnik.add(kamar.getTipeKamar());
        }
        return new ArrayList<>(tipeUnik);
    }

    public List<Kamar> ambilSemuaKamar() {
        return repository.ambilSemuaKamar();
    }

    public List<Kamar> cariKamar(String kataKunci, String filterTipe) {
        String query = (kataKunci == null) ? "" : kataKunci.trim().toLowerCase(Locale.ROOT);
        boolean filterSemua = (filterTipe == null || filterTipe.isBlank() || "Semua".equalsIgnoreCase(filterTipe));
        List<Kamar> hasil = new ArrayList<>();
        for (Kamar kamar : repository.ambilSemuaKamar()) {
            boolean cocokTipe = filterSemua || kamar.getTipeKamar().equalsIgnoreCase(filterTipe);
            boolean cocokTeks = query.isEmpty()
                    || kamar.getNomorKamar().toLowerCase(Locale.ROOT).contains(query)
                    || kamar.getNamaKamar().toLowerCase(Locale.ROOT).contains(query)
                    || kamar.getTipeKamar().toLowerCase(Locale.ROOT).contains(query)
                    || String.join(" ", kamar.getFasilitas()).toLowerCase(Locale.ROOT).contains(query);
            if (cocokTipe && cocokTeks) {
                hasil.add(kamar);
            }
        }
        return hasil;
    }

    public List<Kamar> cariKamarTersedia(LocalDate checkIn, LocalDate checkOut)
            throws ValidasiInputException {
        validasiRentangTanggal(checkIn, checkOut);
        List<Kamar> tersedia = new ArrayList<>();
        for (Kamar kamar : repository.ambilSemuaKamar()) {
            boolean bentrok = repository.cariReservasiByKamar(kamar.getNomorKamar()).stream()
                    .anyMatch(r -> r.isBentrokDengan(checkIn, checkOut));
            if (!bentrok) {
                tersedia.add(kamar);
            }
        }
        return tersedia;
    }

    public void hapusKamar(String nomorKamar)
            throws ValidasiInputException, KamarTidakTersediaException {
        validasiTeksWajib(nomorKamar, "Nomor kamar");
        Kamar kamar = repository.cariKamar(nomorKamar)
                .orElseThrow(() -> new KamarTidakTersediaException("Kamar " + nomorKamar + " tidak ditemukan."));

        boolean adaReservasiAktif = repository.cariReservasiByKamar(kamar.getNomorKamar()).stream()
                .anyMatch(r -> r.getStatus() != StatusReservasi.CHECK_OUT
                        && r.getStatus() != StatusReservasi.DIBATALKAN);
        if (adaReservasiAktif) {
            throw new KamarTidakTersediaException(
                    "Kamar " + kamar.getNomorKamar() + " tidak dapat dihapus karena masih memiliki reservasi aktif.");
        }
        hotel.hapusKamar(kamar.getNomorKamar());
        repository.hapusKamar(kamar.getNomorKamar());
    }

    // ================= MANAJEMEN TAMU =================

    public Tamu daftarTamu(
            String nama,
            String nomorKtp,
            String email,
            String nomorTelepon,
            TipeMember tipeMember) throws ValidasiInputException {
        validasiTeksWajib(nama, "Nama tamu");
        validasiTeksWajib(nomorKtp, "Nomor KTP");
        if (tipeMember == null) {
            throw new ValidasiInputException("Tipe keanggotaan wajib dipilih.");
        }

        boolean ktpTerdaftar = repository.ambilSemuaTamu().stream()
                .anyMatch(t -> t.getNomorKtp().equalsIgnoreCase(nomorKtp.trim()));
        if (ktpTerdaftar) {
            throw new ValidasiInputException("Nomor KTP '" + nomorKtp.trim() + "' sudah terdaftar.");
        }

        String idBaru = String.format("TM-%03d", counterTamu++);
        Tamu tamu = new Tamu(idBaru, nama, nomorKtp, email, nomorTelepon, tipeMember);
        repository.simpanTamu(tamu);
        return tamu;
    }

    public Tamu ubahTipeMember(String idTamu, TipeMember tipeBaru) throws ValidasiInputException {
        validasiTeksWajib(idTamu, "ID tamu");
        if (tipeBaru == null) {
            throw new ValidasiInputException("Tipe keanggotaan baru wajib dipilih.");
        }
        Tamu tamu = repository.cariTamu(idTamu)
                .orElseThrow(() -> new ValidasiInputException("Tamu " + idTamu + " tidak ditemukan."));
        tamu.setTipeMember(tipeBaru);
        repository.simpanTamu(tamu);
        return tamu;
    }

    public List<Tamu> ambilSemuaTamu() {
        return repository.ambilSemuaTamu();
    }

    public List<Tamu> cariTamu(String kataKunci) {
        if (kataKunci == null || kataKunci.isBlank()) {
            return ambilSemuaTamu();
        }
        String query = kataKunci.trim().toLowerCase(Locale.ROOT);
        List<Tamu> hasil = new ArrayList<>();
        for (Tamu tamu : repository.ambilSemuaTamu()) {
            if (tamu.getIdTamu().toLowerCase(Locale.ROOT).contains(query)
                    || tamu.getNama().toLowerCase(Locale.ROOT).contains(query)
                    || tamu.getNomorKtp().toLowerCase(Locale.ROOT).contains(query)
                    || tamu.getEmail().toLowerCase(Locale.ROOT).contains(query)
                    || tamu.getTipeMember().getLabel().toLowerCase(Locale.ROOT).contains(query)) {
                hasil.add(tamu);
            }
        }
        return hasil;
    }

    public void hapusTamu(String idTamu)
            throws ValidasiInputException, KamarTidakTersediaException {
        validasiTeksWajib(idTamu, "ID tamu");
        Tamu tamu = repository.cariTamu(idTamu)
                .orElseThrow(() -> new ValidasiInputException("Tamu " + idTamu + " tidak ditemukan."));

        boolean punyaReservasiAktif = repository.ambilSemuaReservasi().stream()
                .filter(r -> r.getTamu().getIdTamu().equalsIgnoreCase(tamu.getIdTamu()))
                .anyMatch(r -> r.getStatus() != StatusReservasi.CHECK_OUT
                        && r.getStatus() != StatusReservasi.DIBATALKAN);
        if (punyaReservasiAktif) {
            throw new KamarTidakTersediaException(
                    "Tamu " + tamu.getNama() + " tidak dapat dihapus karena masih memiliki reservasi aktif.");
        }
        repository.hapusTamu(tamu.getIdTamu());
    }

    // ================= MANAJEMEN RESERVASI =================

    public Reservasi buatReservasi(
            String idTamu,
            String nomorKamar,
            LocalDate checkIn,
            LocalDate checkOut,
            int jumlahTamu) throws ValidasiInputException, KamarTidakTersediaException {
        validasiTeksWajib(idTamu, "ID tamu");
        validasiTeksWajib(nomorKamar, "Nomor kamar");
        validasiRentangTanggal(checkIn, checkOut);

        Tamu tamu = repository.cariTamu(idTamu)
                .orElseThrow(() -> new ValidasiInputException("Tamu '" + idTamu + "' tidak ditemukan."));
        Kamar kamar = repository.cariKamar(nomorKamar)
                .orElseThrow(() -> new KamarTidakTersediaException("Kamar '" + nomorKamar + "' tidak ditemukan."));

        boolean bentrok = repository.cariReservasiByKamar(kamar.getNomorKamar()).stream()
                .anyMatch(r -> r.isBentrokDengan(checkIn, checkOut));
        if (bentrok) {
            throw new KamarTidakTersediaException(String.format(
                    "Kamar %s sudah dipesan pada tanggal %s s.d. %s.",
                    kamar.getNomorKamar(), checkIn, checkOut));
        }

        String kodeBaru = String.format("RSV-%03d", counterReservasi++);
        Reservasi reservasi = new Reservasi(kodeBaru, tamu, kamar, checkIn, checkOut, jumlahTamu);

        if (kamar.isTersedia()) {
            kamar.tandaiDipesan();
            repository.simpanKamar(kamar);
        }
        repository.simpanReservasi(reservasi);
        return reservasi;
    }

    public void lakukanCheckIn(String kodeReservasi)
            throws ValidasiInputException, KamarTidakTersediaException {
        Reservasi reservasi = cariReservasi(kodeReservasi);
        reservasi.checkIn();
        repository.simpanKamar(reservasi.getKamar());
        repository.simpanReservasi(reservasi);
    }

    public void lakukanCheckOut(String kodeReservasi)
            throws ValidasiInputException, KamarTidakTersediaException {
        Reservasi reservasi = cariReservasi(kodeReservasi);
        reservasi.checkOut();
        sinkronkanStatusKamar(reservasi.getKamar());
        repository.simpanReservasi(reservasi);
    }

    public void batalkanReservasi(String kodeReservasi)
            throws ValidasiInputException, KamarTidakTersediaException {
        Reservasi reservasi = cariReservasi(kodeReservasi);
        reservasi.batalkan();
        sinkronkanStatusKamar(reservasi.getKamar());
        repository.simpanReservasi(reservasi);
    }

    public List<Reservasi> ambilSemuaReservasi() {
        return repository.ambilSemuaReservasi();
    }

    public List<Reservasi> cariReservasiByStatus(StatusReservasi status) {
        return cariReservasi("", status);
    }

    public List<Reservasi> cariReservasi(String kataKunci, StatusReservasi status) {
        String query = (kataKunci == null) ? "" : kataKunci.trim().toLowerCase(Locale.ROOT);
        List<Reservasi> hasil = new ArrayList<>();
        for (Reservasi reservasi : repository.ambilSemuaReservasi()) {
            boolean cocokStatus = (status == null || reservasi.getStatus() == status);
            boolean cocokTeks = query.isEmpty()
                    || reservasi.getKodeReservasi().toLowerCase(Locale.ROOT).contains(query)
                    || reservasi.getTamu().getNama().toLowerCase(Locale.ROOT).contains(query)
                    || reservasi.getTamu().getIdTamu().toLowerCase(Locale.ROOT).contains(query)
                    || reservasi.getKamar().getNomorKamar().toLowerCase(Locale.ROOT).contains(query)
                    || reservasi.getKamar().getNamaKamar().toLowerCase(Locale.ROOT).contains(query)
                    || reservasi.getKamar().getTipeKamar().toLowerCase(Locale.ROOT).contains(query)
                    || reservasi.getStatus().getLabel().toLowerCase(Locale.ROOT).contains(query)
                    || reservasi.getTanggalCheckIn().toString().contains(query)
                    || reservasi.getTanggalCheckOut().toString().contains(query);
            if (cocokStatus && cocokTeks) {
                hasil.add(reservasi);
            }
        }
        return hasil;
    }

    public List<Reservasi> ambilReservasiBelumLunas() {
        List<Reservasi> hasil = new ArrayList<>();
        for (Reservasi r : repository.ambilSemuaReservasi()) {
            boolean aktif = r.getStatus() != StatusReservasi.DIBATALKAN
                    && r.getStatus() != StatusReservasi.CHECK_OUT;
            boolean lunas = r.getPembayaran() != null && r.getPembayaran().isLunas();
            if (aktif && !lunas) {
                hasil.add(r);
            }
        }
        return hasil;
    }

    public Reservasi cariReservasi(String kodeReservasi) throws ValidasiInputException {
        validasiTeksWajib(kodeReservasi, "Kode reservasi");
        return repository.cariReservasi(kodeReservasi)
                .orElseThrow(() -> new ValidasiInputException("Reservasi '" + kodeReservasi + "' tidak ditemukan."));
    }

    // ================= MANAJEMEN PEMBAYARAN =================

    public double hitungEstimasiTotalBayar(String kodeReservasi, MetodePembayaran metode)
            throws ValidasiInputException {
        Reservasi reservasi = cariReservasi(kodeReservasi);
        double biayaAdmin = (metode == null) ? 0.0 : metode.getBiayaAdmin();
        return reservasi.hitungTotalBiaya() + biayaAdmin;
    }

    public Pembayaran prosesPembayaran(
            String kodeReservasi,
            MetodePembayaran metode,
            double nominalBayar) throws ValidasiInputException, PembayaranGagalException {
        Reservasi reservasi = cariReservasi(kodeReservasi);
        if (nominalBayar <= 0) {
            throw new PembayaranGagalException("Nominal pembayaran harus lebih besar dari 0.");
        }
        String idPembayaran = String.format("PAY-%03d", counterPembayaran++);
        Pembayaran bukti = reservasi.prosesPembayaran(idPembayaran, metode, nominalBayar);
        repository.simpanReservasi(reservasi);
        return bukti;
    }

    public List<Pembayaran> ambilRiwayatPembayaran() {
        List<Pembayaran> hasil = new ArrayList<>();
        for (Reservasi reservasi : repository.ambilSemuaReservasi()) {
            if (reservasi.getPembayaran() != null && reservasi.getPembayaran().isLunas()) {
                hasil.add(reservasi.getPembayaran());
            }
        }
        return hasil;
    }

    public Path eksporKwitansiPdf(String kodeReservasi, Path targetFile)
            throws ValidasiInputException, IOException {
        if (targetFile == null) {
            throw new ValidasiInputException("Lokasi file PDF tujuan wajib dipilih.");
        }
        Reservasi reservasi = cariReservasi(kodeReservasi);
        Pembayaran pembayaran = reservasi.getPembayaran();
        if (pembayaran == null || !pembayaran.isLunas()) {
            throw new ValidasiInputException(
                    "Reservasi " + reservasi.getKodeReservasi() + " belum memiliki pembayaran lunas.");
        }
        return KwitansiPdfExporter.eksporPdf(hotel, reservasi, pembayaran, targetFile);
    }

    public int hitungJumlahKamarTersedia() {
        return hotel.cariKamarTersedia().size();
    }

    public long hitungJumlahReservasiAktif() {
        return repository.ambilSemuaReservasi().stream()
                .filter(r -> r.getStatus() != StatusReservasi.CHECK_OUT
                        && r.getStatus() != StatusReservasi.DIBATALKAN)
                .count();
    }

    public double hitungTotalPendapatan() {
        double total = 0.0;
        for (Pembayaran pembayaran : ambilRiwayatPembayaran()) {
            total += pembayaran.hitungTotalDibayar();
        }
        return total;
    }

    public Hotel getHotel() {
        return hotel;
    }

    // ================= HELPER INTERNAL =================

    private void sinkronkanStatusKamar(Kamar kamar) throws KamarTidakTersediaException {
        if (kamar.getStatus() == StatusKamar.TERISI) {
            return;
        }
        boolean adaBookingAktif = repository.cariReservasiByKamar(kamar.getNomorKamar()).stream()
                .anyMatch(r -> r.getStatus() == StatusReservasi.MENUNGGU_PEMBAYARAN
                        || r.getStatus() == StatusReservasi.TERKONFIRMASI);
        if (adaBookingAktif) {
            if (kamar.isTersedia()) {
                kamar.tandaiDipesan();
            }
        } else {
            kamar.tandaiTersedia();
        }
        repository.simpanKamar(kamar);
    }

    private void validasiTeksWajib(String nilai, String namaField) throws ValidasiInputException {
        if (nilai == null || nilai.isBlank()) {
            throw new ValidasiInputException(namaField + " wajib diisi.");
        }
    }

    private void validasiRentangTanggal(LocalDate checkIn, LocalDate checkOut)
            throws ValidasiInputException {
        if (checkIn == null || checkOut == null) {
            throw new ValidasiInputException("Tanggal check-in dan check-out wajib dipilih.");
        }
        if (checkIn.isBefore(LocalDate.now())) {
            throw new ValidasiInputException("Tanggal check-in tidak boleh di masa lalu.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new ValidasiInputException("Tanggal check-out harus minimal 1 hari setelah check-in.");
        }
    }
}
