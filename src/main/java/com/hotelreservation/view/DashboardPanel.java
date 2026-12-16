package com.hotelreservation.view;

import com.hotelreservation.model.Kamar;
import com.hotelreservation.model.Reservasi;
import com.hotelreservation.service.HotelService;

import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Layar 1 (Ringkasan / Dashboard): welcome banner hangat, 4 kartu KPI Bento,
 * grid status kamar real-time, dan tabel reservasi terkini.
 */
public final class DashboardPanel extends ScrollPane {

    private final HotelService service;
    private final Consumer<String> onNavigate;

    private final Label lblBannerChip = new Label();
    private final Label lblTotalKamar = new Label();
    private final Label lblDetailKamar = new Label();
    private final Label lblKamarTersedia = new Label();
    private final Label lblOkupansi = new Label();
    private final ProgressBar pbOkupansi = new ProgressBar(0);
    private final Label lblPendapatan = new Label();
    private final Label lblReservasiAktif = new Label();

    private final HBox barisKpi;
    private final FlowPane gridKamar = new FlowPane(14, 14);
    private final TableView<Reservasi> tabelReservasi = new TableView<>();

    public DashboardPanel(HotelService service, Consumer<String> onNavigate) {
        this.service = service;
        this.onNavigate = onNavigate;
        getStyleClass().add("page-scroll");
        setFitToWidth(true);

        HBox welcomeBanner = buatWelcomeBanner();
        this.barisKpi = buatBarisKpi();

        Label judulGrid = new Label("Status Kamar Real-Time");
        judulGrid.getStyleClass().add("card-title");
        Label subGrid = new Label("Pantau ketersediaan seluruh tipe kamar beserta tarif per malam secara langsung.");
        subGrid.getStyleClass().add("card-subtitle");

        Button btnKelolaKamar = UiHelper.buatTombol("Kelola Kamar  →", "btn-outline", () -> onNavigate.accept("kamar"));
        Region spacerGrid = new Region();
        HBox.setHgrow(spacerGrid, Priority.ALWAYS);
        HBox headerGrid = new HBox(12, new VBox(2, judulGrid, subGrid), spacerGrid, btnKelolaKamar);
        headerGrid.setAlignment(Pos.CENTER_LEFT);
        VBox kartuGrid = UiHelper.kartu(14, headerGrid, gridKamar);

        Label judulTabel = new Label("Reservasi Terbaru");
        judulTabel.getStyleClass().add("card-title");
        Label subTabel = new Label("Daftar transaksi pemesanan aktif dan status check-in tamu.");
        subTabel.getStyleClass().add("card-subtitle");

        Button btnLihatReservasi = UiHelper.buatTombol("Semua Reservasi  →", "btn-outline", () -> onNavigate.accept("reservasi"));
        Region spacerTbl = new Region();
        HBox.setHgrow(spacerTbl, Priority.ALWAYS);
        HBox headerTabel = new HBox(12, new VBox(2, judulTabel, subTabel), spacerTbl, btnLihatReservasi);
        headerTabel.setAlignment(Pos.CENTER_LEFT);

        tabelReservasi.getColumns().add(UiHelper.<Reservasi>kolom("Kode", Reservasi::getKodeReservasi, 85));
        tabelReservasi.getColumns().add(UiHelper.<Reservasi>kolom("Tamu", r -> r.getTamu().getNama(), 205));
        tabelReservasi.getColumns().add(UiHelper.<Reservasi>kolom(
                "Kamar", r -> "Kamar " + r.getKamar().getNomorKamar() + " — " + r.getKamar().getNamaKamar(), 195));
        tabelReservasi.getColumns().add(UiHelper.<Reservasi>kolom("Check-In", r -> UiHelper.tanggal(r.getTanggalCheckIn()), 105));
        tabelReservasi.getColumns().add(UiHelper.<Reservasi>kolom("Check-Out", r -> UiHelper.tanggal(r.getTanggalCheckOut()), 105));
        tabelReservasi.getColumns().add(UiHelper.<Reservasi>kolom("Total Tagihan", r -> UiHelper.rupiah(r.hitungTotalBiaya()), 125));
        tabelReservasi.getColumns().add(UiHelper.<Reservasi>kolomBadge(
                "Status", r -> r.getStatus().getLabel(), r -> UiHelper.styleStatusReservasi(r.getStatus()), 160));
        UiHelper.konfigurasiTabel(tabelReservasi, "Belum ada transaksi reservasi.");
        tabelReservasi.setPrefHeight(235);

        VBox kartuTabel = UiHelper.kartu(14, headerTabel, tabelReservasi);

        VBox konten = new VBox(18, welcomeBanner, barisKpi, kartuGrid, kartuTabel);
        konten.getStyleClass().add("page-container");
        setContent(konten);

        refresh();
    }

