package com.hotelreservation.service;

import com.hotelreservation.model.Hotel;
import com.hotelreservation.model.Pembayaran;
import com.hotelreservation.model.Reservasi;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Generator dokumen PDF 1.4 murni (tanpa dependensi eksternal) untuk mengekspor
 * kuitansi resmi pembayaran hotel dalam format halaman A4 portrait siap cetak.
 */
public final class KwitansiPdfExporter {

    private static final double PAGE_WIDTH = 595.0;
    private static final double PAGE_HEIGHT = 842.0;
    private static final double MARGIN = 44.0;

    private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter FMT_TANGGAL = DateTimeFormatter.ofPattern("dd MMM yyyy", ID_LOCALE);
    private static final DateTimeFormatter FMT_WAKTU = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", ID_LOCALE);

    private KwitansiPdfExporter() {
    }

    public static Path eksporPdf(Hotel hotel, Reservasi reservasi, Pembayaran pembayaran, Path targetFile)
            throws IOException {
        if (pembayaran == null) {
            throw new IllegalArgumentException("Data pembayaran tidak boleh null.");
        }
        if (targetFile == null) {
            throw new IllegalArgumentException("Path file tujuan tidak boleh null.");
        }

        String contentStream = bangunContentStream(hotel, reservasi, pembayaran);
        byte[] streamBytes = contentStream.getBytes(StandardCharsets.ISO_8859_1);
        byte[] pdfBytes = rakitDokumenPdf(streamBytes);

        if (targetFile.getParent() != null) {
            Files.createDirectories(targetFile.getParent());
        }
        Files.write(targetFile, pdfBytes);
        return targetFile;
    }

