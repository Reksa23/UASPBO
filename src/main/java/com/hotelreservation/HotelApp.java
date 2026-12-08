package com.hotelreservation;

import atlantafx.base.theme.CupertinoLight;

import com.hotelreservation.model.Hotel;
import com.hotelreservation.repository.HotelRepository;
import com.hotelreservation.repository.InMemoryHotelRepository;
import com.hotelreservation.service.HotelService;
import com.hotelreservation.view.DashboardPanel;
import com.hotelreservation.view.IconFactory;
import com.hotelreservation.view.KamarPanel;
import com.hotelreservation.view.PembayaranPanel;
import com.hotelreservation.view.ReservasiPanel;
import com.hotelreservation.view.TamuPanel;
import com.hotelreservation.view.UiHelper;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Titik awal aplikasi JavaFX modern (Modern Clean Light — CupertinoLight + Airbnb/macOS style):
 * merakit Hotel, Repository, Service (DIP), overlay Modal & Toast in-app, serta shell 5 layar.
 */
public class HotelApp extends Application {

    private HotelService service;
    private Stage primaryStage;
    private StackPane pageHost;
    private VBox headerTitleBox;
    private Label lblHeaderJudul;
    private Label lblHeaderSub;
    private Label lblWidgetOkupansi;
    private Label lblWidgetNote;
    private ProgressBar pbSidebarOkupansi;
    private Button btnFullscreen;

    private DashboardPanel dashboardPanel;
    private KamarPanel kamarPanel;
    private TamuPanel tamuPanel;
    private ReservasiPanel reservasiPanel;
    private PembayaranPanel pembayaranPanel;

    private List<Button> navButtons;
    private String halamanAktif = "dashboard";

