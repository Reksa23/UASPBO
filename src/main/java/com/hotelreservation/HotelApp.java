package com.hotelreservation;

import atlantafx.base.theme.CupertinoLight;

import com.hotelreservation.model.Hotel;
import com.hotelreservation.service.HotelService;
import com.hotelreservation.view.KamarView;
import com.hotelreservation.view.ReservasiView;
import com.hotelreservation.view.TamuView;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Titik masuk GUI JavaFX (polos & sederhana dengan tema CupertinoLight dan 3 Tab utama).
 */
public class HotelApp extends Application {

    private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");

    private HotelService service;
    private Label lblRingkasan;

    @Override
    public void start(Stage stage) {
        Application.setUserAgentStylesheet(new CupertinoLight().getUserAgentStylesheet());

        Hotel hotel = new Hotel("Grand Nusantara Hotel", "Jl. Jenderal Sudirman No. 88, Jakarta");
        this.service = new HotelService(hotel);
        this.service.muatDataAwal();

        Label lblJudul = new Label(hotel.getNamaHotel() + " — Sistem Reservasi Hotel");
        lblJudul.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        this.lblRingkasan = new Label();
        this.lblRingkasan.setStyle("-fx-text-fill: #4B5563;");

        VBox header = new VBox(4, lblJudul, lblRingkasan);
        header.setPadding(new Insets(12, 16, 10, 16));
        header.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E5E7EB; -fx-border-width: 0 0 1 0;");

        KamarView kamarView = new KamarView(service, this::perbaruiRingkasan);
        TamuView tamuView = new TamuView(service, this::perbaruiRingkasan);
        ReservasiView reservasiView = new ReservasiView(service, this::perbaruiRingkasan);

        Tab tabKamar = new Tab("Data Kamar", kamarView);
        tabKamar.setClosable(false);
        Tab tabTamu = new Tab("Data Tamu", tamuView);
        tabTamu.setClosable(false);
        Tab tabReservasi = new Tab("Reservasi & Pembayaran", reservasiView);
        tabReservasi.setClosable(false);

        TabPane tabPane = new TabPane(tabKamar, tabTamu, tabReservasi);
        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> {
            if (baru == tabKamar) kamarView.refresh();
            else if (baru == tabTamu) tamuView.refresh();
            else if (baru == tabReservasi) reservasiView.refresh();
        });

        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setCenter(tabPane);

        perbaruiRingkasan();

        Scene scene = new Scene(root, 1040, 680);
        stage.setTitle(hotel.getNamaHotel() + " — Sistem Reservasi Hotel");
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    private void perbaruiRingkasan() {
        int totalKamar = service.ambilSemuaKamar().size();
        int tersedia = service.getHotel().cariKamarTersedia().size();
        double okupansi = service.getHotel().hitungOkupansi();
        lblRingkasan.setText(String.format(
                "Total Kamar: %d  |  Tersedia: %d  |  Okupansi: %.1f%%  |  Pendapatan Lunas: %s",
                totalKamar, tersedia, okupansi, rupiah(service.hitungTotalPendapatan())));
    }

    public static void tampilkanInfo(String pesan) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, pesan);
        alert.setHeaderText("Informasi");
        alert.showAndWait();
    }

    public static void tampilkanError(String pesan) {
        Alert alert = new Alert(Alert.AlertType.WARNING, pesan);
        alert.setHeaderText("Periksa Data / Aturan Bisnis");
        alert.showAndWait();
    }

    public static String rupiah(double nilai) {
        NumberFormat idr = NumberFormat.getCurrencyInstance(ID_LOCALE);
        idr.setMaximumFractionDigits(0);
        return idr.format(nilai);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
