package com.hotelreservation.view;

import com.hotelreservation.HotelApp;
import com.hotelreservation.exception.HotelException;
import com.hotelreservation.model.Kamar;
import com.hotelreservation.model.Pembayaran;
import com.hotelreservation.model.Reservasi;
import com.hotelreservation.model.Tamu;
import com.hotelreservation.service.HotelService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.List;

/**
 * Layar 3: Pembuatan Reservasi, Cek Bentrok, Check-In/Out, dan Pembayaran.
 */
public final class ReservasiView extends VBox {

    private final HotelService service;
    private final Runnable onDataChanged;

    private final ComboBox<Tamu> cbTamu = new ComboBox<>();
    private final DatePicker dpCheckIn = new DatePicker(LocalDate.now());
    private final DatePicker dpCheckOut = new DatePicker(LocalDate.now().plusDays(1));
    private final ComboBox<Kamar> cbKamar = new ComboBox<>();
    private final TextField tfJumlahTamu = new TextField("1");

    private final Label lblTerpilih = new Label("Pilih baris reservasi di tabel bawah.");
    private final Label lblTagihan = new Label("Total Bayar (+Admin): Rp0");
    private final ComboBox<String> cbMetode = new ComboBox<>(FXCollections.observableArrayList(
            Pembayaran.METODE_TUNAI, Pembayaran.METODE_TRANSFER, Pembayaran.METODE_KARTU));
    private final TextField tfNominal = new TextField();

    private final TableView<Reservasi> tabel = new TableView<>();

    public ReservasiView(HotelService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;
        setSpacing(12);
        setPadding(new Insets(14));

        VBox panelBooking = buatPanelBooking();
        VBox panelAksi = buatPanelPembayaran();
        HBox.setHgrow(panelBooking, Priority.ALWAYS);
        HBox.setHgrow(panelAksi, Priority.ALWAYS);
        HBox barisAtas = new HBox(12, panelBooking, panelAksi);

        siapkanTabel();
        VBox.setVgrow(tabel, Priority.ALWAYS);

        getChildren().addAll(barisAtas, tabel);
        refresh();
    }

    private VBox buatPanelBooking() {
        Label judul = new Label("Buat Reservasi Baru");
        judul.setStyle("-fx-font-weight: bold;");

        cbTamu.setMaxWidth(Double.MAX_VALUE);
        cbKamar.setMaxWidth(Double.MAX_VALUE);
        dpCheckIn.setEditable(false);
        dpCheckOut.setEditable(false);

        dpCheckIn.valueProperty().addListener((obs, lama, baru) -> muatKamarTersedia());
        dpCheckOut.valueProperty().addListener((obs, lama, baru) -> muatKamarTersedia());

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.addRow(0, new Label("Tamu"), cbTamu);
        grid.addRow(1, new Label("Check-In"), dpCheckIn);
        grid.addRow(2, new Label("Check-Out"), dpCheckOut);
        grid.addRow(3, new Label("Kamar Tersedia"), cbKamar);
        grid.addRow(4, new Label("Jumlah Tamu"), tfJumlahTamu);

        Button btnBuat = new Button("Buat Reservasi");
        btnBuat.setOnAction(e -> {
            Tamu tamu = cbTamu.getValue();
            Kamar kamar = cbKamar.getValue();
            if (tamu == null || kamar == null) {
                HotelApp.tampilkanError("Pilih tamu dan kamar terlebih dahulu.");
                return;
            }
            try {
                int jml = Integer.parseInt(tfJumlahTamu.getText().trim());
                Reservasi r = service.buatReservasi(
                        tamu.getIdTamu(), kamar.getNomorKamar(), dpCheckIn.getValue(), dpCheckOut.getValue(), jml);
                refresh();
                onDataChanged.run();
                HotelApp.tampilkanInfo("Reservasi " + r.getKodeReservasi() + " dibuat. Total: "
                        + HotelApp.rupiah(r.hitungTotalBiaya()));
            } catch (NumberFormatException ex) {
                HotelApp.tampilkanError("Jumlah tamu harus berupa angka.");
            } catch (HotelException ex) {
                HotelApp.tampilkanError(ex.getMessage());
            }
        });

        VBox box = new VBox(8, judul, grid, btnBuat);
        box.setPadding(new Insets(12));
        box.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D1D5DB; -fx-border-radius: 6; -fx-background-radius: 6;");
        return box;
    }