    private static String bangunContentStream(Hotel hotel, Reservasi reservasi, Pembayaran pembayaran) {
        StringBuilder cs = new StringBuilder();
        double kontenLebar = PAGE_WIDTH - (2 * MARGIN);
        String namaHotel = (hotel != null) ? hotel.getNamaHotel() : "Grand Nusantara Hotel";
        String alamatHotel = (hotel != null) ? hotel.getAlamat() : "";

        // Aksen emas teratas
        isiPersegi(cs, 0, PAGE_HEIGHT - 8, PAGE_WIDTH, 8, 0.773, 0.608, 0.153);

        // Header banner gelap
        double headerY = PAGE_HEIGHT - 108;
        isiPersegi(cs, MARGIN, headerY, kontenLebar, 84, 0.067, 0.094, 0.153);
        teks(cs, "F2", 16, MARGIN + 20, headerY + 52, namaHotel.toUpperCase(ID_LOCALE), 1, 1, 1);
        teks(cs, "F1", 9.5, MARGIN + 20, headerY + 34, alamatHotel, 0.82, 0.84, 0.87);
        teks(cs, "F2", 10, MARGIN + 20, headerY + 14, "KWITANSI PEMBAYARAN RESMI", 0.965, 0.847, 0.549);

        // Badge status di kanan header
        String statusTeks = pembayaran.isLunas() ? "LUNAS" : "BELUM LUNAS";
        double badgeW = 92;
        double badgeX = MARGIN + kontenLebar - badgeW - 18;
        double badgeY = headerY + 30;
        if (pembayaran.isLunas()) {
            isiPersegi(cs, badgeX, badgeY, badgeW, 24, 0.863, 0.988, 0.906);
            teks(cs, "F2", 10.5, badgeX + 27, badgeY + 8, statusTeks, 0.082, 0.502, 0.239);
        } else {
            isiPersegi(cs, badgeX, badgeY, badgeW, 24, 0.996, 0.953, 0.780);
            teks(cs, "F2", 9.5, badgeX + 12, badgeY + 8, statusTeks, 0.706, 0.325, 0.035);
        }

        // Dua kolom info: Informasi Transaksi (kiri) & Informasi Tamu (kanan)
        double y = headerY - 26;
        double colKiriX = MARGIN;
        double colKananX = MARGIN + (kontenLebar / 2.0) + 12;

        teks(cs, "F2", 9, colKiriX, y, "INFORMASI TRANSAKSI", 0.420, 0.447, 0.502);
        teks(cs, "F2", 9, colKananX, y, "INFORMASI TAMU", 0.420, 0.447, 0.502);
        garisHorizontal(cs, MARGIN, y - 6, kontenLebar, 0.918, 0.918, 0.918);

        double yInfo = y - 22;
        barisLabelNilai(cs, colKiriX, yInfo, "ID Pembayaran", pembayaran.getIdPembayaran());
        barisLabelNilai(cs, colKiriX, yInfo - 20, "Kode Reservasi", pembayaran.getKodeReservasi());
        barisLabelNilai(cs, colKiriX, yInfo - 40, "Tanggal Bayar", pembayaran.getTanggalBayar().format(FMT_WAKTU));
        barisLabelNilai(cs, colKiriX, yInfo - 60, "Metode Bayar", pembayaran.getMetode().getLabel());

        if (reservasi != null) {
            barisLabelNilai(cs, colKananX, yInfo, "Nama Tamu", reservasi.getTamu().getNama());
            barisLabelNilai(cs, colKananX, yInfo - 20, "ID Tamu", reservasi.getTamu().getIdTamu());
            barisLabelNilai(cs, colKananX, yInfo - 40, "Keanggotaan", reservasi.getTamu().getTipeMember().getLabelBadge());
            String kontak = reservasi.getTamu().getNomorTelepon();
            if (kontak == null || kontak.isBlank()) {
                kontak = reservasi.getTamu().getEmail();
            }
            barisLabelNilai(cs, colKananX, yInfo - 60, "Kontak", kontak);
            y = yInfo - 92;
        } else {
            barisLabelNilai(cs, colKananX, yInfo, "Catatan", "Transaksi terverifikasi");
            y = yInfo - 92;
        }

        // Kartu Detail Menginap (jika reservasi tersedia)
        if (reservasi != null) {
            double cardH = 82;
            double cardY = y - cardH + 14;
            isiDanBingkaiPersegi(cs, MARGIN, cardY, kontenLebar, cardH,
                    0.980, 0.957, 0.882, 0.918, 0.863, 0.718);

            teks(cs, "F2", 9, MARGIN + 14, cardY + cardH - 18, "DETAIL MENGINAP", 0.541, 0.380, 0.063);
            String infoKamar = "Kamar " + reservasi.getKamar().getNomorKamar()
                    + " - " + reservasi.getKamar().getNamaKamar()
                    + " (" + reservasi.getKamar().getTipeKamar() + ")";
            teks(cs, "F2", 11, MARGIN + 14, cardY + cardH - 36, infoKamar, 0.067, 0.094, 0.153);

            String detailWaktu = "Check-In: " + reservasi.getTanggalCheckIn().format(FMT_TANGGAL)
                    + "   |   Check-Out: " + reservasi.getTanggalCheckOut().format(FMT_TANGGAL);
            teks(cs, "F1", 9.5, MARGIN + 14, cardY + cardH - 54, detailWaktu, 0.216, 0.255, 0.318);

            String detailDurasi = "Durasi: " + reservasi.hitungJumlahMalam() + " malam   |   Jumlah Tamu: "
                    + reservasi.getJumlahTamu() + " orang";
            teks(cs, "F1", 9.5, MARGIN + 14, cardY + cardH - 70, detailDurasi, 0.216, 0.255, 0.318);

            y = cardY - 28;
        }

        // Tabel Rincian Pembayaran
        teks(cs, "F2", 9.5, MARGIN, y, "RINCIAN PEMBAYARAN", 0.420, 0.447, 0.502);
        garisHorizontal(cs, MARGIN, y - 6, kontenLebar, 0.820, 0.835, 0.859);
        y -= 24;

        if (reservasi != null) {
            String labelBiayaKamar = String.format(ID_LOCALE, "Biaya Kamar (%s x %d malam)",
                    formatRupiah(reservasi.getKamar().hitungHargaPerMalam()), reservasi.hitungJumlahMalam());
            barisRincian(cs, MARGIN, kontenLebar, y, labelBiayaKamar, formatRupiah(reservasi.hitungBiayaKamar()), false);
            y -= 20;

            double diskon = reservasi.hitungDiskon();
            if (diskon > 0) {
                String labelDiskon = "Diskon Keanggotaan (" + reservasi.getTamu().getTipeMember().getLabel() + ")";
                barisRincian(cs, MARGIN, kontenLebar, y, labelDiskon, "- " + formatRupiah(diskon), false);
                y -= 20;
            }
        }

        barisRincian(cs, MARGIN, kontenLebar, y, "Tagihan Kamar", formatRupiah(pembayaran.getTotalTagihan()), false);
        y -= 20;
        barisRincian(cs, MARGIN, kontenLebar, y,
                "Biaya Admin (" + pembayaran.getMetode().getLabel() + ")",
                formatRupiah(pembayaran.getBiayaAdmin()), false);
        y -= 14;

        // Kotak Total Dibayar
        double totalBoxH = 34;
        double totalBoxY = y - totalBoxH + 6;
        isiPersegi(cs, MARGIN, totalBoxY, kontenLebar, totalBoxH, 0.980, 0.957, 0.882);
        teks(cs, "F2", 11, MARGIN + 12, totalBoxY + 12, "TOTAL DIBAYAR", 0.067, 0.094, 0.153);
        teksKanan(cs, "F2", 13, MARGIN + kontenLebar - 12, totalBoxY + 11,
                formatRupiah(pembayaran.hitungTotalDibayar()), 0.020, 0.588, 0.412);

        y = totalBoxY - 22;
        barisRincian(cs, MARGIN, kontenLebar, y, "Nominal Dibayar", formatRupiah(pembayaran.getNominalBayar()), false);
        y -= 20;
        barisRincian(cs, MARGIN, kontenLebar, y, "Kembalian", formatRupiah(pembayaran.hitungKembalian()), false);

        // Footer dokumen
        double footerY = 66;
        garisHorizontal(cs, MARGIN, footerY + 22, kontenLebar, 0.918, 0.918, 0.918);
        teks(cs, "F2", 9.5, MARGIN, footerY + 6,
                "Terima kasih telah memilih " + namaHotel + ".", 0.067, 0.094, 0.153);
        teks(cs, "F1", 8.5, MARGIN, footerY - 8,
                "Kuitansi ini sah dan diterbitkan secara elektronik oleh Sistem Reservasi Hotel.", 0.420, 0.447, 0.502);

        return cs.toString();
    }