    @Override
    public void start(Stage stage) throws Exception {
        this.primaryStage = stage;
        Application.setUserAgentStylesheet(new CupertinoLight().getUserAgentStylesheet());

        Hotel hotel = new Hotel("Grand Nusantara Hotel", "Jl. Jenderal Sudirman No. 88, Jakarta");
        HotelRepository repository = new InMemoryHotelRepository();
        this.service = new HotelService(hotel, repository);
        this.service.muatDataAwal();

        Runnable onDataChanged = this::perbaruiWidgetSidebar;
        this.dashboardPanel = new DashboardPanel(service, this::tampilkanHalaman);
        this.kamarPanel = new KamarPanel(service, onDataChanged);
        this.tamuPanel = new TamuPanel(service, onDataChanged);
        this.reservasiPanel = new ReservasiPanel(service, onDataChanged);
        this.pembayaranPanel = new PembayaranPanel(service, onDataChanged);

        VBox sidebar = buatSidebar();
        HBox topBar = buatTopHeader();

        this.pageHost = new StackPane();
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(pageHost.widthProperty());
        clip.heightProperty().bind(pageHost.heightProperty());
        pageHost.setClip(clip);

        BorderPane contentShell = new BorderPane();
        contentShell.setTop(topBar);
        contentShell.setCenter(pageHost);

        BorderPane appShell = new BorderPane();
        appShell.setLeft(sidebar);
        appShell.setCenter(contentShell);

        StackPane modalHost = new StackPane();
        modalHost.getStyleClass().add("modal-backdrop");
        modalHost.setVisible(false);
        modalHost.setManaged(false);

        VBox toastHost = new VBox(10);
        toastHost.setAlignment(Pos.TOP_RIGHT);
        toastHost.setPickOnBounds(false);
        toastHost.setMaxWidth(380);
        toastHost.setMaxHeight(Region.USE_PREF_SIZE);
        toastHost.setPadding(new Insets(18, 22, 0, 0));
        StackPane.setAlignment(toastHost, Pos.TOP_RIGHT);

        UiHelper.initOverlay(modalHost, toastHost);

        StackPane rootStack = new StackPane(appShell, modalHost, toastHost);

        tampilkanHalaman("dashboard");
        perbaruiWidgetSidebar();

        Scene scene = new Scene(rootStack, 1260, 790);
        scene.getStylesheets().add(
                UiHelper.class.getResource("/com/hotelreservation/css/style.css").toExternalForm());
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.F11) {
                toggleFullscreen();
                e.consume();
            }
        });

        stage.setTitle(hotel.getNamaHotel() + " — Sistem Reservasi Hotel");
        stage.setFullScreenExitHint("Tekan ESC atau F11 untuk keluar dari mode layar penuh");
        stage.fullScreenProperty().addListener((obs, lama, aktif) -> perbaruiTombolFullscreen(aktif));
        stage.setMinWidth(1060);
        stage.setMinHeight(700);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();

        UiHelper.animasiSorot(appShell);
    }

    private VBox buatSidebar() {
        StackPane emblem = new StackPane(IconFactory.buat(IconFactory.CROWN, 18));
        emblem.getStyleClass().add("brand-emblem");
        Label brandTitle = new Label("Grand Nusantara");
        brandTitle.getStyleClass().add("brand-title");
        Label brandSub = new Label("Boutique Hotel Suite");
        brandSub.getStyleClass().add("brand-subtitle");

        HBox brandCard = new HBox(11, emblem, new VBox(1, brandTitle, brandSub));
        brandCard.setAlignment(Pos.CENTER_LEFT);
        brandCard.getStyleClass().add("brand-card");

        Label menuLabel = new Label("NAVIGASI");
        menuLabel.getStyleClass().add("sidebar-section");

        Button btnDashboard = buatTombolNav("Ringkasan", IconFactory.DASHBOARD, "dashboard");
        Button btnKamar = buatTombolNav("Kamar Hotel", IconFactory.KAMAR, "kamar");
        Button btnTamu = buatTombolNav("Direktori Tamu", IconFactory.TAMU, "tamu");
        Button btnReservasi = buatTombolNav("Reservasi", IconFactory.RESERVASI, "reservasi");
        Button btnPembayaran = buatTombolNav("Pembayaran", IconFactory.PEMBAYARAN, "pembayaran");
        this.navButtons = List.of(btnDashboard, btnKamar, btnTamu, btnReservasi, btnPembayaran);

        VBox navList = new VBox(5, btnDashboard, btnKamar, btnTamu, btnReservasi, btnPembayaran);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label widgetJudul = new Label("OKUPANSI HOTEL");
        widgetJudul.getStyleClass().add("sidebar-widget-title");
        this.lblWidgetOkupansi = new Label("0.0%");
        this.lblWidgetOkupansi.getStyleClass().add("sidebar-widget-pct");
        this.pbSidebarOkupansi = new ProgressBar(0);
        this.pbSidebarOkupansi.getStyleClass().add("gold-progress");
        this.pbSidebarOkupansi.setMaxWidth(Double.MAX_VALUE);
        this.pbSidebarOkupansi.setPrefHeight(6);
        this.lblWidgetNote = new Label();
        this.lblWidgetNote.getStyleClass().add("sidebar-widget-note");
        VBox widget = new VBox(7, widgetJudul, lblWidgetOkupansi, pbSidebarOkupansi, lblWidgetNote);
        widget.getStyleClass().add("sidebar-widget");

        VBox sidebar = new VBox(12, brandCard, menuLabel, navList, spacer, widget);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(248);
        sidebar.setMinWidth(248);
        return sidebar;
    }

    private Button buatTombolNav(String teks, String iconPath, String kunciHalaman) {
        Button btn = new Button(teks);
        btn.setGraphic(IconFactory.buat(iconPath, 16));
        btn.setGraphicTextGap(12);
        btn.setUserData(kunciHalaman);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.getStyleClass().add("nav-pill");
        btn.setOnAction(e -> tampilkanHalaman(kunciHalaman));
        UiHelper.pasangEfekNav(btn);
        return btn;
    }

    private HBox buatTopHeader() {
        this.lblHeaderJudul = new Label("Ringkasan");
        this.lblHeaderJudul.getStyleClass().add("header-title");
        this.lblHeaderSub = new Label("Pantau operasional hotel hari ini");
        this.lblHeaderSub.getStyleClass().add("header-subtitle");
        this.headerTitleBox = new VBox(2, lblHeaderJudul, lblHeaderSub);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", Locale.forLanguageTag("id-ID"));
        Label lblTanggal = new Label(LocalDate.now().format(fmt));
        lblTanggal.getStyleClass().add("date-chip");

        this.btnFullscreen = UiHelper.buatTombol("Layar Penuh", "btn-outline", IconFactory.MAXIMIZE,
                this::toggleFullscreen);
        Button btnRefresh = UiHelper.buatTombol("Segarkan", "btn-outline", IconFactory.REFRESH,
                () -> tampilkanHalaman(halamanAktif));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(10, headerTitleBox, spacer, lblTanggal, btnFullscreen, btnRefresh);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("top-bar");
        return header;
    }

    private void tampilkanHalaman(String kunci) {
        this.halamanAktif = kunci;
        UiHelper.tutupModal();
        Node panel;
        switch (kunci) {
            case "kamar" -> {
                kamarPanel.refresh();
                panel = kamarPanel;
                lblHeaderJudul.setText("Kamar Hotel");
                lblHeaderSub.setText("Kelola kamar Standard & Suite, fasilitas, serta tarif per malam");
            }
            case "tamu" -> {
                tamuPanel.refresh();
                panel = tamuPanel;
                lblHeaderJudul.setText("Direktori Tamu");
                lblHeaderSub.setText("Profil tamu terdaftar dan pengelolaan keanggotaan Reguler / Member / VIP");
            }
            case "reservasi" -> {
                reservasiPanel.refresh();
                panel = reservasiPanel;
                lblHeaderJudul.setText("Reservasi Kamar");
                lblHeaderSub.setText("Pemesanan kamar bebas bentrok, check-in, check-out, dan pembatalan");
            }
            case "pembayaran" -> {
                pembayaranPanel.refresh();
                panel = pembayaranPanel;
                lblHeaderJudul.setText("Pembayaran & Invoice");
                lblHeaderSub.setText("Proses pelunasan tagihan reservasi dan cetak kwitansi resmi");
            }
            default -> {
                dashboardPanel.refresh();
                panel = dashboardPanel;
                lblHeaderJudul.setText("Ringkasan Operasional");
                lblHeaderSub.setText("Ikhtisar okupansi, ketersediaan kamar, dan reservasi terkini");
            }
        }

        pageHost.getChildren().setAll(panel);
        UiHelper.animasiSorot(headerTitleBox);
        UiHelper.animasiMasukHalaman(panel);
        if (panel instanceof Pane pane) {
            UiHelper.animasiStagger(pane.getChildren(), 55);
        }

        perbaruiWidgetSidebar();

        for (Button btn : navButtons) {
            btn.getStyleClass().remove("nav-pill-active");
            if (kunci.equals(btn.getUserData())) {
                btn.getStyleClass().add("nav-pill-active");
            }
        }
    }

    public void toggleFullscreen() {
        if (primaryStage != null) {
            primaryStage.setFullScreen(!primaryStage.isFullScreen());
        }
    }

    private void perbaruiTombolFullscreen(boolean aktif) {
        if (btnFullscreen == null) {
            return;
        }
        btnFullscreen.setText(aktif ? "Keluar Layar Penuh" : "Layar Penuh");
        btnFullscreen.setGraphic(IconFactory.buat(aktif ? IconFactory.MINIMIZE : IconFactory.MAXIMIZE, 14));
    }

    private void perbaruiWidgetSidebar() {
        double okupansi = service.getHotel().hitungOkupansi();
        int tersedia = service.hitungJumlahKamarTersedia();
        int total = service.ambilSemuaKamar().size();
        lblWidgetOkupansi.setText(String.format("%.1f%%", okupansi));
        UiHelper.animasiProgress(pbSidebarOkupansi, okupansi / 100.0);
        lblWidgetNote.setText(tersedia + " dari " + total + " kamar tersedia");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
