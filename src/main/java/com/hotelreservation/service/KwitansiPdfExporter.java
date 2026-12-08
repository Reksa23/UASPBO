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
 * Generator dokumen PDF 1.4 murni (tanpa dependensi eksternal) bergaya folio hotel bintang 5
 * dengan perpaduan tipografi Serif editorial (Times-Roman/Bold/Italic) dan Sans-Serif modern
 * (Helvetica/Bold), tata letak proporsional, stempel resmi, dan tanda tangan penanggung jawab.
 */
public final class KwitansiPdfExporter {

    private static final double PAGE_WIDTH = 595.0;
    private static final double PAGE_HEIGHT = 842.0;
    private static final double MARGIN = 44.0;
    private static final double KONTEN_LEBAR = PAGE_WIDTH - (2 * MARGIN);
    private static final double KANAN_X = PAGE_WIDTH - MARGIN;

    private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter FMT_TANGGAL = DateTimeFormatter.ofPattern("dd MMM yyyy", ID_LOCALE);
    private static final DateTimeFormatter FMT_TANGGAL_PANJANG = DateTimeFormatter.ofPattern("dd MMMM yyyy", ID_LOCALE);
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
        double centerX = PAGE_WIDTH / 2.0;

        String namaHotel = (hotel != null) ? hotel.getNamaHotel() : "Grand Nusantara Hotel";
        String alamatHotel = (hotel != null) ? hotel.getAlamat() : "Jl. Jenderal Sudirman No. 88, Jakarta";

        // 1. Bingkai stationery ganda bernuansa champagne gold & trim emas atas
        isiPersegi(cs, 0, PAGE_HEIGHT - 5, PAGE_WIDTH, 5, 0.773, 0.608, 0.153);
        bingkaiPersegi(cs, 22, 22, PAGE_WIDTH - 44, PAGE_HEIGHT - 44, 0.773, 0.608, 0.153, 1.0);
        bingkaiPersegi(cs, 26, 26, PAGE_WIDTH - 52, PAGE_HEIGHT - 52, 0.910, 0.875, 0.773, 0.55);

        // 2. Masthead hotel mewah terpusat (Logo Mahkota + Serif Bold + Tagline Italic)
        gambarMahkotaEmas(cs, centerX, 780);
        teksTengah(cs, "F4", 20.0, centerX, 750, namaHotel.toUpperCase(ID_LOCALE), 0.071, 0.094, 0.149, 2.2);

        // Pembatas ornamen belah ketupat emas di bawah nama hotel
        garisHorizontal(cs, centerX - 110, 740, 96, 0.773, 0.608, 0.153, 0.7);
        gambarBelahKetupatEmas(cs, centerX, 740, 3.2);
        garisHorizontal(cs, centerX + 14, 740, 96, 0.773, 0.608, 0.153, 0.7);

        teksTengah(cs, "F5", 10.0, centerX, 725,
                "Luxury Boutique Hotel & Executive Residences", 0.541, 0.416, 0.133, 0.4);
        teksTengah(cs, "F1", 8.0, centerX, 711,
                alamatHotel + "   |   Telp. (021) 5790-8888   |   concierge@grandnusantara.co.id",
                0.392, 0.455, 0.545, 0.0);

        // 3. Executive Folio Banner (#121826 obsidian + garis aksen emas)
        double bannerH = 54;
        double bannerY = 640;
        isiPersegi(cs, MARGIN, bannerY, KONTEN_LEBAR, bannerH, 0.071, 0.094, 0.149);
        garisHorizontal(cs, MARGIN, bannerY + bannerH, KONTEN_LEBAR, 0.773, 0.608, 0.153, 1.4);
        garisHorizontal(cs, MARGIN, bannerY, KONTEN_LEBAR, 0.773, 0.608, 0.153, 1.4);

        teks(cs, "F2", 7.8, MARGIN + 18, bannerY + 35,
                "OFFICIAL GUEST FOLIO & PAYMENT RECEIPT", 0.898, 0.780, 0.482, 1.4);
        teks(cs, "F4", 13.5, MARGIN + 18, bannerY + 15,
                "No. Kuitansi : " + pembayaran.getIdPembayaran(), 1.0, 1.0, 1.0, 0.2);

