package com.hotelreservation.view;

import com.hotelreservation.HotelApp;
import com.hotelreservation.exception.HotelException;
import com.hotelreservation.model.Kamar;
import com.hotelreservation.service.HotelService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Layar 1: Manajemen Data Kamar (Standard & Suite) secara polos dan langsung.
 */
public final class KamarView extends VBox {

    private final HotelService service;
    private final Runnable onDataChanged;
    private final TableView<Kamar> tabel = new TableView<>();

    public KamarView(HotelService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;
        setSpacing(12);
        setPadding(new Insets(14));

        VBox form = buatForm();
        siapkanTabel();
        VBox.setVgrow(tabel, Priority.ALWAYS);

        getChildren().addAll(form, tabel);
        refresh();
    }

    private VBox buatForm() {
        ComboBox<String> cbTipe = new ComboBox<>(FXCollections.observableArrayList("Standard", "Suite"));
        cbTipe.setValue("Standard");

        TextField tfNomor = new TextField();
        tfNomor.setPromptText("Contoh: 104");
        TextField tfLantai = new TextField();
        tfLantai.setPromptText("Contoh: 1");
        TextField tfHarga = new TextField();
        tfHarga.setPromptText("Contoh: 500000");
        TextField tfKapasitas = new TextField();
        tfKapasitas.setPromptText("Contoh: 2");
        TextField tfButler = new TextField("150000");
        tfButler.setDisable(true);

        CheckBox cbSarapan = new CheckBox("Sarapan Pagi (+Rp75rb)");
        CheckBox cbLounge = new CheckBox("Akses VIP Lounge (+Rp200rb)");
        cbLounge.setDisable(true);

        cbTipe.setOnAction(e -> {
            boolean suite = "Suite".equals(cbTipe.getValue());
            cbSarapan.setDisable(suite);
            if (suite) cbSarapan.setSelected(false);
            tfButler.setDisable(!suite);
            cbLounge.setDisable(!suite);
            if (!suite) cbLounge.setSelected(false);
        });

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.addRow(0, new Label("Tipe Kamar"), cbTipe, new Label("Nomor Kamar"), tfNomor, new Label("Lantai"), tfLantai);
        grid.addRow(1, new Label("Harga Dasar"), tfHarga, new Label("Kapasitas"), tfKapasitas, new Label("Biaya Butler"), tfButler);

        Button btnTambah = new Button("Tambah Kamar");
        btnTambah.setOnAction(e -> {
            try {
                int lantai = Integer.parseInt(tfLantai.getText().trim());
                double harga = Double.parseDouble(tfHarga.getText().trim());
                int kapasitas = Integer.parseInt(tfKapasitas.getText().trim());
                if ("Standard".equals(cbTipe.getValue())) {
                    service.tambahKamarStandard(tfNomor.getText(), lantai, harga, kapasitas, cbSarapan.isSelected());
                } else {
                    double butler = Double.parseDouble(tfButler.getText().trim());
                    service.tambahKamarSuite(tfNomor.getText(), lantai, harga, kapasitas, butler, cbLounge.isSelected());
                }
                tfNomor.clear();
                tfLantai.clear();
                tfHarga.clear();
                tfKapasitas.clear();
                refresh();
                onDataChanged.run();
                HotelApp.tampilkanInfo("Kamar berhasil ditambahkan.");
            } catch (NumberFormatException ex) {
                HotelApp.tampilkanError("Lantai, kapasitas, harga, dan biaya butler harus berupa angka.");
            } catch (HotelException ex) {
                HotelApp.tampilkanError(ex.getMessage());
            }
        });

        Button btnHapus = new Button("Hapus Kamar Terpilih");
        btnHapus.setOnAction(e -> {
            Kamar terpilih = tabel.getSelectionModel().getSelectedItem();
            if (terpilih == null) {
                HotelApp.tampilkanError("Pilih kamar pada tabel terlebih dahulu.");
                return;
            }
            try {
                service.hapusKamar(terpilih.getNomorKamar());
                refresh();
                onDataChanged.run();
                HotelApp.tampilkanInfo("Kamar " + terpilih.getNomorKamar() + " berhasil dihapus.");
            } catch (HotelException ex) {
                HotelApp.tampilkanError(ex.getMessage());
            }
        });

        HBox opsiDanTombol = new HBox(12, cbSarapan, cbLounge, btnTambah, btnHapus);
        opsiDanTombol.setAlignment(Pos.CENTER_LEFT);

        VBox box = new VBox(10, grid, opsiDanTombol);
        box.setPadding(new Insets(12));
        box.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D1D5DB; -fx-border-radius: 6; -fx-background-radius: 6;");
        return box;
    }

    private void siapkanTabel() {
        TableColumn<Kamar, String> cNomor = new TableColumn<>("Nomor");
        cNomor.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNomorKamar()));
        TableColumn<Kamar, String> cTipe = new TableColumn<>("Tipe");
        cTipe.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipeKamar()));
        TableColumn<Kamar, String> cLantai = new TableColumn<>("Lantai");
        cLantai.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getLantai())));
        TableColumn<Kamar, String> cKapasitas = new TableColumn<>("Kapasitas");
        cKapasitas.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKapasitas() + " org"));
        TableColumn<Kamar, String> cHarga = new TableColumn<>("Harga / Malam");
        cHarga.setCellValueFactory(d -> new SimpleStringProperty(HotelApp.rupiah(d.getValue().hitungHargaPerMalam())));
        TableColumn<Kamar, String> cFasilitas = new TableColumn<>("Fasilitas");
        cFasilitas.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFasilitas()));
        TableColumn<Kamar, String> cStatus = new TableColumn<>("Status");
        cStatus.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));

        tabel.getColumns().addAll(List.of(cNomor, cTipe, cLantai, cKapasitas, cHarga, cFasilitas, cStatus));
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    public void refresh() {
        tabel.setItems(FXCollections.observableArrayList(service.ambilSemuaKamar()));
        tabel.refresh();
    }
}