    private VBox buatPanelPembayaran() {
        Label judul = new Label("Pembayaran & Status Reservasi Terpilih");
        judul.setStyle("-fx-font-weight: bold;");

        cbMetode.setValue(Pembayaran.METODE_TUNAI);
        cbMetode.setOnAction(e -> perbaruiInfoTagihan());
        tfNominal.setPromptText("Nominal bayar (Rp)");

        Button btnBayar = new Button("Bayar");
        btnBayar.setOnAction(e -> aksiBayar());

        Button btnCheckIn = new Button("Check-In");
        btnCheckIn.setOnAction(e -> aksiStatus("checkin"));

        Button btnCheckOut = new Button("Check-Out");
        btnCheckOut.setOnAction(e -> aksiStatus("checkout"));

        Button btnBatal = new Button("Batalkan");
        btnBatal.setOnAction(e -> aksiStatus("batal"));

        Button btnKwitansi = new Button("Lihat Kwitansi");
        btnKwitansi.setOnAction(e -> aksiLihatKwitansi());

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.addRow(0, new Label("Metode Bayar"), cbMetode);
        grid.addRow(1, new Label("Nominal (Rp)"), tfNominal);

        HBox tombolAksi = new HBox(8, btnBayar, btnCheckIn, btnCheckOut, btnBatal, btnKwitansi);

        VBox box = new VBox(8, judul, lblTerpilih, lblTagihan, grid, tombolAksi);
        box.setPadding(new Insets(12));
        box.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D1D5DB; -fx-border-radius: 6; -fx-background-radius: 6;");
        return box;
    }