        String statusTeks = pembayaran.isLunas() ? "LUNAS" : "BELUM LUNAS";
        double badgeW = 90;
        double badgeH = 20;
        double badgeX = KANAN_X - badgeW - 18;
        double badgeY = bannerY + 24;
        if (pembayaran.isLunas()) {
            isiDanBingkaiPersegi(cs, badgeX, badgeY, badgeW, badgeH,
                    0.863, 0.988, 0.906, 0.525, 0.937, 0.675, 0.8);
            teksTengah(cs, "F2", 9.0, badgeX + (badgeW / 2.0), badgeY + 6.5,
                    statusTeks, 0.082, 0.502, 0.239, 1.0);
        } else {
            isiDanBingkaiPersegi(cs, badgeX, badgeY, badgeW, badgeH,
                    0.996, 0.953, 0.780, 0.988, 0.827, 0.302, 0.8);
            teksTengah(cs, "F2", 8.5, badgeX + (badgeW / 2.0), badgeY + 6.5,
                    statusTeks, 0.706, 0.325, 0.035, 0.5);
        }
        teksKanan(cs, "F1", 7.8, KANAN_X - 18, bannerY + 10,
                "Diterbitkan: " + pembayaran.getTanggalBayar().format(FMT_WAKTU) + " WIB",
                0.796, 0.835, 0.882, 0.0);

        // 4. Dua kolom metadata eksekutif: DATA TAMU (kiri) & DETAIL TRANSAKSI (kanan)
        double y = bannerY - 24;
        double colLebar = (KONTEN_LEBAR - 24) / 2.0;
        double colKiriX = MARGIN;
        double colKananX = MARGIN + colLebar + 24;

        teks(cs, "F2", 8.0, colKiriX, y, "DATA TAMU / GUEST PROFILE", 0.541, 0.416, 0.133, 1.1);
        teks(cs, "F2", 8.0, colKananX, y, "DETAIL TRANSAKSI", 0.541, 0.416, 0.133, 1.1);
        garisHorizontal(cs, colKiriX, y - 6, colLebar, 0.855, 0.808, 0.686, 0.8);
        garisHorizontal(cs, colKananX, y - 6, colLebar, 0.855, 0.808, 0.686, 0.8);

        double yInfo = y - 22;
        if (reservasi != null) {
            teks(cs, "F4", 11.5, colKiriX, yInfo, reservasi.getTamu().getNama(), 0.071, 0.094, 0.149, 0.0);
            barisMeta(cs, colKiriX, yInfo - 17, "ID Tamu", reservasi.getTamu().getIdTamu());
            barisMeta(cs, colKiriX, yInfo - 33, "Keanggotaan", reservasi.getTamu().getTipeMember().getLabelBadge());
            String kontak = reservasi.getTamu().getNomorTelepon();
            if (kontak == null || kontak.isBlank()) {
                kontak = reservasi.getTamu().getEmail();
            }
            barisMeta(cs, colKiriX, yInfo - 49, "Kontak", kontak);
        } else {
            teks(cs, "F4", 11.5, colKiriX, yInfo, "Tamu Hotel", 0.071, 0.094, 0.149, 0.0);
            barisMeta(cs, colKiriX, yInfo - 17, "Referensi", pembayaran.getKodeReservasi());
        }

        barisMeta(cs, colKananX, yInfo, "Kode Reservasi", pembayaran.getKodeReservasi());
        barisMeta(cs, colKananX, yInfo - 17, "ID Pembayaran", pembayaran.getIdPembayaran());
        barisMeta(cs, colKananX, yInfo - 33, "Metode Bayar", pembayaran.getMetode().getLabel());
        barisMeta(cs, colKananX, yInfo - 49, "Status Bayar", pembayaran.isLunas() ? "Lunas / Terverifikasi" : "Menunggu Pelunasan");

        y = yInfo - 78;