    private static void barisLabelNilai(StringBuilder cs, double x, double y, String label, String nilai) {
        teks(cs, "F1", 9, x, y, label, 0.420, 0.447, 0.502);
        teks(cs, "F2", 9.5, x + 84, y, ": " + amanTeks(nilai), 0.067, 0.094, 0.153);
    }

    private static void barisRincian(
            StringBuilder cs, double x, double lebar, double y, String label, String nilai, boolean bold) {
        String font = bold ? "F2" : "F1";
        teks(cs, font, 10, x + 4, y, label, 0.216, 0.255, 0.318);
        teksKanan(cs, bold ? "F2" : "F1", 10, x + lebar - 4, y, nilai, 0.067, 0.094, 0.153);
    }

    private static void isiPersegi(
            StringBuilder cs, double x, double y, double w, double h, double r, double g, double b) {
        cs.append(String.format(Locale.US, "q %.3f %.3f %.3f rg %.2f %.2f %.2f %.2f re f Q%n",
                r, g, b, x, y, w, h));
    }

    private static void isiDanBingkaiPersegi(
            StringBuilder cs, double x, double y, double w, double h,
            double fr, double fg, double fb, double sr, double sg, double sb) {
        cs.append(String.format(Locale.US,
                "q %.3f %.3f %.3f rg %.3f %.3f %.3f RG 0.8 w %.2f %.2f %.2f %.2f re B Q%n",
                fr, fg, fb, sr, sg, sb, x, y, w, h));
    }

    private static void garisHorizontal(
            StringBuilder cs, double x, double y, double lebar, double r, double g, double b) {
        cs.append(String.format(Locale.US, "q %.3f %.3f %.3f RG 0.7 w %.2f %.2f m %.2f %.2f l S Q%n",
                r, g, b, x, y, x + lebar, y));
    }

