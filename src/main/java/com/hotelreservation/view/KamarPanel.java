package com.hotelreservation.view;

import com.hotelreservation.exception.KamarTidakTersediaException;
import com.hotelreservation.exception.ValidasiInputException;
import com.hotelreservation.model.Kamar;
import com.hotelreservation.service.HotelService;

import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Layar 2 (Kamar Hotel): tampilan Airbnb-style Room Listing Cards dengan
 * filter pill, pencarian cepat, dan popup Modal modern untuk tambah kamar.
 */
public final class KamarPanel extends VBox {

    private final HotelService service;
    private final Runnable onDataChanged;

    private final TextField tfCari = new TextField();
    private final Label lblJumlah = new Label();
    private final FlowPane gridKamar = new FlowPane(16, 16);

    private String filterTipeAktif = "Semua";
    private List<Button> filterPills;

    public KamarPanel(HotelService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;
        getStyleClass().add("page-container");
        setSpacing(16);

        HBox topBar = buatBarFilter();
        ScrollPane scrollGrid = new ScrollPane(gridKamar);
        scrollGrid.getStyleClass().add("page-scroll");
        scrollGrid.setFitToWidth(true);
        VBox.setVgrow(scrollGrid, Priority.ALWAYS);

        getChildren().addAll(topBar, scrollGrid);
        refresh();
    }

    private HBox buatBarFilter() {
        Button pillSemua = UiHelper.buatFilterPill("Semua", true, () -> pilihFilter("Semua"));
        Button pillStandard = UiHelper.buatFilterPill("Standard", false, () -> pilihFilter("Standard"));
        Button pillSuite = UiHelper.buatFilterPill("Suite", false, () -> pilihFilter("Suite"));
        this.filterPills = List.of(pillSemua, pillStandard, pillSuite);
        pillSemua.setOnAction(e -> { pilihFilter("Semua"); UiHelper.aktifkanPill(filterPills, pillSemua); });
        pillStandard.setOnAction(e -> { pilihFilter("Standard"); UiHelper.aktifkanPill(filterPills, pillStandard); });
        pillSuite.setOnAction(e -> { pilihFilter("Suite"); UiHelper.aktifkanPill(filterPills, pillSuite); });

        HBox filterGroup = new HBox(4, pillSemua, pillStandard, pillSuite);
        filterGroup.getStyleClass().add("filter-bar");

        tfCari.setPromptText("Cari nomor kamar atau fasilitas...");
        tfCari.setPrefWidth(260);
        tfCari.textProperty().addListener((obs, lama, baru) -> muatKartuKamar());

        lblJumlah.getStyleClass().add("card-subtitle");

        Button btnTambah = UiHelper.buatTombol("Tambah Kamar", "btn-accent", IconFactory.PLUS, this::bukaModalTambahKamar);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bar = new HBox(12, filterGroup, lblJumlah, spacer, tfCari, btnTambah);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("bento-card");
        bar.setStyle("-fx-padding: 12 16 12 16;");
        return bar;
    }

    private void pilihFilter(String tipe) {
        this.filterTipeAktif = tipe;
        muatKartuKamar();
    }

    private VBox buatListingCard(Kamar kamar) {
        boolean suite = "Suite".equalsIgnoreCase(kamar.getTipeKamar());

        Label badgeTipe = UiHelper.badge(kamar.getTipeKamar(), suite ? "badge-gold" : "badge-green");
        Label lblLantai = new Label("Lantai " + kamar.getLantai());
        lblLantai.getStyleClass().add("listing-meta");
        Label badgeStatus = UiHelper.badge(
                kamar.getStatus().getLabel(), UiHelper.styleStatusKamar(kamar.getStatus()));

        Region spacerTop = new Region();
        HBox.setHgrow(spacerTop, Priority.ALWAYS);
        HBox band = new HBox(8, badgeTipe, lblLantai, spacerTop, badgeStatus);
        band.setAlignment(Pos.CENTER_LEFT);
        band.getStyleClass().add(suite ? "listing-band-suite" : "listing-band-standard");

        Label lblJudul = new Label("Kamar " + kamar.getNomorKamar());
        lblJudul.getStyleClass().add("listing-title");
        Label lblKap = new Label("Kapasitas maksimal " + kamar.getKapasitas() + " tamu");
        lblKap.getStyleClass().add("listing-meta");

        FlowPane chips = new FlowPane(6, 6);
        for (String fas : kamar.getFasilitas()) {
            Label chip = new Label(fas);
            chip.getStyleClass().add("facility-chip");
            chips.getChildren().add(chip);
        }

        Label lblHarga = new Label(UiHelper.rupiah(kamar.hitungHargaPerMalam()));
        lblHarga.getStyleClass().add("price-big");
        Label lblUnit = new Label("/ malam");
        lblUnit.getStyleClass().add("price-unit");
        VBox boxHarga = new VBox(1, lblHarga, lblUnit);

        Button btnHapus = UiHelper.buatTombol("Hapus", "btn-danger-soft", () -> aksiHapusKamar(kamar));
        Region spacerBottom = new Region();
        HBox.setHgrow(spacerBottom, Priority.ALWAYS);
        HBox footer = new HBox(10, boxHarga, spacerBottom, btnHapus);
        footer.setAlignment(Pos.CENTER_LEFT);

        VBox body = new VBox(12, new VBox(2, lblJudul, lblKap), chips, footer);
        body.getStyleClass().add("listing-body");

        VBox card = new VBox(band, body);
        card.getStyleClass().add("listing-card");
        UiHelper.pasangHoverKartu(card);
        return card;
    }

