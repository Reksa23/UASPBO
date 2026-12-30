package layanan;

import exception.HotelException;
import model.Hotel;
import model.Kamar;
import model.KamarStandar;
import model.KamarVIP;
import model.Pembayaran;
import model.Reservasi;
import model.Tamu;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lapisan layanan yang menyimpan koleksi data serta menjalankan seluruh aturan bisnis
 * agar lapisan tampilan bebas dari logika bisnis.
 */
public class SistemHotel {

    private final Hotel hotel;
    private final PenyimpananCsv penyimpanan;
    private final Map<String, Kamar> dataKamar = new LinkedHashMap<>();
    private final Map<String, Tamu> dataTamu = new LinkedHashMap<>();
    private final Map<String, Reservasi> dataReservasi = new LinkedHashMap<>();

    private int urutanTamu = 1;
    private int urutanReservasi = 1;
    private int urutanPembayaran = 1;
    private boolean sedangMemuat = false;

    public SistemHotel(Hotel hotel) {
        this(hotel, new PenyimpananCsv());
    }

    public SistemHotel(Hotel hotel, PenyimpananCsv penyimpanan) {
        this.hotel = hotel;
        this.penyimpanan = penyimpanan;
    }

    public void muatAtauInisialisasiData() throws HotelException {
        if (penyimpanan != null && penyimpanan.sudahAdaData()) {
            boolean sebelum = sedangMemuat;
            sedangMemuat = true;
            try {
                bersihkanDataInternal();
                for (Kamar k : penyimpanan.muatKamar()) {
                    hotel.tambahKamar(k);
                    dataKamar.put(k.getNomorKamar(), k);
                }
                for (Tamu t : penyimpanan.muatTamu()) {
                    dataTamu.put(t.getIdTamu(), t);
                }
                for (Reservasi r : penyimpanan.muatReservasi(dataTamu, dataKamar)) {
                    dataReservasi.put(r.getKodeReservasi(), r);
                }
                sinkronkanCounterId();
            } finally {
                sedangMemuat = sebelum;
            }
        } else {
            boolean sebelum = sedangMemuat;
            sedangMemuat = true;
            try {
                muatDataAwal();
            } finally {
                sedangMemuat = sebelum;
            }
            simpanJikaAktif();
        }
    }

    public void muatDataAwal() {
        boolean sebelum = sedangMemuat;
        sedangMemuat = true;
        try {
            tambahKamarStandar("101", 1, 450_000, 2, false);
            tambahKamarStandar("102", 1, 450_000, 2, true);
            tambahKamarStandar("103", 1, 475_000, 2, true);
            tambahKamarVIP("201", 2, 1_100_000, 4);
            tambahKamarVIP("202", 2, 1_100_000, 4);
            tambahKamarVIP("203", 2, 1_050_000, 4);

            Tamu tamu1 = daftarTamu("Reksa Mustofa", "3174011205060001", "reksa.mustofa@mail.com", Tamu.JENIS_VIP);
            Tamu tamu2 = daftarTamu("Anargya Raffa Bumi Natara", "3174022308060002", "anargya.raffa@mail.com", Tamu.JENIS_REGULER);
            Tamu tamu3 = daftarTamu("Rasya Aldrinov Aqil", "3275031401060003", "rasya.aldrinov@mail.com", Tamu.JENIS_MEMBER);
            daftarTamu("Wildan Muttaqin Wijaya", "3171040511060004", "wildan.muttaqin@mail.com", Tamu.JENIS_VIP);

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
        } finally {
            sedangMemuat = sebelum;
        }
        if (!sebelum) {
            try {
                simpanJikaAktif();
            } catch (HotelException e) {
                throw new IllegalStateException("Gagal menyimpan data awal: " + e.getMessage(), e);
            }
        }
    }

    // ================= KAMAR =================

    public Kamar tambahKamarStandar(String nomor, int lantai, double hargaDasar, int kapasitas, boolean sarapan)
            throws HotelException {
        Kamar kamar = new KamarStandar(nomor, lantai, hargaDasar, kapasitas, sarapan);
        simpanKamarBaru(kamar);
        return kamar;
    }

