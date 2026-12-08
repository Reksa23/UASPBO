package com.hotelreservation.view;

import com.hotelreservation.exception.PembayaranGagalException;
import com.hotelreservation.exception.ValidasiInputException;
import com.hotelreservation.model.Hotel;
import com.hotelreservation.model.MetodePembayaran;
import com.hotelreservation.model.Pembayaran;
import com.hotelreservation.model.Reservasi;
import com.hotelreservation.service.HotelService;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.print.PageLayout;
import javafx.print.PrinterJob;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.transform.Scale;
import javafx.stage.FileChooser;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Layar 5 (Pembayaran): checkout pelunasan di kiri dan Visual Boutique Invoice Card
 * serta riwayat pembayaran lunas di kanan.
 */
public final class PembayaranPanel extends HBox {

    private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter FMT_WAKTU = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", ID_LOCALE);
    private static final DateTimeFormatter FMT_TANGGAL = DateTimeFormatter.ofPattern("dd MMM yyyy", ID_LOCALE);

    private final HotelService service;
    private final Runnable onDataChanged;

    private final ComboBox<Reservasi> cbReservasi = new ComboBox<>();
    private final ComboBox<MetodePembayaran> cbMetode = new ComboBox<>();
    private final TextField tfNominal = new TextField();

    private final VBox ringkasanBox;
    private final Label lblDeskripsi = new Label("Pilih reservasi untuk melihat rincian tagihan.");
    private final Label lblBiayaKamar = new Label("-");
    private final Label lblDiskon = new Label("-");
    private final Label lblAdmin = new Label("-");
    private final Label lblTotal = new Label("Rp0");

    private final VBox invoiceCard;
    private final Label lblInvStamp = new Label("MENUNGGU");
    private final Label lblInvId = new Label("-");
    private final Label lblInvKode = new Label("-");
    private final Label lblInvTanggal = new Label("-");
    private final Label lblInvMetode = new Label("-");
    private final Label lblInvTagihan = new Label("-");
    private final Label lblInvAdmin = new Label("-");
    private final Label lblInvBayar = new Label("-");
    private final Label lblInvKembali = new Label("-");
    private final Label lblInvTotal = new Label("Rp0");
    private Pembayaran kwitansiAktif;
    private Button btnSalin;
    private Button btnCetak;
    private Button btnUnduhPdf;
    private boolean sedangRefresh;

    private final TableView<Pembayaran> tabelRiwayat = new TableView<>();

    public PembayaranPanel(HotelService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;
        getStyleClass().add("page-container");
        setSpacing(18);

        this.ringkasanBox = buatKotakRingkasan();
        VBox kolomKiri = buatKolomForm();
        kolomKiri.setPrefWidth(425);
        kolomKiri.setMinWidth(390);

        this.invoiceCard = buatKartuInvoice();
        VBox kolomKanan = buatKolomKanan();
        HBox.setHgrow(kolomKanan, Priority.ALWAYS);

        getChildren().addAll(kolomKiri, kolomKanan);
        refresh();
    }