    private static void teks(
            StringBuilder cs, String font, double ukuran, double x, double y,
            String teks, double r, double g, double b) {
        String escaped = escapePdf(amanTeks(teks));
        cs.append(String.format(Locale.US,
                "BT /%s %.1f Tf %.3f %.3f %.3f rg 1 0 0 1 %.2f %.2f Tm (%s) Tj ET%n",
                font, ukuran, r, g, b, x, y, escaped));
    }

    private static void teksKanan(
            StringBuilder cs, String font, double ukuran, double xKanan, double y,
            String teks, double r, double g, double b) {
        String bersih = amanTeks(teks);
        double perkiraanLebar = bersih.length() * ukuran * 0.52;
        teks(cs, font, ukuran, Math.max(MARGIN, xKanan - perkiraanLebar), y, bersih, r, g, b);
    }

    private static String formatRupiah(double nilai) {
        NumberFormat fmt = NumberFormat.getNumberInstance(ID_LOCALE);
        fmt.setMaximumFractionDigits(0);
        return "Rp" + fmt.format(Math.round(nilai));
    }

    private static String amanTeks(String raw) {
        if (raw == null) {
            return "-";
        }
        String diganti = raw
                .replace('\u2605', '*')  // bintang
                .replace('\u2022', '-')  // bullet
                .replace('\u2014', '-')  // em-dash
                .replace('\u2013', '-')  // en-dash
                .replace('\u2192', '>'); // panah
        StringBuilder out = new StringBuilder(diganti.length());
        for (int i = 0; i < diganti.length(); i++) {
            char ch = diganti.charAt(i);
            if (ch >= 0x20 && ch <= 0x7E) {
                out.append(ch);
            } else if (ch >= 0xA0 && ch <= 0xFF) {
                out.append(ch);
            } else {
                out.append(' ');
            }
        }
        return out.toString();
    }

    private static String escapePdf(String text) {
        return text
                .replace("\\", "\\\\")
                .replace("(", "\\(")
                .replace(")", "\\)");
    }

    private static byte[] rakitDokumenPdf(byte[] streamBytes) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        tulisAscii(bos, "%PDF-1.4\n");

        int[] offsets = new int[7]; // index 1..6

        // 1: Catalog
        offsets[1] = bos.size();
        tulisAscii(bos, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        // 2: Pages
        offsets[2] = bos.size();
        tulisAscii(bos, "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");

        // 3: Page
        offsets[3] = bos.size();
        tulisAscii(bos, String.format(Locale.US,
                "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 %.0f %.0f] "
                        + "/Resources << /Font << /F1 4 0 R /F2 5 0 R >> >> /Contents 6 0 R >>\nendobj\n",
                PAGE_WIDTH, PAGE_HEIGHT));

        // 4: Font F1 (Helvetica)
        offsets[4] = bos.size();
        tulisAscii(bos, "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>\nendobj\n");

        // 5: Font F2 (Helvetica-Bold)
        offsets[5] = bos.size();
        tulisAscii(bos, "5 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>\nendobj\n");

        // 6: Content Stream
        offsets[6] = bos.size();
        tulisAscii(bos, "6 0 obj\n<< /Length " + streamBytes.length + " >>\nstream\n");
        bos.write(streamBytes);
        tulisAscii(bos, "\nendstream\nendobj\n");

        // XRef table
        int xrefOffset = bos.size();
        tulisAscii(bos, "xref\n0 7\n");
        tulisAscii(bos, "0000000000 65535 f \n");
        for (int i = 1; i <= 6; i++) {
            tulisAscii(bos, String.format(Locale.US, "%010d 00000 n \n", offsets[i]));
        }

        tulisAscii(bos, "trailer\n<< /Size 7 /Root 1 0 R >>\nstartxref\n");
        tulisAscii(bos, xrefOffset + "\n%%EOF\n");

        return bos.toByteArray();
    }

    private static void tulisAscii(ByteArrayOutputStream bos, String text) throws IOException {
        bos.write(text.getBytes(StandardCharsets.ISO_8859_1));
    }
}