    public Kamar tambahKamarVIP(String nomor, int lantai, double hargaDasar, int kapasitas)
            throws HotelException {
        Kamar kamar = new KamarVIP(nomor, lantai, hargaDasar, kapasitas);
        simpanKamarBaru(kamar);
        return kamar;
    }

    private void simpanKamarBaru(Kamar kamar) throws HotelException {
        if (dataKamar.containsKey(kamar.getNomorKamar())) {
            throw new HotelException("Nomor kamar " + kamar.getNomorKamar() + " sudah terdaftar.");
        }
        hotel.tambahKamar(kamar);
        dataKamar.put(kamar.getNomorKamar(), kamar);
        simpanJikaAktif();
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
        simpanJikaAktif();
    }

    public List<Kamar> ambilSemuaKamar() {
        return new ArrayList<>(dataKamar.values());
    }

    public List<Kamar> cariKamarTersedia(LocalDate tanggalMasuk, LocalDate tanggalKeluar) throws HotelException {
        validasiRentangTanggal(tanggalMasuk, tanggalKeluar);
        List<Kamar> hasil = new ArrayList<>();
        for (Kamar kamar : dataKamar.values()) {
            boolean bentrok = dataReservasi.values().stream()
                    .filter(r -> r.getKamar().getNomorKamar().equalsIgnoreCase(kamar.getNomorKamar()))
                    .anyMatch(r -> r.isBentrokDengan(tanggalMasuk, tanggalKeluar));
            if (!bentrok) {
                hasil.add(kamar);
            }
        }
        return hasil;
    }

    // ================= TAMU =================

    public Tamu daftarTamu(String nama, String nomorKtp, String email, String jenisAnggota)
            throws HotelException {
        if (nomorKtp == null || nomorKtp.isBlank()) {
            throw new HotelException("Nomor KTP wajib diisi.");
        }
        boolean duplikatKtp = dataTamu.values().stream()
                .anyMatch(t -> t.getNomorKtp().equalsIgnoreCase(nomorKtp.trim()));
        if (duplikatKtp) {
            throw new HotelException("Nomor KTP '" + nomorKtp.trim() + "' sudah terdaftar.");
        }
        String idBaru = String.format("TM-%03d", urutanTamu);
        Tamu tamu = new Tamu(idBaru, nama, nomorKtp, email, jenisAnggota);
        urutanTamu++;
        dataTamu.put(idBaru, tamu);
        simpanJikaAktif();
        return tamu;
    }

    public Tamu ubahJenisAnggota(String idTamu, String jenisBaru) throws HotelException {
        Tamu tamu = dataTamu.get(idTamu);
        if (tamu == null) {
            throw new HotelException("Tamu " + idTamu + " tidak ditemukan.");
        }
        tamu.setJenisAnggota(jenisBaru);
        simpanJikaAktif();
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
        simpanJikaAktif();
    }

    public List<Tamu> ambilSemuaTamu() {
        return new ArrayList<>(dataTamu.values());
    }

    // ================= RESERVASI & PEMBAYARAN =================

    public Reservasi buatReservasi(
            String idTamu,
            String nomorKamar,
            LocalDate tanggalMasuk,
            LocalDate tanggalKeluar,
            int jumlahTamu) throws HotelException {
        validasiRentangTanggal(tanggalMasuk, tanggalKeluar);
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
                .anyMatch(r -> r.isBentrokDengan(tanggalMasuk, tanggalKeluar));
        if (bentrok) {
            throw new HotelException("Kamar " + kamar.getNomorKamar() + " sudah dipesan pada tanggal tersebut.");
        }

        String kodeBaru = String.format("RSV-%03d", urutanReservasi);
        Reservasi reservasi = new Reservasi(kodeBaru, tamu, kamar, tanggalMasuk, tanggalKeluar, jumlahTamu);
        urutanReservasi++;
        if (kamar.isTersedia()) {
            kamar.tandaiDipesan();
        }
        dataReservasi.put(kodeBaru, reservasi);
        simpanJikaAktif();
        return reservasi;
    }