    private VBox buatKolomForm() {
        Label judul = new Label("Checkout & Pelunasan");
        judul.getStyleClass().add("card-title");
        Label sub = new Label("Pilih reservasi belum lunas dan metode pembayaran.");
        sub.getStyleClass().add("card-subtitle");
        sub.setWrapText(true);

        cbReservasi.setPromptText("Pilih reservasi belum lunas");
        cbReservasi.setMaxWidth(Double.MAX_VALUE);
        cbReservasi.setOnAction(e -> {
            if (!sedangRefresh) {
                perbaruiRingkasan();
                perbaruiPreviewRealtime();
            }
        });

        cbMetode.setItems(FXCollections.observableArrayList(MetodePembayaran.values()));
        cbMetode.getSelectionModel().selectFirst();
        cbMetode.setMaxWidth(Double.MAX_VALUE);
        cbMetode.setOnAction(e -> {
            if (!sedangRefresh) {
                perbaruiRingkasan();
                perbaruiPreviewRealtime();
            }
        });

        tfNominal.setPromptText("Masukkan nominal pembayaran (Rp)");
        tfNominal.textProperty().addListener((obs, lama, baru) -> {
            if (!sedangRefresh) {
                perbaruiPreviewRealtime();
            }
        });
        HBox.setHgrow(tfNominal, Priority.ALWAYS);

        Button btnNominalPas = UiHelper.buatTombol("Uang Pas", "btn-outline", this::aksiIsiNominalPas);
        HBox barisNominal = new HBox(8, tfNominal, btnNominalPas);
        barisNominal.setAlignment(Pos.CENTER_LEFT);

        Button btnBayar = UiHelper.buatTombol("Bayar Sekarang", "btn-emerald", this::aksiBayar);
        btnBayar.setMaxWidth(Double.MAX_VALUE);

        return UiHelper.kartu(
                14,
                new VBox(2, judul, sub),
                new VBox(5, UiHelper.labelField("Reservasi Belum Lunas"), cbReservasi),
                new VBox(5, UiHelper.labelField("Metode Pembayaran"), cbMetode),
                ringkasanBox,
                new VBox(5, UiHelper.labelField("Nominal Dibayar"), barisNominal),
                btnBayar);
    }

    private VBox buatKotakRingkasan() {
        lblDeskripsi.getStyleClass().add("card-subtitle");
        lblDeskripsi.setWrapText(true);
        lblTotal.getStyleClass().add("summary-total");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(7);
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(col1, new ColumnConstraints());

        grid.addRow(0, new Label("Biaya Kamar"), lblBiayaKamar);
        grid.addRow(1, new Label("Diskon Keanggotaan"), lblDiskon);
        grid.addRow(2, new Label("Biaya Admin"), lblAdmin);

        HBox barisTotal = new HBox(10, UiHelper.labelField("TOTAL TAGIHAN"), lblTotal);
        barisTotal.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(barisTotal.getChildren().get(0), Priority.ALWAYS);

        VBox box = new VBox(9, lblDeskripsi, new Separator(), grid, new Separator(), barisTotal);
        box.getStyleClass().add("invoice-breakdown");
        return box;
    }

    private VBox buatKartuInvoice() {
        StackPane invIcon = new StackPane(IconFactory.buat(IconFactory.CROWN, 16));
        invIcon.getStyleClass().add("invoice-icon");
        Label hotelTitle = new Label("GRAND NUSANTARA HOTEL");
        hotelTitle.getStyleClass().add("invoice-hotel-name");
        HBox titleRow = new HBox(7, invIcon, hotelTitle);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        Label sub = new Label("Kwitansi Pembayaran Resmi");
        sub.getStyleClass().add("card-subtitle");

        lblInvStamp.getStyleClass().add("invoice-stamp");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(10, new VBox(2, titleRow, sub), spacer, lblInvStamp);
        header.setAlignment(Pos.CENTER_LEFT);

        GridPane grid = new GridPane();
        grid.setHgap(24);
        grid.setVgap(10);
        for (int i = 0; i < 4; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(25.0);
            grid.getColumnConstraints().add(col);
        }

        grid.add(buatFieldInvoice("ID Pembayaran", lblInvId), 0, 0);
        grid.add(buatFieldInvoice("Kode Reservasi", lblInvKode), 1, 0);
        grid.add(buatFieldInvoice("Tanggal Bayar", lblInvTanggal), 2, 0);
        grid.add(buatFieldInvoice("Metode", lblInvMetode), 3, 0);

        grid.add(buatFieldInvoice("Tagihan Kamar", lblInvTagihan), 0, 1);
        grid.add(buatFieldInvoice("Biaya Admin", lblInvAdmin), 1, 1);
        grid.add(buatFieldInvoice("Nominal Dibayar", lblInvBayar), 2, 1);
        grid.add(buatFieldInvoice("Kembalian", lblInvKembali), 3, 1);

        Label lblTotalJudul = UiHelper.labelField("TOTAL DIBAYAR");
        lblInvTotal.getStyleClass().add("summary-total");
        Region spTotal = new Region();
        HBox.setHgrow(spTotal, Priority.ALWAYS);
        HBox totalBox = new HBox(10, lblTotalJudul, spTotal, lblInvTotal);
        totalBox.setAlignment(Pos.CENTER_LEFT);
        totalBox.getStyleClass().add("invoice-total-box");

        this.btnSalin = UiHelper.buatTombol("Salin Teks", "btn-outline-sm", this::aksiSalinKwitansi);
        this.btnCetak = UiHelper.buatTombol("Cetak Kuitansi", "btn-outline-sm", IconFactory.PRINTER, this::aksiCetakKwitansi);
        this.btnUnduhPdf = UiHelper.buatTombol("Unduh PDF", "btn-gold", IconFactory.DOWNLOAD, this::aksiUnduhPdf);

        Region spAksi = new Region();
        HBox.setHgrow(spAksi, Priority.ALWAYS);
        HBox aksiInvoice = new HBox(8, btnSalin, btnCetak, spAksi, btnUnduhPdf);
        aksiInvoice.setAlignment(Pos.CENTER_LEFT);

        VBox ticket = new VBox(12, header, new Separator(), grid, totalBox, aksiInvoice);
        ticket.getStyleClass().add("invoice-ticket");
        return ticket;
    }

