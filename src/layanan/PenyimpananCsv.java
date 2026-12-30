package layanan;

import exception.HotelException;
import model.Kamar;
import model.KamarStandar;
import model.KamarVIP;
import model.Pembayaran;
import model.Reservasi;
import model.Tamu;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Lapisan layanan khusus persistensi data master dan transaksi ke berkas CSV (SRP).
 */
public class PenyimpananCsv {

    public static final String FILE_KAMAR = "kamar.csv";
    public static final String FILE_TAMU = "tamu.csv";
    public static final String FILE_RESERVASI = "reservasi.csv";

    private static final String HEADER_KAMAR =
            "nomorKamar,tipeKamar,lantai,hargaDasar,kapasitas,termasukSarapan,status";
    private static final String HEADER_TAMU =
            "idTamu,nama,nomorKtp,email,jenisAnggota";
    private static final String HEADER_RESERVASI =
            "kodeReservasi,idTamu,nomorKamar,tanggalMasuk,tanggalKeluar,jumlahTamu,status,"
                    + "idPembayaran,metodeBayar,totalTagihan,biayaAdmin,nominalBayar,tanggalBayar";

    private static final DateTimeFormatter FORMAT_TANGGAL_BAYAR = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final Path direktoriData;

    public PenyimpananCsv() {
        this(Path.of("data"));
    }

    public PenyimpananCsv(Path direktoriData) {
        this.direktoriData = direktoriData;
    }

    public Path getDirektoriData() {
        return direktoriData;
    }

    public boolean sudahAdaData() {
        return Files.exists(direktoriData.resolve(FILE_KAMAR))
                || Files.exists(direktoriData.resolve(FILE_TAMU))
                || Files.exists(direktoriData.resolve(FILE_RESERVASI));
    }

    public void simpanSemua(
            Collection<Kamar> daftarKamar,
            Collection<Tamu> daftarTamu,
            Collection<Reservasi> daftarReservasi) throws HotelException {
        try {
            Files.createDirectories(direktoriData);
            simpanKamar(daftarKamar);
            simpanTamu(daftarTamu);
            simpanReservasi(daftarReservasi);
        } catch (IOException e) {
            throw new HotelException("Gagal menyimpan data ke folder '" + direktoriData + "': " + e.getMessage());
        }
    }