        // 5. Kartu Ringkasan Menginap 4 Kolom (jika data reservasi tersedia)
        if (reservasi != null) {
            double stayH = 66;
            double stayY = y - stayH + 10;
            isiDanBingkaiPersegi(cs, MARGIN, stayY, KONTEN_LEBAR, stayH,
                    0.980, 0.969, 0.941, 0.894, 0.843, 0.718, 0.8);
            // Aksen vertikal champagne gold di sisi kiri kartu
            isiPersegi(cs, MARGIN, stayY, 3.5, stayH, 0.773, 0.608, 0.153);

            double c1 = MARGIN + 16;
            double c2 = MARGIN + 205;
            double c3 = MARGIN + 312;
            double c4 = MARGIN + 418;

            teks(cs, "F2", 7.3, c1, stayY + stayH - 16, "AKOMODASI", 0.541, 0.416, 0.133, 0.9);
            teks(cs, "F4", 10.5, c1, stayY + stayH - 32,
                    "Kamar " + reservasi.getKamar().getNomorKamar() + " - " + reservasi.getKamar().getNamaKamar(),
                    0.071, 0.094, 0.149, 0.0);
            teks(cs, "F5", 8.8, c1, stayY + stayH - 47,
                    "Tipe " + reservasi.getKamar().getTipeKamar() + "  (Lantai " + reservasi.getKamar().getLantai() + ")",
                    0.392, 0.455, 0.545, 0.0);

            teks(cs, "F2", 7.3, c2, stayY + stayH - 16, "CHECK-IN", 0.541, 0.416, 0.133, 0.9);
            teks(cs, "F4", 10.0, c2, stayY + stayH - 32,
                    reservasi.getTanggalCheckIn().format(FMT_TANGGAL), 0.071, 0.094, 0.149, 0.0);
            teks(cs, "F1", 8.2, c2, stayY + stayH - 47, "14:00 WIB", 0.392, 0.455, 0.545, 0.0);

            teks(cs, "F2", 7.3, c3, stayY + stayH - 16, "CHECK-OUT", 0.541, 0.416, 0.133, 0.9);
            teks(cs, "F4", 10.0, c3, stayY + stayH - 32,
                    reservasi.getTanggalCheckOut().format(FMT_TANGGAL), 0.071, 0.094, 0.149, 0.0);
            teks(cs, "F1", 8.2, c3, stayY + stayH - 47, "12:00 WIB", 0.392, 0.455, 0.545, 0.0);

            teks(cs, "F2", 7.3, c4, stayY + stayH - 16, "DURASI & TAMU", 0.541, 0.416, 0.133, 0.9);
            teks(cs, "F4", 10.0, c4, stayY + stayH - 32,
                    reservasi.hitungJumlahMalam() + " Malam", 0.071, 0.094, 0.149, 0.0);
            teks(cs, "F1", 8.2, c4, stayY + stayH - 47,
                    reservasi.getJumlahTamu() + " Orang Tamu", 0.392, 0.455, 0.545, 0.0);

            y = stayY - 26;
        }

        // 6. Tabel Rincian Tagihan & Pembayaran
        teks(cs, "F2", 8.2, MARGIN, y, "RINCIAN TAGIHAN & PEMBAYARAN", 0.541, 0.416, 0.133, 1.1);
        y -= 10;

        double thH = 22;
        double thY = y - thH;
        isiPersegi(cs, MARGIN, thY, KONTEN_LEBAR, thH, 0.957, 0.937, 0.886);
        garisHorizontal(cs, MARGIN, thY, KONTEN_LEBAR, 0.773, 0.608, 0.153, 1.0);

        double kolDescX = MARGIN + 12;
        double kolKetX = MARGIN + 235;
        double kolNilaiX = KANAN_X - 12;

        teks(cs, "F2", 7.8, kolDescX, thY + 7.5, "DESKRIPSI LAYANAN", 0.255, 0.286, 0.341, 0.6);
        teks(cs, "F2", 7.8, kolKetX, thY + 7.5, "KETERANGAN", 0.255, 0.286, 0.341, 0.6);
        teksKanan(cs, "F2", 7.8, kolNilaiX, thY + 7.5, "JUMLAH (IDR)", 0.255, 0.286, 0.341, 0.6);

        double rowY = thY - 19;
        if (reservasi != null) {
            String ketKamar = reservasi.hitungJumlahMalam() + " mlm x "
                    + formatRupiah(reservasi.getKamar().hitungHargaPerMalam());
            barisTabelTagihan(cs, kolDescX, kolKetX, kolNilaiX, rowY,
                    "Sewa Kamar - " + reservasi.getKamar().getNamaKamar(),
                    ketKamar,
                    formatRupiah(reservasi.hitungBiayaKamar()),
                    0.071, 0.094, 0.149);
            rowY -= 22;

            double diskon = reservasi.hitungDiskon();
            if (diskon > 0) {
                String pct = String.format(ID_LOCALE, "%.0f%%", reservasi.getTamu().getDiskonMember() * 100);
                barisTabelTagihan(cs, kolDescX, kolKetX, kolNilaiX, rowY,
                        "Potongan Keanggotaan",
                        reservasi.getTamu().getTipeMember().getLabel() + " (" + pct + ")",
                        "- " + formatRupiah(diskon),
                        0.059, 0.463, 0.431);
                rowY -= 22;
            }
        }

        barisTabelTagihan(cs, kolDescX, kolKetX, kolNilaiX, rowY,
                "Subtotal Tagihan Kamar",
                "Tarif akomodasi bersih",
                formatRupiah(pembayaran.getTotalTagihan()),
                0.071, 0.094, 0.149);
        rowY -= 22;

