package com.hotelreservation.view;

import com.hotelreservation.HotelApp;
import com.hotelreservation.exception.HotelException;
import com.hotelreservation.model.Tamu;
import com.hotelreservation.service.HotelService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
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
 * Layar 2: Manajemen Data Tamu & Keanggotaan (Reguler / Member / VIP).
 */
public final class TamuView extends VBox {

    private final HotelService service;
    private final Runnable onDataChanged;
    private final TableView<Tamu> tabel = new TableView<>();

    public TamuView(HotelService service, Runnable onDataChanged) {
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
        TextField tfNama = new TextField();
        tfNama.setPromptText("Nama lengkap tamu");
        TextField tfKtp = new TextField();
        tfKtp.setPromptText("Minimal 8 karakter");
        TextField tfEmail = new TextField();
        tfEmail.setPromptText("nama@email.com");

        ComboBox<String> cbMember = new ComboBox<>(
                FXCollections.observableArrayList(Tamu.MEMBER_REGULER, Tamu.MEMBER_MEMBER, Tamu.MEMBER_VIP));
        cbMember.setValue(Tamu.MEMBER_REGULER);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.addRow(0, new Label("Nama Lengkap"), tfNama, new Label("Nomor KTP"), tfKtp);
        grid.addRow(1, new Label("Email"), tfEmail, new Label("Keanggotaan"), cbMember);

        Button btnDaftar = new Button("Daftar Tamu Baru");
        btnDaftar.setOnAction(e -> {
            try {
                Tamu baru = service.daftarTamu(tfNama.getText(), tfKtp.getText(), tfEmail.getText(), cbMember.getValue());
                tfNama.clear();
                tfKtp.clear();
                tfEmail.clear();
                refresh();
                onDataChanged.run();
                HotelApp.tampilkanInfo("Tamu " + baru.getNama() + " (" + baru.getIdTamu() + ") terdaftar.");
            } catch (HotelException ex) {
                HotelApp.tampilkanError(ex.getMessage());
            }
        });

        Button btnUbahMember = new Button("Ubah Keanggotaan Terpilih");
        btnUbahMember.setOnAction(e -> {
            Tamu terpilih = tabel.getSelectionModel().getSelectedItem();
            if (terpilih == null) {
                HotelApp.tampilkanError("Pilih tamu pada tabel terlebih dahulu.");
                return;
            }
            try {
                service.ubahTipeMember(terpilih.getIdTamu(), cbMember.getValue());
                refresh();
                onDataChanged.run();
                HotelApp.tampilkanInfo("Keanggotaan " + terpilih.getNama() + " diubah ke " + cbMember.getValue() + ".");
            } catch (HotelException ex) {
                HotelApp.tampilkanError(ex.getMessage());
            }
        });

        Button btnHapus = new Button("Hapus Tamu Terpilih");
        btnHapus.setOnAction(e -> {
            Tamu terpilih = tabel.getSelectionModel().getSelectedItem();
            if (terpilih == null) {
                HotelApp.tampilkanError("Pilih tamu pada tabel terlebih dahulu.");
                return;
            }
            try {
                service.hapusTamu(terpilih.getIdTamu());
                refresh();
                onDataChanged.run();
                HotelApp.tampilkanInfo("Tamu " + terpilih.getNama() + " berhasil dihapus.");
            } catch (HotelException ex) {
                HotelApp.tampilkanError(ex.getMessage());
            }
        });

        HBox tombol = new HBox(10, btnDaftar, btnUbahMember, btnHapus);
        tombol.setAlignment(Pos.CENTER_LEFT);

        VBox box = new VBox(10, grid, tombol);
        box.setPadding(new Insets(12));
        box.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D1D5DB; -fx-border-radius: 6; -fx-background-radius: 6;");
        return box;
    }

    private void siapkanTabel() {
        TableColumn<Tamu, String> cId = new TableColumn<>("ID");
        cId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getIdTamu()));
        TableColumn<Tamu, String> cNama = new TableColumn<>("Nama Tamu");
        cNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNama()));
        TableColumn<Tamu, String> cKtp = new TableColumn<>("Nomor KTP");
        cKtp.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNomorKtp()));
        TableColumn<Tamu, String> cEmail = new TableColumn<>("Email");
        cEmail.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmail()));
        TableColumn<Tamu, String> cMember = new TableColumn<>("Keanggotaan");
        cMember.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipeMember()));
        TableColumn<Tamu, String> cDiskon = new TableColumn<>("Diskon");
        cDiskon.setCellValueFactory(d -> new SimpleStringProperty(
                Math.round(d.getValue().getDiskonMember() * 100) + "%"));

        tabel.getColumns().addAll(List.of(cId, cNama, cKtp, cEmail, cMember, cDiskon));
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    public final void refresh() {
        tabel.setItems(FXCollections.observableArrayList(service.ambilSemuaTamu()));
        tabel.refresh();
    }
}