    private VBox buatFieldInvoice(String label, Label valueLabel) {
        Label lbl = new Label(label);
        lbl.getStyleClass().add("invoice-row-label");
        valueLabel.getStyleClass().add("invoice-row-value");
        return new VBox(2, lbl, valueLabel);
    }

    private VBox buatKolomKanan() {
        Label judulRiwayat = new Label("Riwayat Pembayaran Lunas");
        judulRiwayat.getStyleClass().add("card-title");
        Label subRiwayat = new Label("Klik baris mana saja untuk menampilkan ulang kwitansinya di atas.");
        subRiwayat.getStyleClass().add("card-subtitle");

        tabelRiwayat.getColumns().add(UiHelper.<Pembayaran>kolom("ID Bayar", Pembayaran::getIdPembayaran, 95));
        tabelRiwayat.getColumns().add(UiHelper.<Pembayaran>kolom("Reservasi", Pembayaran::getKodeReservasi, 100));
        tabelRiwayat.getColumns().add(UiHelper.<Pembayaran>kolom("Metode", p -> p.getMetode().getLabel(), 130));
        tabelRiwayat.getColumns().add(UiHelper.<Pembayaran>kolom("Total Dibayar", p -> UiHelper.rupiah(p.hitungTotalDibayar()), 135));
        tabelRiwayat.getColumns().add(UiHelper.<Pembayaran>kolomBadge(
                "Status", p -> p.isLunas() ? "Lunas" : "Belum Lunas", p -> "badge-green", 95));
        UiHelper.konfigurasiTabel(tabelRiwayat, "Belum ada pembayaran yang tercatat.");
        VBox.setVgrow(tabelRiwayat, Priority.ALWAYS);

        tabelRiwayat.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> {
            if (baru != null) {
                tampilkanInvoice(baru);
            }
        });

        VBox kartuRiwayat = UiHelper.kartu(10, new VBox(2, judulRiwayat, subRiwayat), tabelRiwayat);
        VBox.setVgrow(kartuRiwayat, Priority.ALWAYS);