    private void siapkanTabel() {
        TableColumn<Reservasi, String> cKode = new TableColumn<>("Kode");
        cKode.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKodeReservasi()));
        TableColumn<Reservasi, String> cTamu = new TableColumn<>("Tamu");
        cTamu.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTamu().getNama()));
        TableColumn<Reservasi, String> cKamar = new TableColumn<>("Kamar");
        cKamar.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getKamar().getNomorKamar() + " (" + d.getValue().getKamar().getTipeKamar() + ")"));
        TableColumn<Reservasi, String> cIn = new TableColumn<>("Check-In");
        cIn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTanggalCheckIn().toString()));
        TableColumn<Reservasi, String> cOut = new TableColumn<>("Check-Out");
        cOut.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTanggalCheckOut().toString()));
        TableColumn<Reservasi, String> cMalam = new TableColumn<>("Durasi");
        cMalam.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().hitungJumlahMalam() + " mlm"));
        TableColumn<Reservasi, String> cTotal = new TableColumn<>("Total Biaya");
        cTotal.setCellValueFactory(d -> new SimpleStringProperty(HotelApp.rupiah(d.getValue().hitungTotalBiaya())));
        TableColumn<Reservasi, String> cStatus = new TableColumn<>("Status");
        cStatus.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));

        tabel.getColumns().addAll(List.of(cKode, cTamu, cKamar, cIn, cOut, cMalam, cTotal, cStatus));
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabel.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> perbaruiInfoTagihan());
    }

    private void muatKamarTersedia() {
        try {
            List<Kamar> tersedia = service.cariKamarTersedia(dpCheckIn.getValue(), dpCheckOut.getValue());
            cbKamar.setItems(FXCollections.observableArrayList(tersedia));
            if (!tersedia.isEmpty()) {
                cbKamar.getSelectionModel().selectFirst();
            }
        } catch (HotelException ex) {
            cbKamar.getItems().clear();
        }
    }

    private void perbaruiInfoTagihan() {
        Reservasi r = tabel.getSelectionModel().getSelectedItem();
        if (r == null) {
            lblTerpilih.setText("Pilih baris reservasi di tabel bawah.");
            lblTagihan.setText("Total Bayar (+Admin): Rp0");
            return;
        }
        lblTerpilih.setText(r.getKodeReservasi() + " — " + r.getTamu().getNama() + " (" + r.getStatus() + ")");
        try {
            double total = service.hitungTotalDenganAdmin(r.getKodeReservasi(), cbMetode.getValue());
            lblTagihan.setText("Total Bayar (+Admin): " + HotelApp.rupiah(total));
        } catch (HotelException ex) {
            lblTagihan.setText("Total Bayar (+Admin): Rp0");
        }
    }

    private void aksiBayar() {
        Reservasi r = tabel.getSelectionModel().getSelectedItem();
        if (r == null) {
            HotelApp.tampilkanError("Pilih reservasi pada tabel terlebih dahulu.");
            return;
        }
        try {
            double nominal = Double.parseDouble(tfNominal.getText().trim());
            Pembayaran p = service.prosesPembayaran(r.getKodeReservasi(), cbMetode.getValue(), nominal);
            tfNominal.clear();
            refresh();
            onDataChanged.run();
            HotelApp.tampilkanInfo("Pembayaran " + p.getIdPembayaran() + " berhasil LUNAS. Kembalian: "
                    + HotelApp.rupiah(p.hitungKembalian()));
        } catch (NumberFormatException ex) {
            HotelApp.tampilkanError("Nominal bayar harus berupa angka.");
        } catch (HotelException ex) {
            HotelApp.tampilkanError(ex.getMessage());
        }
    }

    private void aksiStatus(String aksi) {
        Reservasi r = tabel.getSelectionModel().getSelectedItem();
        if (r == null) {
            HotelApp.tampilkanError("Pilih reservasi pada tabel terlebih dahulu.");
            return;
        }
        try {
            switch (aksi) {
                case "checkin" -> service.lakukanCheckIn(r.getKodeReservasi());
                case "checkout" -> service.lakukanCheckOut(r.getKodeReservasi());
                default -> service.batalkanReservasi(r.getKodeReservasi());
            }
            refresh();
            onDataChanged.run();
            HotelApp.tampilkanInfo("Status reservasi " + r.getKodeReservasi() + " diperbarui.");
        } catch (HotelException ex) {
            HotelApp.tampilkanError(ex.getMessage());
        }
    }

    private void aksiLihatKwitansi() {
        Reservasi r = tabel.getSelectionModel().getSelectedItem();
        if (r == null || r.getPembayaran() == null) {
            HotelApp.tampilkanError("Pilih reservasi yang sudah dibayar lunas untuk melihat kwitansi.");
            return;
        }
        TextArea area = new TextArea(r.getPembayaran().cetakKwitansi());
        area.setEditable(false);
        area.setStyle("-fx-font-family: Consolas; -fx-font-size: 12px;");
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Kwitansi Pembayaran");
        alert.setHeaderText(r.getKodeReservasi() + " — " + r.getTamu().getNama());
        alert.getDialogPane().setContent(area);
        alert.showAndWait();
    }

    public final void refresh() {
        cbTamu.setItems(FXCollections.observableArrayList(service.ambilSemuaTamu()));
        if (!cbTamu.getItems().isEmpty() && cbTamu.getValue() == null) {
            cbTamu.getSelectionModel().selectFirst();
        }
        muatKamarTersedia();
        tabel.setItems(FXCollections.observableArrayList(service.ambilSemuaReservasi()));
        tabel.refresh();
        perbaruiInfoTagihan();
    }
}