    private void bukaModalTambahKamar() {
        ComboBox<String> cbTipe = new ComboBox<>(FXCollections.observableArrayList("Standard", "Suite"));
        cbTipe.getSelectionModel().selectFirst();
        cbTipe.setMaxWidth(Double.MAX_VALUE);

        TextField tfNomor = new TextField();
        tfNomor.setPromptText("Contoh: 104");
        TextField tfLantai = new TextField();
        tfLantai.setPromptText("Contoh: 1");
        TextField tfKapasitas = new TextField();
        tfKapasitas.setPromptText("1 - 10 orang");
        TextField tfHarga = new TextField();
        tfHarga.setPromptText("Contoh: 500000");
        TextField tfButler = new TextField("0");
        tfButler.setDisable(true);
        CheckBox cbOpsi = new CheckBox("Termasuk sarapan pagi (+Rp75.000/malam)");

        cbTipe.setOnAction(e -> {
            boolean suite = "Suite".equals(cbTipe.getValue());
            tfButler.setDisable(!suite);
            if (!suite) {
                tfButler.setText("0");
            } else if ("0".equals(tfButler.getText().trim())) {
                tfButler.setText("150000");
            }
            cbOpsi.setText(suite
                    ? "Akses VIP Lounge (+Rp200.000/malam)"
                    : "Termasuk sarapan pagi (+Rp75.000/malam)");
        });

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(12);
        for (int i = 0; i < 2; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(50.0);
            grid.getColumnConstraints().add(col);
        }

        grid.add(new VBox(5, UiHelper.labelField("Tipe Kamar"), cbTipe), 0, 0);
        grid.add(new VBox(5, UiHelper.labelField("Nomor Kamar"), tfNomor), 1, 0);
        grid.add(new VBox(5, UiHelper.labelField("Lantai"), tfLantai), 0, 1);
        grid.add(new VBox(5, UiHelper.labelField("Kapasitas Maksimal"), tfKapasitas), 1, 1);
        grid.add(new VBox(5, UiHelper.labelField("Harga Dasar / Malam (Rp)"), tfHarga), 0, 2);
        grid.add(new VBox(5, UiHelper.labelField("Biaya Butler (Suite)"), tfButler), 1, 2);

        Button btnBatal = UiHelper.buatTombol("Batal", "btn-outline", UiHelper::tutupModal);
        Button btnSimpan = UiHelper.buatTombol("Simpan Kamar", "btn-gold", () -> {
            try {
                int lantai = Integer.parseInt(tfLantai.getText().trim());
                int kapasitas = Integer.parseInt(tfKapasitas.getText().trim());
                double harga = Double.parseDouble(tfHarga.getText().trim());
                if ("Suite".equals(cbTipe.getValue())) {
                    double butler = Double.parseDouble(tfButler.getText().trim());
                    service.tambahKamarSuite(tfNomor.getText(), lantai, harga, kapasitas, butler, cbOpsi.isSelected());
                } else {
                    service.tambahKamarStandard(tfNomor.getText(), lantai, harga, kapasitas, cbOpsi.isSelected());
                }
                UiHelper.tutupModal();
                refresh();
                onDataChanged.run();
                UiHelper.info("Kamar baru berhasil ditambahkan ke inventaris hotel.");
            } catch (NumberFormatException ex) {
                UiHelper.peringatan("Lantai, kapasitas, harga dasar, dan biaya butler harus berupa angka valid.");
            } catch (ValidasiInputException ex) {
                UiHelper.peringatan(ex.getMessage());
            } catch (KamarTidakTersediaException ex) {
                UiHelper.error(ex.getMessage());
            }
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox aksi = new HBox(10, spacer, btnBatal, btnSimpan);

        VBox isiModal = new VBox(14, grid, cbOpsi, aksi);
        UiHelper.bukaModal(
                "Tambah Kamar Baru",
                "Tarif per malam dihitung otomatis secara polimorfik berdasarkan tipe kamar.",
                isiModal,
                500);
    }

    private void aksiHapusKamar(Kamar kamar) {
        UiHelper.konfirmasi(
                "Hapus Kamar " + kamar.getNomorKamar(),
                "Yakin ingin menghapus Kamar " + kamar.getNomorKamar() + " (" + kamar.getTipeKamar() + ") dari inventaris?",
                "Hapus Kamar",
                () -> {
                    try {
                        service.hapusKamar(kamar.getNomorKamar());
                        refresh();
                        onDataChanged.run();
                        UiHelper.info("Kamar " + kamar.getNomorKamar() + " berhasil dihapus.");
                    } catch (ValidasiInputException e) {
                        UiHelper.peringatan(e.getMessage());
                    } catch (KamarTidakTersediaException e) {
                        UiHelper.error(e.getMessage());
                    }
                });
    }

    private void muatKartuKamar() {
        List<Kamar> daftar = service.cariKamar(tfCari.getText(), filterTipeAktif);
        lblJumlah.setText("Menampilkan " + daftar.size() + " kamar");

        gridKamar.getChildren().clear();
        if (daftar.isEmpty()) {
            Label kosong = new Label("Tidak ada kamar yang cocok dengan filter atau pencarian Anda.");
            kosong.getStyleClass().add("card-subtitle");
            gridKamar.getChildren().add(kosong);
            return;
        }
        for (Kamar kamar : daftar) {
            gridKamar.getChildren().add(buatListingCard(kamar));
        }
        UiHelper.animasiStagger(gridKamar.getChildren(), 40);
    }

    public void refresh() {
        muatKartuKamar();
    }
}