    private void simpanKamar(Collection<Kamar> daftarKamar) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append(HEADER_KAMAR).append('\n');
        for (Kamar k : daftarKamar) {
            boolean sarapan = (k instanceof KamarStandar ks) && ks.isTermasukSarapan();
            sb.append(gabungBarisCsv(
                    k.getNomorKamar(),
                    k.getTipeKamar(),
                    String.valueOf(k.getLantai()),
                    formatAngka(k.getHargaDasar()),
                    String.valueOf(k.getKapasitas()),
                    String.valueOf(sarapan),
                    k.getStatus()
            )).append('\n');
        }
        Files.writeString(direktoriData.resolve(FILE_KAMAR), sb.toString(), StandardCharsets.UTF_8);
    }

    private void simpanTamu(Collection<Tamu> daftarTamu) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append(HEADER_TAMU).append('\n');
        for (Tamu t : daftarTamu) {
            sb.append(gabungBarisCsv(
                    t.getIdTamu(),
                    t.getNama(),
                    t.getNomorKtp(),
                    t.getEmail(),
                    t.getJenisAnggota()
            )).append('\n');
        }
        Files.writeString(direktoriData.resolve(FILE_TAMU), sb.toString(), StandardCharsets.UTF_8);
    }

    private void simpanReservasi(Collection<Reservasi> daftarReservasi) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append(HEADER_RESERVASI).append('\n');
        for (Reservasi r : daftarReservasi) {
            Pembayaran p = r.getPembayaran();
            String idBayar = p != null ? p.getIdPembayaran() : "";
            String metode = p != null ? p.getMetode() : "";
            String totalTagihan = p != null ? formatAngka(p.getTotalTagihan()) : "";
            String biayaAdmin = p != null ? formatAngka(p.getBiayaAdmin()) : "";
            String nominalBayar = p != null ? formatAngka(p.getNominalBayar()) : "";
            String tanggalBayar = p != null ? p.getTanggalBayar().format(FORMAT_TANGGAL_BAYAR) : "";

            sb.append(gabungBarisCsv(
                    r.getKodeReservasi(),
                    r.getTamu().getIdTamu(),
                    r.getKamar().getNomorKamar(),
                    r.getTanggalMasuk().toString(),
                    r.getTanggalKeluar().toString(),
                    String.valueOf(r.getJumlahTamu()),
                    r.getStatus(),
                    idBayar,
                    metode,
                    totalTagihan,
                    biayaAdmin,
                    nominalBayar,
                    tanggalBayar
            )).append('\n');
        }
        Files.writeString(direktoriData.resolve(FILE_RESERVASI), sb.toString(), StandardCharsets.UTF_8);
    }

    public List<Kamar> muatKamar() throws HotelException {
        Path path = direktoriData.resolve(FILE_KAMAR);
        if (!Files.exists(path)) {
            return new ArrayList<>();
        }
        List<Kamar> hasil = new ArrayList<>();
        List<List<String>> rekaman = bacaRekamanDenganPenangananError(path, FILE_KAMAR);
        for (int i = 1; i < rekaman.size(); i++) {
            List<String> kolom = rekaman.get(i);
            int nomorBaris = i + 1;
            if (kolom.size() < 7) {
                throw new HotelException("Format tidak valid pada " + FILE_KAMAR + " baris " + nomorBaris
                        + ": diharapkan 7 kolom, ditemukan " + kolom.size() + ".");
            }
            try {
                String nomorKamar = kolom.get(0);
                String tipeKamar = kolom.get(1);
                int lantai = Integer.parseInt(kolom.get(2).trim());
                double hargaDasar = Double.parseDouble(kolom.get(3).trim());
                int kapasitas = Integer.parseInt(kolom.get(4).trim());
                boolean termasukSarapan = Boolean.parseBoolean(kolom.get(5).trim());
                String status = kolom.get(6);

                Kamar kamar;
                if ("Standar".equalsIgnoreCase(tipeKamar.trim())) {
                    kamar = new KamarStandar(nomorKamar, lantai, hargaDasar, kapasitas, termasukSarapan);
                } else if ("VIP".equalsIgnoreCase(tipeKamar.trim())) {
                    kamar = new KamarVIP(nomorKamar, lantai, hargaDasar, kapasitas);
                } else {
                    throw new HotelException("Tipe kamar tidak dikenal '" + tipeKamar + "'.");
                }
                kamar.pulihkanStatus(status);
                hasil.add(kamar);
            } catch (NumberFormatException e) {
                throw new HotelException("Angka tidak valid pada " + FILE_KAMAR + " baris " + nomorBaris
                        + ": " + e.getMessage());
            } catch (HotelException e) {
                throw new HotelException("Data tidak valid pada " + FILE_KAMAR + " baris " + nomorBaris
                        + ": " + e.getMessage());
            }
        }
        return hasil;
    }

    public List<Tamu> muatTamu() throws HotelException {
        Path path = direktoriData.resolve(FILE_TAMU);
        if (!Files.exists(path)) {
            return new ArrayList<>();
        }
        List<Tamu> hasil = new ArrayList<>();
        List<List<String>> rekaman = bacaRekamanDenganPenangananError(path, FILE_TAMU);
        for (int i = 1; i < rekaman.size(); i++) {
            List<String> kolom = rekaman.get(i);
            int nomorBaris = i + 1;
            if (kolom.size() < 5) {
                throw new HotelException("Format tidak valid pada " + FILE_TAMU + " baris " + nomorBaris
                        + ": diharapkan 5 kolom, ditemukan " + kolom.size() + ".");
            }
            try {
                Tamu tamu = new Tamu(
                        kolom.get(0),
                        kolom.get(1),
                        kolom.get(2),
                        kolom.get(3),
                        kolom.get(4)
                );
                hasil.add(tamu);
            } catch (HotelException e) {
                throw new HotelException("Data tidak valid pada " + FILE_TAMU + " baris " + nomorBaris
                        + ": " + e.getMessage());
            }
        }
        return hasil;
    }

    public List<Reservasi> muatReservasi(Map<String, Tamu> petaTamu, Map<String, Kamar> petaKamar)
            throws HotelException {
        Path path = direktoriData.resolve(FILE_RESERVASI);
        if (!Files.exists(path)) {
            return new ArrayList<>();
        }
        List<Reservasi> hasil = new ArrayList<>();
        List<List<String>> rekaman = bacaRekamanDenganPenangananError(path, FILE_RESERVASI);
        for (int i = 1; i < rekaman.size(); i++) {
            List<String> kolom = rekaman.get(i);
            int nomorBaris = i + 1;
            if (kolom.size() < 13) {
                throw new HotelException("Format tidak valid pada " + FILE_RESERVASI + " baris " + nomorBaris
                        + ": diharapkan 13 kolom, ditemukan " + kolom.size() + ".");
            }
            try {
                String kodeReservasi = kolom.get(0);
                String idTamu = kolom.get(1).trim();
                String nomorKamar = kolom.get(2).trim();
                LocalDate tanggalMasuk = LocalDate.parse(kolom.get(3).trim());
                LocalDate tanggalKeluar = LocalDate.parse(kolom.get(4).trim());
                int jumlahTamu = Integer.parseInt(kolom.get(5).trim());
                String status = kolom.get(6);

                Tamu tamu = petaTamu.get(idTamu);
                Kamar kamar = petaKamar.get(nomorKamar);
                if (tamu == null || kamar == null) {
                    System.err.println("Peringatan: melewati " + FILE_RESERVASI + " baris " + nomorBaris
                            + " (" + kodeReservasi + ") karena referensi tamu '" + idTamu
                            + "' atau kamar '" + nomorKamar + "' tidak ditemukan.");
                    continue;
                }

                Pembayaran pembayaran = null;
                String idPembayaran = kolom.get(7).trim();
                if (!idPembayaran.isEmpty()) {
                    String metodeBayar = kolom.get(8).trim();
                    double totalTagihan = Double.parseDouble(kolom.get(9).trim());
                    double biayaAdmin = Double.parseDouble(kolom.get(10).trim());
                    double nominalBayar = Double.parseDouble(kolom.get(11).trim());
                    LocalDateTime tanggalBayar = LocalDateTime.parse(kolom.get(12).trim(), FORMAT_TANGGAL_BAYAR);
                    pembayaran = Pembayaran.pulihkan(
                            idPembayaran, kodeReservasi.trim(), metodeBayar,
                            totalTagihan, biayaAdmin, nominalBayar, tanggalBayar);
                }

                Reservasi reservasi = Reservasi.pulihkan(
                        kodeReservasi, tamu, kamar, tanggalMasuk, tanggalKeluar,
                        jumlahTamu, status, pembayaran);
                hasil.add(reservasi);
            } catch (NumberFormatException | DateTimeParseException e) {
                throw new HotelException("Format nilai tidak valid pada " + FILE_RESERVASI + " baris " + nomorBaris
                        + ": " + e.getMessage());
            } catch (HotelException e) {
                throw new HotelException("Data tidak valid pada " + FILE_RESERVASI + " baris " + nomorBaris
                        + ": " + e.getMessage());
            }
        }
        return hasil;
    }

    private List<List<String>> bacaRekamanDenganPenangananError(Path path, String namaFile) throws HotelException {
        try {
            return bacaSemuaRekaman(path);
        } catch (IOException e) {
            throw new HotelException("Gagal membaca berkas " + namaFile + ": " + e.getMessage());
        }
    }

    private static List<List<String>> bacaSemuaRekaman(Path path) throws IOException {
        String isi = Files.readString(path, StandardCharsets.UTF_8);
        if (isi.startsWith("\uFEFF")) {
            isi = isi.substring(1);
        }
        List<List<String>> rekaman = new ArrayList<>();
        List<String> barisSaatIni = new ArrayList<>();
        StringBuilder kolom = new StringBuilder();
        boolean dalamKutip = false;
        boolean adaIsiBaris = false;

        int n = isi.length();
        for (int i = 0; i < n; i++) {
            char c = isi.charAt(i);
            if (dalamKutip) {
                if (c == '"') {
                    if (i + 1 < n && isi.charAt(i + 1) == '"') {
                        kolom.append('"');
                        i++;
                    } else {
                        dalamKutip = false;
                    }
                } else {
                    kolom.append(c);
                }
                adaIsiBaris = true;
            } else {
                if (c == '"') {
                    dalamKutip = true;
                    adaIsiBaris = true;
                } else if (c == ',') {
                    barisSaatIni.add(kolom.toString());
                    kolom.setLength(0);
                    adaIsiBaris = true;
                } else if (c == '\r' || c == '\n') {
                    if (c == '\r' && i + 1 < n && isi.charAt(i + 1) == '\n') {
                        i++;
                    }
                    if (adaIsiBaris || !barisSaatIni.isEmpty()) {
                        barisSaatIni.add(kolom.toString());
                        rekaman.add(barisSaatIni);
                        barisSaatIni = new ArrayList<>();
                        kolom.setLength(0);
                        adaIsiBaris = false;
                    }
                } else {
                    kolom.append(c);
                    adaIsiBaris = true;
                }
            }
        }
        if (adaIsiBaris || !barisSaatIni.isEmpty()) {
            barisSaatIni.add(kolom.toString());
            rekaman.add(barisSaatIni);
        }
        return rekaman;
    }

    public static String escapeCsv(String nilai) {
        if (nilai == null) {
            return "";
        }
        boolean perluKutip = false;
        for (int i = 0; i < nilai.length(); i++) {
            char c = nilai.charAt(i);
            if (c == ',' || c == '"' || c == '\n' || c == '\r') {
                perluKutip = true;
                break;
            }
        }
        if (!perluKutip) {
            return nilai;
        }
        return "\"" + nilai.replace("\"", "\"\"") + "\"";
    }

    public static String gabungBarisCsv(String... kolom) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < kolom.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escapeCsv(kolom[i]));
        }
        return sb.toString();
    }

    public static List<String> parseBarisCsv(String baris) {
        List<String> hasil = new ArrayList<>();
        if (baris == null) {
            return hasil;
        }
        StringBuilder kolom = new StringBuilder();
        boolean dalamKutip = false;
        int n = baris.length();
        for (int i = 0; i < n; i++) {
            char c = baris.charAt(i);
            if (dalamKutip) {
                if (c == '"') {
                    if (i + 1 < n && baris.charAt(i + 1) == '"') {
                        kolom.append('"');
                        i++;
                    } else {
                        dalamKutip = false;
                    }
                } else {
                    kolom.append(c);
                }
            } else {
                if (c == '"') {
                    dalamKutip = true;
                } else if (c == ',') {
                    hasil.add(kolom.toString());
                    kolom.setLength(0);
                } else {
                    kolom.append(c);
                }
            }
        }
        hasil.add(kolom.toString());
        return hasil;
    }

    private static String formatAngka(double nilai) {
        return BigDecimal.valueOf(nilai).stripTrailingZeros().toPlainString();
    }
}
