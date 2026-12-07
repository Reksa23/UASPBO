package com.hotelreservation.view;

import com.hotelreservation.exception.KamarTidakTersediaException;
import com.hotelreservation.exception.ValidasiInputException;
import com.hotelreservation.model.Tamu;
import com.hotelreservation.model.TipeMember;
import com.hotelreservation.service.HotelService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Layar 3 (Direktori Tamu): tabel full-height dengan avatar inisial tamu,
 * pill filter keanggotaan, tombol upgrade VIP, dan modal registrasi tamu baru.
 */
public final class TamuPanel extends VBox {

    private final HotelService service;
    private final Runnable onDataChanged;

    private final TextField tfCari = new TextField();
    private final TableView<Tamu> tabelTamu = new TableView<>();

    private TipeMember filterTierAktif = null;
    private List<Button> filterPills;

    public TamuPanel(HotelService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;
        getStyleClass().add("page-container");
        setSpacing(16);

        HBox topBar = buatTopBar();
        VBox kartuTabel = buatKartuTabel();
        VBox.setVgrow(kartuTabel, Priority.ALWAYS);

        getChildren().addAll(topBar, kartuTabel);
        refresh();
    }

    private HBox buatTopBar() {
        Button pillSemua = UiHelper.buatFilterPill("Semua", true, () -> pilihTier(null));
        Button pillVip = UiHelper.buatFilterPill("★ VIP", false, () -> pilihTier(TipeMember.VIP));
        Button pillMember = UiHelper.buatFilterPill("Member", false, () -> pilihTier(TipeMember.MEMBER));
        Button pillReguler = UiHelper.buatFilterPill("Reguler", false, () -> pilihTier(TipeMember.REGULER));
        this.filterPills = List.of(pillSemua, pillVip, pillMember, pillReguler);

        pillSemua.setOnAction(e -> { pilihTier(null); UiHelper.aktifkanPill(filterPills, pillSemua); });
        pillVip.setOnAction(e -> { pilihTier(TipeMember.VIP); UiHelper.aktifkanPill(filterPills, pillVip); });
        pillMember.setOnAction(e -> { pilihTier(TipeMember.MEMBER); UiHelper.aktifkanPill(filterPills, pillMember); });
        pillReguler.setOnAction(e -> { pilihTier(TipeMember.REGULER); UiHelper.aktifkanPill(filterPills, pillReguler); });

        HBox filterGroup = new HBox(4, pillSemua, pillVip, pillMember, pillReguler);
        filterGroup.getStyleClass().add("filter-bar");

        tfCari.setPromptText("Cari ID, nama, KTP, atau email...");
        tfCari.setPrefWidth(240);
        tfCari.textProperty().addListener((obs, lama, baru) -> muatTabel());

        Button btnVip = UiHelper.buatTombol("Upgrade VIP", "btn-gold", IconFactory.CROWN, this::aksiUpgradeVip);
        Button btnHapus = UiHelper.buatTombol("Hapus", "btn-danger-soft", this::aksiHapusTamu);
        Button btnDaftar = UiHelper.buatTombol("Registrasi Tamu", "btn-accent", IconFactory.PLUS, this::bukaModalDaftarTamu);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bar = new HBox(10, filterGroup, tfCari, spacer, btnVip, btnHapus, btnDaftar);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("bento-card");
        bar.setStyle("-fx-padding: 12 16 12 16;");
        return bar;
    }