        barisTabelTagihan(cs, kolDescX, kolKetX, kolNilaiX, rowY,
                "Biaya Administrasi",
                pembayaran.getMetode().getLabel(),
                formatRupiah(pembayaran.getBiayaAdmin()),
                0.071, 0.094, 0.149);
        rowY -= 14;

        // 7. Bar TOTAL DIBAYAR (Obsidian Dark + Gold Border)
        double totalBoxH = 34;
        double totalBoxY = rowY - totalBoxH + 4;
        isiDanBingkaiPersegi(cs, MARGIN, totalBoxY, KONTEN_LEBAR, totalBoxH,
                0.071, 0.094, 0.149, 0.773, 0.608, 0.153, 1.0);
        teks(cs, "F2", 9.5, kolDescX, totalBoxY + 12, "TOTAL DIBAYAR", 0.898, 0.780, 0.482, 1.2);
        teksKanan(cs, "F4", 14.0, kolNilaiX, totalBoxY + 10.5,
                formatRupiah(pembayaran.hitungTotalDibayar()), 1.0, 1.0, 1.0, 0.3);

        // Baris penyelesaian pembayaran di bawah Total Dibayar
        double settleY = totalBoxY - 19;
        teks(cs, "F3", 9.5, kolKetX, settleY, "Nominal Diterima", 0.392, 0.455, 0.545, 0.0);
        teksKanan(cs, "F2", 9.5, kolNilaiX, settleY,
                formatRupiah(pembayaran.getNominalBayar()), 0.071, 0.094, 0.149, 0.0);
        settleY -= 17;
        teks(cs, "F3", 9.5, kolKetX, settleY, "Uang Kembalian", 0.392, 0.455, 0.545, 0.0);
        teksKanan(cs, "F2", 9.5, kolNilaiX, settleY,
                formatRupiah(pembayaran.hitungKembalian()), 0.071, 0.094, 0.149, 0.0);

        // 8. Blok Tanda Tangan Resmi + Stempel Hotel Melingkar
        double footerY = 58;
        double sigTopY = Math.max(footerY + 122, Math.min(settleY - 26, 202));
        double sigKiriX = MARGIN + 12;
        double sigKananX = KANAN_X - 195;
        String namaTamu = (reservasi != null) ? reservasi.getTamu().getNama() : "Tamu Hotel";

        // Kolom Kiri: Tamu
        teks(cs, "F3", 9.0, sigKiriX, sigTopY - 12, "Diterima & Disetujui Oleh,", 0.392, 0.455, 0.545, 0.0);
        garisHorizontal(cs, sigKiriX, sigTopY - 64, 175, 0.580, 0.639, 0.722, 0.7);
        teks(cs, "F4", 9.5, sigKiriX, sigTopY - 78, "( " + namaTamu + " )", 0.071, 0.094, 0.149, 0.0);
        teks(cs, "F5", 8.5, sigKiriX, sigTopY - 90, "Tamu / Guest", 0.392, 0.455, 0.545, 0.0);

        // Kolom Kanan: Penanggung Jawab Hotel + Stempel Resmi + TTD Digital Pulpen Fountain
        teks(cs, "F3", 9.0, sigKananX, sigTopY,
                "Jakarta, " + pembayaran.getTanggalBayar().format(FMT_TANGGAL_PANJANG), 0.392, 0.455, 0.545, 0.0);
        teks(cs, "F3", 9.0, sigKananX, sigTopY - 13, "Penanggung Jawab,", 0.392, 0.455, 0.545, 0.0);
        gambarStempelResmi(cs, sigKananX + 26, sigTopY - 39, 20);
        goresanTtd(cs, sigKananX + 22, sigTopY - 56);
        garisHorizontal(cs, sigKananX, sigTopY - 64, 182, 0.580, 0.639, 0.722, 0.7);
        teks(cs, "F4", 10.0, sigKananX, sigTopY - 78, "Front Office Manager", 0.071, 0.094, 0.149, 0.0);
        teks(cs, "F5", 8.5, sigKananX, sigTopY - 90, namaHotel, 0.541, 0.416, 0.133, 0.0);