    public void lakukanCheckIn(String kodeReservasi) throws HotelException {
        cariReservasi(kodeReservasi).checkIn();
        simpanJikaAktif();
    }

    public void lakukanCheckOut(String kodeReservasi) throws HotelException {
        Reservasi r = cariReservasi(kodeReservasi);
        r.checkOut();
        sinkronkanStatusKamar(r.getKamar());
        simpanJikaAktif();
    }

    public void batalkanReservasi(String kodeReservasi) throws HotelException {
        Reservasi r = cariReservasi(kodeReservasi);
        r.batalkan();
        sinkronkanStatusKamar(r.getKamar());
        simpanJikaAktif();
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
        String idBayar = String.format("BYR-%03d", urutanPembayaran);
        Pembayaran bukti = r.prosesPembayaran(idBayar, metode, nominalBayar);
        urutanPembayaran++;
        simpanJikaAktif();
        return bukti;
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
        boolean adaPesananAktif = dataReservasi.values().stream()
                .filter(r -> r.getKamar().getNomorKamar().equalsIgnoreCase(kamar.getNomorKamar()))
                .anyMatch(r -> Reservasi.STATUS_MENUNGGU.equals(r.getStatus())
                        || Reservasi.STATUS_TERKONFIRMASI.equals(r.getStatus()));
        if (adaPesananAktif) {
            if (kamar.isTersedia()) {
                kamar.tandaiDipesan();
            }
        } else {
            kamar.tandaiTersedia();
        }
    }

    private void validasiRentangTanggal(LocalDate tanggalMasuk, LocalDate tanggalKeluar) throws HotelException {
        if (tanggalMasuk == null || tanggalKeluar == null) {
            throw new HotelException("Tanggal masuk dan tanggal keluar wajib diisi.");
        }
        if (tanggalMasuk.isBefore(LocalDate.now())) {
            throw new HotelException("Tanggal masuk tidak boleh di masa lalu.");
        }
        if (!tanggalKeluar.isAfter(tanggalMasuk)) {
            throw new HotelException("Tanggal keluar harus setelah tanggal masuk.");
        }
    }

    private void simpanJikaAktif() throws HotelException {
        if (!sedangMemuat && penyimpanan != null) {
            penyimpanan.simpanSemua(dataKamar.values(), dataTamu.values(), dataReservasi.values());
        }
    }

    private void bersihkanDataInternal() {
        List<Kamar> daftarLama = new ArrayList<>(hotel.getDaftarKamar());
        for (Kamar k : daftarLama) {
            hotel.hapusKamar(k.getNomorKamar());
        }
        dataKamar.clear();
        dataTamu.clear();
        dataReservasi.clear();
    }

    private void sinkronkanCounterId() {
        int maxTamu = 0;
        for (String idTamu : dataTamu.keySet()) {
            maxTamu = Math.max(maxTamu, ekstrakAngkaId(idTamu, "TM-"));
        }
        int maxReservasi = 0;
        int maxPembayaran = 0;
        for (Reservasi r : dataReservasi.values()) {
            maxReservasi = Math.max(maxReservasi, ekstrakAngkaId(r.getKodeReservasi(), "RSV-"));
            if (r.getPembayaran() != null) {
                maxPembayaran = Math.max(maxPembayaran, ekstrakAngkaId(r.getPembayaran().getIdPembayaran(), "BYR-"));
            }
        }
        urutanTamu = maxTamu + 1;
        urutanReservasi = maxReservasi + 1;
        urutanPembayaran = maxPembayaran + 1;
    }

    private static int ekstrakAngkaId(String id, String prefix) {
        if (id == null || !id.startsWith(prefix)) {
            return 0;
        }
        try {
            return Integer.parseInt(id.substring(prefix.length()).trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