        return new VBox(16, invoiceCard, kartuRiwayat);
    }

    private void tampilkanInvoice(Pembayaran p) {
        this.kwitansiAktif = p;
        if (p == null) {
            perbaruiAksiKwitansi();
            return;
        }
        aturGayaStamp(p.isLunas() ? "LUNAS" : "BELUM LUNAS", p.isLunas() ? "invoice-stamp" : "invoice-stamp-pending");
        lblInvId.setText(p.getIdPembayaran());
        lblInvKode.setText(p.getKodeReservasi());
        lblInvTanggal.setText(p.getTanggalBayar().format(FMT_WAKTU));
        lblInvMetode.setText(p.getMetode().getLabel());
        lblInvTagihan.setText(UiHelper.rupiah(p.getTotalTagihan()));
        lblInvAdmin.setText(UiHelper.rupiah(p.getBiayaAdmin()));
        lblInvBayar.setText(UiHelper.rupiah(p.getNominalBayar()));
        lblInvKembali.setText(UiHelper.rupiah(p.hitungKembalian()));
        lblInvTotal.setText(UiHelper.rupiah(p.hitungTotalDibayar()));
        perbaruiAksiKwitansi();
        UiHelper.animasiSorot(invoiceCard);
    }

    private void perbaruiPreviewRealtime() {
        this.kwitansiAktif = null;
        tabelRiwayat.getSelectionModel().clearSelection();
        perbaruiAksiKwitansi();

        Reservasi r = cbReservasi.getValue();
        MetodePembayaran metode = cbMetode.getValue();
        if (r == null || metode == null) {
            aturGayaStamp("MENUNGGU", "invoice-stamp-pending");
            lblInvId.setText("-");
            lblInvKode.setText("-");
            lblInvTanggal.setText("-");
            lblInvMetode.setText("-");
            lblInvTagihan.setText("-");
            lblInvAdmin.setText("-");
            lblInvBayar.setText("Rp0");
            lblInvKembali.setText("Rp0");
            lblInvTotal.setText("Rp0");
            return;
        }

        try {
            double total = service.hitungEstimasiTotalBayar(r.getKodeReservasi(), metode);
            double nominalKetik = parseNominalRealtime(tfNominal.getText());
            double kembalian = Math.max(0.0, nominalKetik - total);

            if (nominalKetik <= 0) {
                aturGayaStamp("BELUM LUNAS", "invoice-stamp-pending");
            } else if (nominalKetik < total) {
                aturGayaStamp("NOMINAL KURANG", "invoice-stamp-pending");
            } else {
                aturGayaStamp("SIAP BAYAR", "invoice-stamp-ready");
            }

            lblInvId.setText("DRAFT (Preview)");
            lblInvKode.setText(r.getKodeReservasi());
            lblInvTanggal.setText("Menunggu pelunasan");
            lblInvMetode.setText(metode.getLabel());
            lblInvTagihan.setText(UiHelper.rupiah(r.hitungTotalBiaya()));
            lblInvAdmin.setText(UiHelper.rupiah(metode.getBiayaAdmin()));
            lblInvBayar.setText(UiHelper.rupiah(nominalKetik));
            lblInvKembali.setText(UiHelper.rupiah(kembalian));
            lblInvTotal.setText(UiHelper.rupiah(total));
        } catch (ValidasiInputException e) {
            UiHelper.peringatan(e.getMessage());
        }
    }

    private double parseNominalRealtime(String teks) {
        if (teks == null || teks.isBlank()) {
            return 0.0;
        }
        String bersih = teks.trim().replaceAll("[\\s.,]", "");
        if (bersih.isEmpty()) {
            return 0.0;
        }
        try {
            double val = Double.parseDouble(bersih);
            return Math.max(0.0, val);
        } catch (NumberFormatException ex) {
            return 0.0;
        }
    }

    private void aturGayaStamp(String teks, String styleClass) {
        lblInvStamp.setText(teks);
        lblInvStamp.getStyleClass().setAll(styleClass);
    }

    private void perbaruiAksiKwitansi() {
        boolean siapCetak = (kwitansiAktif != null && kwitansiAktif.isLunas());
        if (btnSalin != null) {
            btnSalin.setDisable(!siapCetak);
        }
        if (btnCetak != null) {
            btnCetak.setDisable(!siapCetak);
        }
        if (btnUnduhPdf != null) {
            btnUnduhPdf.setDisable(!siapCetak);
        }
    }

    private void perbaruiRingkasan() {
        Reservasi r = cbReservasi.getValue();
        MetodePembayaran metode = cbMetode.getValue();
        if (r == null || metode == null) {
            lblDeskripsi.setText("Semua reservasi aktif saat ini sudah lunas.");
            lblBiayaKamar.setText("-");
            lblDiskon.setText("-");
            lblAdmin.setText("-");
            lblTotal.setText("Rp0");
            return;
        }
        try {
            double total = service.hitungEstimasiTotalBayar(r.getKodeReservasi(), metode);
            lblDeskripsi.setText(r.getDeskripsiTagihan() + " • Tamu: " + r.getTamu().getNama());
            lblBiayaKamar.setText(UiHelper.rupiah(r.hitungBiayaKamar()));
            double diskon = r.hitungDiskon();
            lblDiskon.setText((diskon > 0)
                    ? "- " + UiHelper.rupiah(diskon) + " (" + r.getTamu().getTipeMember().getLabel() + ")"
                    : UiHelper.rupiah(0));
            lblAdmin.setText(UiHelper.rupiah(metode.getBiayaAdmin()));
            lblTotal.setText(UiHelper.rupiah(total));
            UiHelper.animasiSorot(ringkasanBox);
        } catch (ValidasiInputException e) {
            UiHelper.peringatan(e.getMessage());
        }
    }

    private void aksiIsiNominalPas() {
        Reservasi r = cbReservasi.getValue();
        if (r == null) {
            UiHelper.peringatan("Pilih reservasi terlebih dahulu.");
            return;
        }
        try {
            double total = service.hitungEstimasiTotalBayar(r.getKodeReservasi(), cbMetode.getValue());
            tfNominal.setText(String.valueOf(Math.round(total)));
            UiHelper.animasiSorot(tfNominal);
        } catch (ValidasiInputException e) {
            UiHelper.peringatan(e.getMessage());
        }
    }

    private void aksiBayar() {
        Reservasi r = cbReservasi.getValue();
        if (r == null) {
            UiHelper.peringatan("Pilih reservasi yang akan dibayar terlebih dahulu.");
            return;
        }
        try {
            double nominal = Double.parseDouble(tfNominal.getText().trim());
            Pembayaran bukti = service.prosesPembayaran(r.getKodeReservasi(), cbMetode.getValue(), nominal);
            tampilkanInvoice(bukti);
            sedangRefresh = true;
            try {
                tfNominal.clear();
            } finally {
                sedangRefresh = false;
            }
            refresh(true);
            onDataChanged.run();
            UiHelper.info("Pembayaran " + bukti.getIdPembayaran() + " berhasil dikonfirmasi LUNAS.");
        } catch (NumberFormatException e) {
            UiHelper.peringatan("Nominal pembayaran harus berupa angka valid.");
        } catch (ValidasiInputException e) {
            UiHelper.peringatan(e.getMessage());
        } catch (PembayaranGagalException e) {
            UiHelper.error(e.getMessage());
        }
    }

    private void aksiSalinKwitansi() {
        if (kwitansiAktif == null || !kwitansiAktif.isLunas()) {
            UiHelper.peringatan("Kuitansi hanya dapat disalin setelah nominal pembayaran fix dan transaksi LUNAS.");
            return;
        }
        ClipboardContent content = new ClipboardContent();
        content.putString(kwitansiAktif.cetakKwitansi());
        Clipboard.getSystemClipboard().setContent(content);
        UiHelper.info("Teks kwitansi " + kwitansiAktif.getIdPembayaran() + " berhasil disalin ke clipboard.");
    }

    private void aksiUnduhPdf() {
        if (kwitansiAktif == null || !kwitansiAktif.isLunas()) {
            UiHelper.peringatan("Kuitansi hanya dapat diunduh ke PDF setelah nominal pembayaran fix dan transaksi LUNAS.");
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Simpan Kuitansi Pembayaran (PDF)");
        chooser.setInitialFileName("Kwitansi-" + kwitansiAktif.getIdPembayaran() + "-" + kwitansiAktif.getKodeReservasi() + ".pdf");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Dokumen PDF (*.pdf)", "*.pdf"));

        Path downloads = Path.of(System.getProperty("user.home"), "Downloads");
        Path dirAwal = Files.isDirectory(downloads) ? downloads : Path.of(System.getProperty("user.home"));
        chooser.setInitialDirectory(dirAwal.toFile());

        File file = chooser.showSaveDialog(getScene() != null ? getScene().getWindow() : null);
        if (file == null) {
            return;
        }

        Path tujuan = file.toPath();
        if (!tujuan.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            tujuan = Path.of(tujuan + ".pdf");
        }

        try {
            service.eksporKwitansiPdf(kwitansiAktif.getKodeReservasi(), tujuan);
            final Path filePdf = tujuan.toAbsolutePath();
            UiHelper.infoDenganAksi(
                    "Kuitansi PDF Terunduh",
                    filePdf.getFileName().toString() + " berhasil disimpan.",
                    "Buka PDF",
                    () -> bukaFilePdf(filePdf),
                    "Buka Folder",
                    () -> bukaFolderFile(filePdf));
        } catch (ValidasiInputException e) {
            UiHelper.peringatan(e.getMessage());
        } catch (IOException e) {
            UiHelper.error("Gagal menyimpan PDF: " + e.getMessage());
        }
    }

    private void bukaFilePdf(Path filePdf) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(filePdf.toFile());
                return;
            }
            if (System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win")) {
                new ProcessBuilder("cmd", "/c", "start", "", filePdf.toString()).start();
                return;
            }
            UiHelper.peringatan("Sistem operasi tidak mendukung pembukaan file otomatis.");
        } catch (IOException | UnsupportedOperationException e) {
            UiHelper.error("Tidak dapat membuka file PDF: " + e.getMessage());
        }
    }

    private void bukaFolderFile(Path filePdf) {
        try {
            if (System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win")) {
                new ProcessBuilder("explorer.exe", "/select," + filePdf.toString()).start();
                return;
            }
            Path folder = filePdf.getParent();
            if (folder != null && Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(folder.toFile());
                return;
            }
            UiHelper.peringatan("Sistem operasi tidak mendukung pembukaan folder otomatis.");
        } catch (IOException | UnsupportedOperationException e) {
            UiHelper.error("Tidak dapat membuka folder: " + e.getMessage());
        }
    }

    private void aksiCetakKwitansi() {
        if (kwitansiAktif == null || !kwitansiAktif.isLunas()) {
            UiHelper.peringatan("Kuitansi hanya dapat dicetak setelah nominal pembayaran fix dan transaksi LUNAS.");
            return;
        }
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job == null) {
            UiHelper.peringatan("Printer tidak ditemukan pada perangkat ini. Gunakan tombol Unduh PDF untuk menyimpan kuitansi.");
            return;
        }
        boolean disetujui = job.showPrintDialog(getScene() != null ? getScene().getWindow() : null);
        if (!disetujui) {
            return;
        }

        Reservasi reservasi = null;
        try {
            reservasi = service.cariReservasi(kwitansiAktif.getKodeReservasi());
        } catch (ValidasiInputException ignored) {
            // Tetap cetak data pembayaran walaupun detail reservasi tidak ditemukan
        }

        VBox nodeCetak = buatNodeCetak(reservasi, kwitansiAktif);
        nodeCetak.applyCss();
        nodeCetak.autosize();
        nodeCetak.layout();

        PageLayout layout = job.getJobSettings().getPageLayout();
        double lebarCetak = layout.getPrintableWidth();
        if (nodeCetak.getBoundsInParent().getWidth() > lebarCetak && lebarCetak > 0) {
            double skala = lebarCetak / nodeCetak.getBoundsInParent().getWidth();
            nodeCetak.getTransforms().add(new Scale(skala, skala));
        }

        boolean ok = job.printPage(nodeCetak);
        if (ok) {
            job.endJob();
            UiHelper.info("Kuitansi " + kwitansiAktif.getIdPembayaran() + " berhasil dikirim ke printer.");
        } else {
            UiHelper.error("Gagal mencetak kuitansi.");
        }
    }

    private VBox buatNodeCetak(Reservasi reservasi, Pembayaran p) {
        Hotel hotel = service.getHotel();
        Label judul = new Label(hotel.getNamaHotel().toUpperCase(ID_LOCALE));
        judul.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #111827;");
        Label alamat = new Label(hotel.getAlamat());
        alamat.setStyle("-fx-font-size: 10.5px; -fx-text-fill: #6B7280;");
        Label sub = new Label("KWITANSI PEMBAYARAN RESMI");
        sub.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #8A6110;");

        GridPane info = new GridPane();
        info.setHgap(18);
        info.setVgap(6);
        info.addRow(0, labelCetak("ID Pembayaran"), nilaiCetak(p.getIdPembayaran()),
                labelCetak("Kode Reservasi"), nilaiCetak(p.getKodeReservasi()));
        info.addRow(1, labelCetak("Tanggal Bayar"), nilaiCetak(p.getTanggalBayar().format(FMT_WAKTU)),
                labelCetak("Metode"), nilaiCetak(p.getMetode().getLabel()));

        if (reservasi != null) {
            info.addRow(2, labelCetak("Nama Tamu"), nilaiCetak(reservasi.getTamu().getNama()),
                    labelCetak("Keanggotaan"), nilaiCetak(reservasi.getTamu().getTipeMember().getLabelBadge()));
            info.addRow(3, labelCetak("Kamar"),
                    nilaiCetak("Kamar " + reservasi.getKamar().getNomorKamar() + " - " + reservasi.getKamar().getNamaKamar()),
                    labelCetak("Jadwal"),
                    nilaiCetak(reservasi.getTanggalCheckIn().format(FMT_TANGGAL)
                            + " s.d. " + reservasi.getTanggalCheckOut().format(FMT_TANGGAL)));
        }

        GridPane rincian = new GridPane();
        rincian.setHgap(16);
        rincian.setVgap(5);
        int rowIdx = 0;
        rincian.addRow(rowIdx++, labelCetak("Tagihan Kamar"), nilaiCetak(UiHelper.rupiah(p.getTotalTagihan())));
        rincian.addRow(rowIdx++, labelCetak("Biaya Admin"), nilaiCetak(UiHelper.rupiah(p.getBiayaAdmin())));
        rincian.addRow(rowIdx++, labelCetak("TOTAL DIBAYAR"), nilaiCetak(UiHelper.rupiah(p.hitungTotalDibayar())));
        rincian.addRow(rowIdx++, labelCetak("Nominal Dibayar"), nilaiCetak(UiHelper.rupiah(p.getNominalBayar())));
        rincian.addRow(rowIdx, labelCetak("Kembalian"), nilaiCetak(UiHelper.rupiah(p.hitungKembalian())));

        Label footer = new Label("Status: " + (p.isLunas() ? "LUNAS" : "BELUM LUNAS")
                + "  •  Terima kasih telah menginap di " + hotel.getNamaHotel() + ".");
        footer.setStyle("-fx-font-size: 10.5px; -fx-text-fill: #374151;");

        VBox ttdKiri = new VBox(
                2,
                labelCetak("Tamu / Guest,"),
                ruangTtd(),
                nilaiCetak("( " + (reservasi != null ? reservasi.getTamu().getNama() : "Tamu Hotel") + " )"),
                labelCetak("Tamu / Penyewa")
        );
        VBox ttdKanan = new VBox(
                2,
                labelCetak("Jakarta, " + p.getTanggalBayar().format(FMT_TANGGAL)),
                labelCetak("Penanggung Jawab,"),
                buatTtdCetak(),
                nilaiCetak("Front Office Manager"),
                labelCetak(hotel.getNamaHotel())
        );
        Region spTtd = new Region();
        HBox.setHgrow(spTtd, Priority.ALWAYS);
        HBox blokTtd = new HBox(16, ttdKiri, spTtd, ttdKanan);
        blokTtd.setPadding(new Insets(8, 0, 0, 0));

        VBox card = new VBox(12, new VBox(2, judul, alamat, sub), new Separator(), info, new Separator(), rincian, blokTtd, new Separator(), footer);
        card.setPrefWidth(520);
        card.setPadding(new Insets(24));
        card.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D1D5DB; -fx-border-width: 1;");
        return card;
    }

    private Label labelCetak(String teks) {
        Label lbl = new Label(teks);
        lbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #6B7280;");
        return lbl;
    }

    private Label nilaiCetak(String teks) {
        Label lbl = new Label(teks);
        lbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #111827;");
        return lbl;
    }

    private Region ruangTtd() {
        Region ruang = new Region();
        ruang.setMinHeight(36);
        return ruang;
    }

    private StackPane buatTtdCetak() {
        Color tinta = Color.rgb(17, 37, 70);
        // Koordinat SVG (Y mengarah ke bawah: svgY = 40 - pdfY) mencerminkan goresan pulpen pada PDF
        SVGPath kapital = buatGoresanSvg(
                "M12 34 C17 22 26 11 28 4 C29 0 23 -1 20 2 C16 13 12 26 9 38 "
                        + "C6 30 11 20 15 17 C25 9 39 7 36 10 C32 14 22 20 24 23",
                1.65, tinta);
        SVGPath tubuh = buatGoresanSvg(
                "M24 23 C28 27 33 33 38 33 C41 32 42 24 44 25 C46 26 45 32 48 32 "
                        + "C53 28 61 9 58 7 C55 6 51 26 54 32 C57 31 59 24 62 24 "
                        + "C65 25 64 32 66 32 C69 31 71 25 73 25 C75 26 75 31 77 33 "
                        + "C79 38 78 45 75 45 C71 45 74 33 85 27 "
                        + "C89 22 94 16 93 18 C91 23 93 31 96 31 C99 31 101 25 104 25 "
                        + "C106 26 107 32 109 32 C112 31 114 27 117 27 C123 26 129 25 134 24",
                1.3, tinta);
        SVGPath aksenParaf = buatGoresanSvg(
                "M50 16 C57 14 64 13 70 12 M24 38 C56 41 92 38 118 36 C121 35.5 124 35 126 35",
                1.05, tinta);

        Group grup = new Group(kapital, tubuh, aksenParaf);
        StackPane wadah = new StackPane(grup);
        wadah.setAlignment(Pos.CENTER_LEFT);
        wadah.setMinHeight(42);
        wadah.setPrefHeight(42);
        return wadah;
    }

    private SVGPath buatGoresanSvg(String path, double tebal, Color warna) {
        SVGPath svg = new SVGPath();
        svg.setContent(path);
        svg.setFill(Color.TRANSPARENT);
        svg.setStroke(warna);
        svg.setStrokeWidth(tebal);
        svg.setStrokeLineCap(StrokeLineCap.ROUND);
        svg.setStrokeLineJoin(StrokeLineJoin.ROUND);
        return svg;
    }

    public void refresh() {
        refresh(false);
    }

    private void refresh(boolean pertahankanKwitansi) {
        var riwayat = service.ambilRiwayatPembayaran();
        sedangRefresh = true;
        try {
            cbReservasi.getSelectionModel().clearSelection();
            cbReservasi.setItems(FXCollections.observableArrayList(service.ambilReservasiBelumLunas()));
            if (!cbReservasi.getItems().isEmpty()) {
                cbReservasi.getSelectionModel().selectFirst();
            }
            perbaruiRingkasan();

            tabelRiwayat.setItems(FXCollections.observableArrayList(riwayat));
            tabelRiwayat.refresh();
        } finally {
            sedangRefresh = false;
        }

        if (pertahankanKwitansi && kwitansiAktif != null) {
            perbaruiAksiKwitansi();
            return;
        }

        if (!cbReservasi.getItems().isEmpty()) {
            perbaruiPreviewRealtime();
        } else if (!riwayat.isEmpty()) {
            tampilkanInvoice(riwayat.get(riwayat.size() - 1));
        } else {
            perbaruiPreviewRealtime();
        }
    }
}