        // 9. Footer Editorial Mewah
        garisHorizontal(cs, MARGIN, footerY + 22, KONTEN_LEBAR, 0.855, 0.808, 0.686, 0.8);
        teksTengah(cs, "F5", 9.0, centerX, footerY + 7,
                "Thank you for staying with " + namaHotel + ". We look forward to welcoming you back.",
                0.278, 0.333, 0.412, 0.0);
        teksTengah(cs, "F1", 7.6, centerX, footerY - 7,
                "Dokumen resmi ini sah dan diterbitkan secara elektronik oleh Sistem Manajemen " + namaHotel + ".",
                0.580, 0.639, 0.722, 0.0);

        return cs.toString();
    }

    private static void barisMeta(StringBuilder cs, double x, double y, String label, String nilai) {
        teks(cs, "F1", 8.5, x, y, label, 0.392, 0.455, 0.545, 0.0);
        teks(cs, "F2", 8.8, x + 76, y, ":  " + amanTeks(nilai), 0.071, 0.094, 0.149, 0.0);
    }

    private static void barisTabelTagihan(
            StringBuilder cs,
            double xDesc,
            double xKet,
            double xNilai,
            double y,
            String deskripsi,
            String keterangan,
            String nilai,
            double nr,
            double ng,
            double nb) {
        teks(cs, "F3", 9.5, xDesc, y, deskripsi, 0.071, 0.094, 0.149, 0.0);
        teks(cs, "F1", 8.6, xKet, y, keterangan, 0.392, 0.455, 0.545, 0.0);
        teksKanan(cs, "F2", 9.5, xNilai, y, nilai, nr, ng, nb, 0.0);
        garisHorizontal(cs, MARGIN, y - 7, KONTEN_LEBAR, 0.918, 0.925, 0.937, 0.5);
    }

    private static void gambarMahkotaEmas(StringBuilder cs, double cx, double baseY) {
        cs.append(String.format(Locale.US,
                "q 0.773 0.608 0.153 rg 0.647 0.482 0.086 RG 0.8 w "
                        + "%.2f %.2f m %.2f %.2f l %.2f %.2f l %.2f %.2f l "
                        + "%.2f %.2f l %.2f %.2f l %.2f %.2f l %.2f %.2f l h B Q%n",
                cx - 11, baseY,
                cx - 13, baseY + 11,
                cx - 5, baseY + 5,
                cx, baseY + 14,
                cx + 5, baseY + 5,
                cx + 13, baseY + 11,
                cx + 11, baseY,
                cx - 11, baseY));
    }

    private static void gambarBelahKetupatEmas(StringBuilder cs, double cx, double cy, double r) {
        cs.append(String.format(Locale.US,
                "q 0.773 0.608 0.153 rg %.2f %.2f m %.2f %.2f l %.2f %.2f l %.2f %.2f l h f Q%n",
                cx, cy + r, cx + r, cy, cx, cy - r, cx - r, cy));
    }

    private static void gambarStempelResmi(StringBuilder cs, double cx, double cy, double r) {
        gambarLingkaran(cs, cx, cy, r, 0.820, 0.690, 0.340, 0.75);
        gambarLingkaran(cs, cx, cy, r - 3.5, 0.875, 0.820, 0.660, 0.50);
        teksTengah(cs, "F2", 4.6, cx, cy + 2.5, "GRAND NUSANTARA", 0.640, 0.520, 0.240, 0.3);
        teksTengah(cs, "F2", 5.0, cx, cy - 4.5, "OFFICIAL FOLIO", 0.640, 0.520, 0.240, 0.4);
    }

    private static void gambarLingkaran(
            StringBuilder cs, double cx, double cy, double r, double red, double green, double blue, double width) {
        double k = r * 0.55228475;
        cs.append(String.format(Locale.US,
                "q %.3f %.3f %.3f RG %.2f w "
                        + "%.2f %.2f m "
                        + "%.2f %.2f %.2f %.2f %.2f %.2f c "
                        + "%.2f %.2f %.2f %.2f %.2f %.2f c "
                        + "%.2f %.2f %.2f %.2f %.2f %.2f c "
                        + "%.2f %.2f %.2f %.2f %.2f %.2f c S Q%n",
                red, green, blue, width,
                cx, cy + r,
                cx + k, cy + r, cx + r, cy + k, cx + r, cy,
                cx + r, cy - k, cx + k, cy - r, cx, cy - r,
                cx - k, cy - r, cx - r, cy - k, cx - r, cy,
                cx - r, cy + k, cx - k, cy + r, cx, cy + r));
    }

    /**
     * Menggambar tanda tangan digital bergaya pulpen fountain dengan banyak goresan terpisah,
     * variasi tekanan garis (tipis saat naik, tebal saat turun), loop huruf kapital,
     * ekor turun (descender), coretan diagonal, serta garis paraf elegan.
     */
    private static void goresanTtd(StringBuilder cs, double x, double y) {
        double r = 0.067;
        double g = 0.145;
        double b = 0.275;

        // 1a. Tarikan awal tipis naik ke puncak huruf kapital + putaran atas
        goresanKurva(cs, 1.05, r, g, b, String.format(Locale.US,
                "%.2f %.2f m %.2f %.2f %.2f %.2f %.2f %.2f c "
                        + "%.2f %.2f %.2f %.2f %.2f %.2f c",
                x + 12, y + 6,
                x + 17, y + 18, x + 26, y + 29, x + 28, y + 36,
                x + 29, y + 40, x + 23, y + 41, x + 20, y + 38));

        // 1b. Batang turun bertekanan tebal lalu berlanjut ke lengkungan kapital
        goresanKurva(cs, 1.95, r, g, b, String.format(Locale.US,
                "%.2f %.2f m %.2f %.2f %.2f %.2f %.2f %.2f c",
                x + 20, y + 38,
                x + 16, y + 27, x + 12, y + 14, x + 9, y + 2));

        goresanKurva(cs, 1.35, r, g, b, String.format(Locale.US,
                "%.2f %.2f m %.2f %.2f %.2f %.2f %.2f %.2f c "
                        + "%.2f %.2f %.2f %.2f %.2f %.2f c "
                        + "%.2f %.2f %.2f %.2f %.2f %.2f c",
                x + 9, y + 2,
                x + 6, y + 10, x + 11, y + 20, x + 15, y + 23,
                x + 25, y + 31, x + 39, y + 33, x + 36, y + 30,
                x + 32, y + 26, x + 22, y + 20, x + 24, y + 17));

        // 2. Sambungan huruf sambung organik: ligatur pendek, loop naik, kerut tengah, dan descender
        goresanKurva(cs, 1.35, r, g, b, String.format(Locale.US,
                "%.2f %.2f m %.2f %.2f %.2f %.2f %.2f %.2f c "
                        + "%.2f %.2f %.2f %.2f %.2f %.2f c "
                        + "%.2f %.2f %.2f %.2f %.2f %.2f c "
                        + "%.2f %.2f %.2f %.2f %.2f %.2f c "
                        + "%.2f %.2f %.2f %.2f %.2f %.2f c "
                        + "%.2f %.2f %.2f %.2f %.2f %.2f c "
                        + "%.2f %.2f %.2f %.2f %.2f %.2f c "
                        + "%.2f %.2f %.2f %.2f %.2f %.2f c "
                        + "%.2f %.2f %.2f %.2f %.2f %.2f c "
                        + "%.2f %.2f %.2f %.2f %.2f %.2f c "
                        + "%.2f %.2f %.2f %.2f %.2f %.2f c",
                x + 24, y + 17,
                x + 28, y + 13, x + 33, y + 7, x + 38, y + 7,
                x + 41, y + 8, x + 42, y + 16, x + 44, y + 15,
                x + 46, y + 14, x + 45, y + 8, x + 48, y + 8,
                x + 53, y + 12, x + 61, y + 31, x + 58, y + 33,
                x + 55, y + 34, x + 51, y + 14, x + 54, y + 8,
                x + 57, y + 9, x + 59, y + 16, x + 62, y + 16,
                x + 65, y + 15, x + 64, y + 8, x + 66, y + 8,
                x + 69, y + 9, x + 71, y + 15, x + 73, y + 15,
                x + 75, y + 14, x + 75, y + 9, x + 77, y + 7,
                x + 79, y + 2, x + 78, y - 5, x + 75, y - 5,
                x + 71, y - 5, x + 74, y + 7, x + 85, y + 13));

        // Aksen tekanan turun pada loop ascender & descender agar terasa seperti tinta nyata
        goresanKurva(cs, 1.75, r, g, b, String.format(Locale.US,
                "%.2f %.2f m %.2f %.2f %.2f %.2f %.2f %.2f c",
                x + 58, y + 32,
                x + 55, y + 23, x + 53, y + 15, x + 54, y + 8));

        // Lanjutan ekor kanan: puncak kedua + kerut mengecil + sapuan akhir cepat ke kanan
        goresanKurva(cs, 1.20, r, g, b, String.format(Locale.US,
                "%.2f %.2f m %.2f %.2f %.2f %.2f %.2f %.2f c "
                        + "%.2f %.2f %.2f %.2f %.2f %.2f c "
                        + "%.2f %.2f %.2f %.2f %.2f %.2f c "
                        + "%.2f %.2f %.2f %.2f %.2f %.2f c "
                        + "%.2f %.2f %.2f %.2f %.2f %.2f c",
                x + 85, y + 13,
                x + 89, y + 18, x + 94, y + 24, x + 93, y + 22,
                x + 91, y + 17, x + 93, y + 9, x + 96, y + 9,
                x + 99, y + 9, x + 101, y + 15, x + 104, y + 15,
                x + 106, y + 14, x + 107, y + 8, x + 109, y + 8,
                x + 112, y + 9, x + 114, y + 13, x + 117, y + 13));

        goresanKurva(cs, 0.85, r, g, b, String.format(Locale.US,
                "%.2f %.2f m %.2f %.2f %.2f %.2f %.2f %.2f c",
                x + 117, y + 13,
                x + 123, y + 14, x + 129, y + 15, x + 134, y + 16));

        // 3. Coretan silang diagonal khas tanda tangan
        goresanKurva(cs, 1.05, r, g, b, String.format(Locale.US,
                "%.2f %.2f m %.2f %.2f %.2f %.2f %.2f %.2f c",
                x + 50, y + 24,
                x + 57, y + 26, x + 64, y + 27, x + 70, y + 28));

        // 4. Garis paraf melengkung di bawah tanda tangan + titik tinta akhir
        goresanKurva(cs, 1.15, r, g, b, String.format(Locale.US,
                "%.2f %.2f m %.2f %.2f %.2f %.2f %.2f %.2f c",
                x + 24, y + 2,
                x + 56, y - 1, x + 92, y + 2, x + 118, y + 4));

        goresanKurva(cs, 0.80, r, g, b, String.format(Locale.US,
                "%.2f %.2f m %.2f %.2f %.2f %.2f %.2f %.2f c",
                x + 118, y + 4,
                x + 121, y + 4.5, x + 124, y + 5, x + 126, y + 5));

        isiPersegi(cs, x + 132.5, y + 5.5, 1.8, 1.8, r, g, b);
    }

    private static void goresanKurva(
            StringBuilder cs, double width, double r, double g, double b, String pathOps) {
        cs.append(String.format(Locale.US, "q %.3f %.3f %.3f RG %.2f w 1 J 1 j %s S Q%n",
                r, g, b, width, pathOps));
    }

    private static void isiPersegi(
            StringBuilder cs, double x, double y, double w, double h, double r, double g, double b) {
        cs.append(String.format(Locale.US, "q %.3f %.3f %.3f rg %.2f %.2f %.2f %.2f re f Q%n",
                r, g, b, x, y, w, h));
    }

    private static void bingkaiPersegi(
            StringBuilder cs, double x, double y, double w, double h,
            double r, double g, double b, double lineWidth) {
        cs.append(String.format(Locale.US, "q %.3f %.3f %.3f RG %.2f w %.2f %.2f %.2f %.2f re S Q%n",
                r, g, b, lineWidth, x, y, w, h));
    }

    private static void isiDanBingkaiPersegi(
            StringBuilder cs, double x, double y, double w, double h,
            double fr, double fg, double fb, double sr, double sg, double sb, double lineWidth) {
        cs.append(String.format(Locale.US,
                "q %.3f %.3f %.3f rg %.3f %.3f %.3f RG %.2f w %.2f %.2f %.2f %.2f re B Q%n",
                fr, fg, fb, sr, sg, sb, lineWidth, x, y, w, h));
    }

    private static void garisHorizontal(
            StringBuilder cs, double x, double y, double lebar, double r, double g, double b, double width) {
        cs.append(String.format(Locale.US, "q %.3f %.3f %.3f RG %.2f w %.2f %.2f m %.2f %.2f l S Q%n",
                r, g, b, width, x, y, x + lebar, y));
    }

    private static void teks(
            StringBuilder cs, String font, double ukuran, double x, double y,
            String teks, double r, double g, double b, double charSpacing) {
        String bersih = amanTeks(teks);
        String escaped = escapePdf(bersih);
        cs.append(String.format(Locale.US,
                "BT /%s %.2f Tf %.2f Tc %.3f %.3f %.3f rg 1 0 0 1 %.2f %.2f Tm (%s) Tj 0 Tc ET%n",
                font, ukuran, charSpacing, r, g, b, x, y, escaped));
    }

    private static void teksTengah(
            StringBuilder cs, String font, double ukuran, double centerX, double y,
            String teks, double r, double g, double b, double charSpacing) {
        String bersih = amanTeks(teks);
        double lebar = ukurLebarTeks(font, ukuran, bersih, charSpacing);
        teks(cs, font, ukuran, Math.max(MARGIN, centerX - (lebar / 2.0)), y, bersih, r, g, b, charSpacing);
    }

    private static void teksKanan(
            StringBuilder cs, String font, double ukuran, double xKanan, double y,
            String teks, double r, double g, double b, double charSpacing) {
        String bersih = amanTeks(teks);
        double lebar = ukurLebarTeks(font, ukuran, bersih, charSpacing);
        teks(cs, font, ukuran, Math.max(MARGIN, xKanan - lebar), y, bersih, r, g, b, charSpacing);
    }

    /**
     * Mengestimasi lebar teks secara proporsional per karakter agar teks rata tengah
     * maupun rata kanan pada kolom nominal Rupiah tersusun presisi di PDF 1.4.
     */
    private static double ukurLebarTeks(String font, double ukuran, String teks, double charSpacing) {
        if (teks == null || teks.isEmpty()) {
            return 0.0;
        }
        boolean serif = "F3".equals(font) || "F4".equals(font) || "F5".equals(font);
        boolean bold = "F2".equals(font) || "F4".equals(font);
        double totalUnit = 0.0;

        for (int i = 0; i < teks.length(); i++) {
            char c = teks.charAt(i);
            double w;
            if (c == ' ') {
                w = serif ? 0.25 : 0.28;
            } else if ("ilI.,:;!'|`".indexOf(c) >= 0) {
                w = serif ? 0.27 : 0.26;
            } else if ("1frtj()-/\\\"".indexOf(c) >= 0) {
                w = serif ? 0.36 : 0.34;
            } else if ("mwMW%&@".indexOf(c) >= 0) {
                w = serif ? 0.78 : 0.80;
            } else if (c >= 'A' && c <= 'Z') {
                w = serif ? 0.64 : 0.66;
            } else if (c >= '0' && c <= '9') {
                w = serif ? 0.50 : 0.55;
            } else {
                w = serif ? 0.48 : 0.52;
            }
            totalUnit += w;
        }

        double faktorTebal = bold ? 1.04 : 1.0;
        double lebarDasar = totalUnit * ukuran * faktorTebal;
        double lebarSpasi = Math.max(0, teks.length() - 1) * charSpacing;
        return lebarDasar + lebarSpasi;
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
                .replace('\u2605', '*')
                .replace('\u2022', '-')
                .replace('\u2014', '-')
                .replace('\u2013', '-')
                .replace('\u2192', '>');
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

        int[] offsets = new int[10]; // index 1..9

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
                        + "/Resources << /Font << /F1 4 0 R /F2 5 0 R /F3 6 0 R /F4 7 0 R /F5 8 0 R >> >> "
                        + "/Contents 9 0 R >>\nendobj\n",
                PAGE_WIDTH, PAGE_HEIGHT));

        // 4..8: 5 Standard PDF Type1 Fonts (Sans-Serif + Serif pairing)
        offsets[4] = bos.size();
        tulisAscii(bos, "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>\nendobj\n");

        offsets[5] = bos.size();
        tulisAscii(bos, "5 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>\nendobj\n");

        offsets[6] = bos.size();
        tulisAscii(bos, "6 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Times-Roman /Encoding /WinAnsiEncoding >>\nendobj\n");

        offsets[7] = bos.size();
        tulisAscii(bos, "7 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Times-Bold /Encoding /WinAnsiEncoding >>\nendobj\n");

        offsets[8] = bos.size();
        tulisAscii(bos, "8 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Times-Italic /Encoding /WinAnsiEncoding >>\nendobj\n");

        // 9: Content Stream
        offsets[9] = bos.size();
        tulisAscii(bos, "9 0 obj\n<< /Length " + streamBytes.length + " >>\nstream\n");
        bos.write(streamBytes);
        tulisAscii(bos, "\nendstream\nendobj\n");

        // XRef table
        int xrefOffset = bos.size();
        tulisAscii(bos, "xref\n0 10\n");
        tulisAscii(bos, "0000000000 65535 f \n");
        for (int i = 1; i <= 9; i++) {
            tulisAscii(bos, String.format(Locale.US, "%010d 00000 n \n", offsets[i]));
        }

        tulisAscii(bos, "trailer\n<< /Size 10 /Root 1 0 R >>\nstartxref\n");
        tulisAscii(bos, xrefOffset + "\n%%EOF\n");

        return bos.toByteArray();
    }

    private static void tulisAscii(ByteArrayOutputStream bos, String text) throws IOException {
        bos.write(text.getBytes(StandardCharsets.ISO_8859_1));
    }
}