    private HBox buatWelcomeBanner() {
        Label title = new Label("Selamat Datang di " + service.getHotel().getNamaHotel());
        title.getStyleClass().add("welcome-title");
        Label sub = new Label(service.getHotel().getAlamat() + "  •  Operasional Front Desk & Reservasi");
        sub.getStyleClass().add("welcome-subtitle");
        VBox kiri = new VBox(4, title, sub);

        lblBannerChip.getStyleClass().addAll("badge", "badge-gold");

        Button btnBuat = UiHelper.buatTombol("Buat Reservasi Baru", "btn-accent", UiHelper.ICON_PLUS,
                () -> onNavigate.accept("reservasi"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox banner = new HBox(12, kiri, spacer, lblBannerChip, btnBuat);
        banner.setAlignment(Pos.CENTER_LEFT);
        banner.getStyleClass().add("welcome-banner");
        return banner;
    }

    private HBox buatBarisKpi() {
        VBox kpi1 = buatKartuKpi("Total Kamar", UiHelper.ICON_KAMAR, "kpi-icon-gold", lblTotalKamar, lblDetailKamar);
        Label noteTersedia = new Label("Siap menerima tamu hari ini");
        VBox kpi2 = buatKartuKpi("Kamar Tersedia", UiHelper.ICON_CHECK_CIRCLE, "kpi-icon-emerald", lblKamarTersedia, noteTersedia);

        StackPane iconOkupansi = UiHelper.buatKotakKpi(UiHelper.ICON_TRENDING_UP, "kpi-icon-amber");
        Label judulOkupansi = new Label("Tingkat Okupansi");
        judulOkupansi.getStyleClass().add("kpi-label");
        HBox topOkupansi = new HBox(10, iconOkupansi, judulOkupansi);
        topOkupansi.setAlignment(Pos.CENTER_LEFT);

        lblOkupansi.getStyleClass().add("kpi-value");
        pbOkupansi.getStyleClass().add("gold-progress");
        pbOkupansi.setMaxWidth(Double.MAX_VALUE);
        pbOkupansi.setPrefHeight(7);
        VBox kpi3 = new VBox(10, topOkupansi, lblOkupansi, pbOkupansi);
        kpi3.getStyleClass().add("kpi-card");

        VBox kpi4 = buatKartuKpi("Pendapatan Lunas", UiHelper.ICON_WALLET, "kpi-icon-blue", lblPendapatan, lblReservasiAktif);
        lblPendapatan.getStyleClass().remove("kpi-value");
        lblPendapatan.getStyleClass().add("kpi-value-small");

        HBox.setHgrow(kpi1, Priority.ALWAYS);
        HBox.setHgrow(kpi2, Priority.ALWAYS);
        HBox.setHgrow(kpi3, Priority.ALWAYS);
        HBox.setHgrow(kpi4, Priority.ALWAYS);

        UiHelper.pasangHoverKartu(kpi1);
        UiHelper.pasangHoverKartu(kpi2);
        UiHelper.pasangHoverKartu(kpi3);
        UiHelper.pasangHoverKartu(kpi4);

        return new HBox(14, kpi1, kpi2, kpi3, kpi4);
    }

    private VBox buatKartuKpi(String judul, String iconPath, String iconStyle, Label nilai, Label catatan) {
        StackPane icon = UiHelper.buatKotakKpi(iconPath, iconStyle);
        Label lblJudul = new Label(judul);
        lblJudul.getStyleClass().add("kpi-label");
        HBox header = new HBox(10, icon, lblJudul);
        header.setAlignment(Pos.CENTER_LEFT);

        nilai.getStyleClass().add("kpi-value");
        catatan.getStyleClass().add("kpi-note");
        VBox card = new VBox(8, header, nilai, catatan);
        card.getStyleClass().add("kpi-card");
        return card;
    }

    private VBox buatTileKamar(Kamar kamar) {
        Label lblNama = new Label(kamar.getNamaKamar());
        lblNama.getStyleClass().add("guest-name");

        String tipe = kamar.getTipeKamar();
        String tipeStyle = "Suite".equalsIgnoreCase(tipe)
                ? "badge-gold"
                : ("Standard".equalsIgnoreCase(tipe) ? "badge-gray" : "badge-blue");
        Label badgeTipe = UiHelper.badge(tipe, tipeStyle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(8, lblNama, spacer, badgeTipe);
        header.setAlignment(Pos.CENTER_LEFT);

        Label lblHarga = new Label(UiHelper.rupiah(kamar.hitungHargaPerMalam()) + " / malam");
        lblHarga.getStyleClass().add("price-big");
        lblHarga.setStyle("-fx-font-size: 14px; -fx-text-fill: #8A6110;");

        Label lblMeta = new Label("Kamar " + kamar.getNomorKamar() + "  •  Lt." + kamar.getLantai() + "  •  Maks " + kamar.getKapasitas() + " tamu");
        lblMeta.getStyleClass().add("listing-meta");

        String ringkasFasilitas = kamar.getFasilitas().stream().limit(3).collect(Collectors.joining(" • "));
        Label lblFasilitas = new Label(ringkasFasilitas);
        lblFasilitas.getStyleClass().add("kpi-note");

        Label badgeStatus = UiHelper.badge(
                kamar.getStatus().getLabel(), UiHelper.styleStatusKamar(kamar.getStatus()));

        VBox tile = new VBox(6, header, lblHarga, lblMeta, lblFasilitas, badgeStatus);
        tile.getStyleClass().add("mini-room-tile");
        UiHelper.pasangHoverKartu(tile);
        return tile;
    }

    public void refresh() {
        List<Kamar> semuaKamar = service.ambilSemuaKamar();
        int totalKamar = semuaKamar.size();
        int tersedia = service.hitungJumlahKamarTersedia();
        double okupansi = service.getHotel().hitungOkupansi();
        String detailTipe = service.ambilDaftarTipeKamar().stream()
                .map(t -> service.cariKamar("", t).size() + " " + t)
                .collect(Collectors.joining("  •  "));
        int belumLunas = service.ambilReservasiBelumLunas().size();

        lblBannerChip.setText("★  " + tersedia + " / " + totalKamar + " Kamar Siap Huni");
        lblTotalKamar.setText(totalKamar + " Kamar");
        lblDetailKamar.setText(detailTipe.isEmpty() ? "Belum ada kamar" : detailTipe);
        lblKamarTersedia.setText(tersedia + " Kamar");
        lblOkupansi.setText(String.format("%.1f%%", okupansi));
        UiHelper.animasiProgress(pbOkupansi, okupansi / 100.0);
        lblPendapatan.setText(UiHelper.rupiah(service.hitungTotalPendapatan()));
        lblReservasiAktif.setText(service.hitungJumlahReservasiAktif()
                + " reservasi aktif  •  " + belumLunas + " belum lunas");

        gridKamar.getChildren().clear();
        for (Kamar kamar : semuaKamar) {
            gridKamar.getChildren().add(buatTileKamar(kamar));
        }

        tabelReservasi.setItems(FXCollections.observableArrayList(service.ambilSemuaReservasi()));
        tabelReservasi.refresh();

        UiHelper.animasiStagger(barisKpi.getChildren(), 45);
        UiHelper.animasiStagger(gridKamar.getChildren(), 35);
    }
}