    private VBox buatKartuTabel() {
        TableColumn<Tamu, String> kolProfil = new TableColumn<>("Profil Tamu");
        kolProfil.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNama()));
        kolProfil.setPrefWidth(265);
        kolProfil.setCellFactory(col -> new TableCell<Tamu, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Tamu tamu = (getTableView() != null
                            && getIndex() >= 0
                            && getIndex() < getTableView().getItems().size())
                            ? getTableView().getItems().get(getIndex())
                            : null;
                    if (tamu == null) {
                        setGraphic(null);
                        return;
                    }
                    Label lblNama = new Label(tamu.getNama());
                    lblNama.getStyleClass().add("guest-name");
                    Label lblId = new Label(tamu.getIdTamu());
                    lblId.getStyleClass().add("guest-id");

                    VBox textBox = new VBox(2, lblNama, lblId);
                    textBox.setAlignment(Pos.CENTER_LEFT);

                    HBox avatar = UiHelper.buatAvatar(tamu.getNama(), tamu.getTipeMember());
                    avatar.setAlignment(Pos.CENTER);

                    HBox row = new HBox(10, avatar, textBox);
                    row.setAlignment(Pos.CENTER_LEFT);
                    setGraphic(row);
                    setText(null);
                    setAlignment(Pos.CENTER_LEFT);
                }
            }
        });

        tabelTamu.getColumns().add(kolProfil);
        tabelTamu.getColumns().add(UiHelper.<Tamu>kolom("Nomor KTP / Identitas", Tamu::getNomorKtp, 165));
        tabelTamu.getColumns().add(UiHelper.<Tamu>kolom("Email", Tamu::getEmail, 200));
        tabelTamu.getColumns().add(UiHelper.<Tamu>kolom("No. Telepon", Tamu::getNomorTelepon, 125));
        tabelTamu.getColumns().add(UiHelper.<Tamu>kolomBadge(
                "Keanggotaan",
                t -> t.getTipeMember().getLabelBadge(),
                t -> UiHelper.styleTipeMember(t.getTipeMember()),
                135));
        tabelTamu.getColumns().add(UiHelper.<Tamu>kolom(
                "Diskon", t -> String.format("%.0f%%", t.getDiskonMember() * 100), 80));

        UiHelper.konfigurasiTabel(tabelTamu, "Tidak ada data tamu yang cocok dengan filter.");
        VBox.setVgrow(tabelTamu, Priority.ALWAYS);

        return UiHelper.kartu(12, tabelTamu);
    }

    private void pilihTier(TipeMember tier) {
        this.filterTierAktif = tier;
        muatTabel();
    }

    private void bukaModalDaftarTamu() {
        TextField tfNama = new TextField();
        tfNama.setPromptText("Contoh: Reksa Mustofa");
        TextField tfKtp = new TextField();
        tfKtp.setPromptText("Minimal 8 karakter (NIK/Paspor)");
        TextField tfEmail = new TextField();
        tfEmail.setPromptText("nama@email.com");
        TextField tfTelepon = new TextField();
        tfTelepon.setPromptText("0812xxxxxxxx");

        ComboBox<TipeMember> cbTier = new ComboBox<>(FXCollections.observableArrayList(TipeMember.values()));
        cbTier.getSelectionModel().select(TipeMember.REGULER);
        cbTier.setMaxWidth(Double.MAX_VALUE);

        VBox form = new VBox(
                12,
                new VBox(5, UiHelper.labelField("Nama Lengkap"), tfNama),
                new VBox(5, UiHelper.labelField("Nomor KTP / Identitas"), tfKtp),
                new VBox(5, UiHelper.labelField("Email"), tfEmail),
                new VBox(5, UiHelper.labelField("Nomor Telepon"), tfTelepon),
                new VBox(5, UiHelper.labelField("Tipe Keanggotaan"), cbTier)
        );

        Button btnBatal = UiHelper.buatTombol("Batal", "btn-outline", UiHelper::tutupModal);
        Button btnSimpan = UiHelper.buatTombol("Daftarkan Tamu", "btn-accent", () -> {
            try {
                Tamu baru = service.daftarTamu(
                        tfNama.getText(),
                        tfKtp.getText(),
                        tfEmail.getText(),
                        tfTelepon.getText(),
                        cbTier.getValue());
                UiHelper.tutupModal();
                refresh();
                onDataChanged.run();
                UiHelper.info("Tamu " + baru.getNama() + " (" + baru.getTipeMember().getLabel() + ") berhasil didaftarkan.");
            } catch (ValidasiInputException ex) {
                UiHelper.peringatan(ex.getMessage());
            }
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox aksi = new HBox(10, spacer, btnBatal, btnSimpan);

        UiHelper.bukaModal(
                "Registrasi Tamu Baru",
                "Pilih tier keanggotaan: Reguler (0%), Member (10%), atau VIP (20%).",
                new VBox(16, form, aksi),
                460);
    }

    private void aksiUpgradeVip() {
        Tamu terpilih = tabelTamu.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            UiHelper.peringatan("Pilih baris tamu yang ingin di-upgrade ke VIP terlebih dahulu.");
            return;
        }
        if (terpilih.getTipeMember() == TipeMember.VIP) {
            UiHelper.info(terpilih.getNama() + " sudah berstatus VIP (diskon 20%).");
            return;
        }
        try {
            service.ubahTipeMember(terpilih.getIdTamu(), TipeMember.VIP);
            refresh();
            onDataChanged.run();
            UiHelper.info(terpilih.getNama() + " resmi di-upgrade ke ★ VIP (diskon 20%).");
        } catch (ValidasiInputException e) {
            UiHelper.peringatan(e.getMessage());
        }
    }

    private void aksiHapusTamu() {
        Tamu terpilih = tabelTamu.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            UiHelper.peringatan("Pilih baris tamu yang ingin dihapus terlebih dahulu.");
            return;
        }
        UiHelper.konfirmasi(
                "Hapus Data Tamu",
                "Yakin ingin menghapus data tamu " + terpilih.getNama() + " (" + terpilih.getIdTamu() + ")?",
                "Hapus Tamu",
                () -> {
                    try {
                        service.hapusTamu(terpilih.getIdTamu());
                        refresh();
                        onDataChanged.run();
                        UiHelper.info("Data tamu " + terpilih.getNama() + " berhasil dihapus.");
                    } catch (ValidasiInputException e) {
                        UiHelper.peringatan(e.getMessage());
                    } catch (KamarTidakTersediaException e) {
                        UiHelper.error(e.getMessage());
                    }
                });
    }

    private void muatTabel() {
        List<Tamu> hasil = service.cariTamu(tfCari.getText()).stream()
                .filter(t -> filterTierAktif == null || t.getTipeMember() == filterTierAktif)
                .toList();
        tabelTamu.setItems(FXCollections.observableArrayList(hasil));
        tabelTamu.refresh();
    }

    public void refresh() {
        muatTabel();
    }
}
