package com.hotelreservation.view;

import com.hotelreservation.exception.KamarTidakTersediaException;
import com.hotelreservation.exception.ValidasiInputException;
import com.hotelreservation.model.Kamar;
import com.hotelreservation.model.KamarKustom;
import com.hotelreservation.model.KamarStandard;
import com.hotelreservation.model.KamarSuite;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Layar 2 (Kamar Hotel): tampilan Airbnb-style Room Listing Cards dengan
 * filter pill dinamis per tipe kamar, pencarian cepat, dan popup Modal
 * fleksibel untuk mengatur nama, tipe kustom, serta fasilitas kamar.
 */
public final class KamarPanel extends VBox {

    private static final List<String> PRESET_FASILITAS = List.of(
            "AC", "Wi-Fi", "Smart TV", "Balkon", "Jacuzzi",
            "Mini Bar", "Bathtub", "Coffee Maker", "Ruang Tamu", "Dapur Mini"
    );

    private final HotelService service;
    private final Runnable onDataChanged;

    private final TextField tfCari = new TextField();
    private final Label lblJumlah = new Label();
    private final FlowPane gridKamar = new FlowPane(16, 16);
    private final HBox filterGroup = new HBox(4);

    private String filterTipeAktif = "Semua";
    private List<Button> filterPills = new ArrayList<>();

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
        filterGroup.getStyleClass().add("filter-bar");
        perbaruiFilterTipe();

        tfCari.setPromptText("Cari nomor, nama, tipe, atau fasilitas...");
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

    private void perbaruiFilterTipe() {
        List<String> tipeDaftar = new ArrayList<>();
        tipeDaftar.add("Semua");
        tipeDaftar.addAll(service.ambilDaftarTipeKamar());

        boolean masihAda = tipeDaftar.stream().anyMatch(t -> t.equalsIgnoreCase(filterTipeAktif));
        if (!masihAda) {
            filterTipeAktif = "Semua";
        }

        filterGroup.getChildren().clear();
        filterPills.clear();

        for (String tipe : tipeDaftar) {
            boolean aktif = tipe.equalsIgnoreCase(filterTipeAktif);
            Button pill = UiHelper.buatFilterPill(tipe, aktif, () -> {
                pilihFilter(tipe);
                UiHelper.aktifkanPill(filterPills, findPillByText(tipe));
            });
            filterPills.add(pill);
            filterGroup.getChildren().add(pill);
        }
    }

    private Button findPillByText(String teks) {
        for (Button btn : filterPills) {
            if (teks.equalsIgnoreCase(btn.getText())) {
                return btn;
            }
        }
        return null;
    }

    private void pilihFilter(String tipe) {
        this.filterTipeAktif = tipe;
        muatKartuKamar();
    }

    private VBox buatListingCard(Kamar kamar) {
        String tipe = kamar.getTipeKamar();
        boolean suite = "Suite".equalsIgnoreCase(tipe);
        boolean standard = "Standard".equalsIgnoreCase(tipe);

        String badgeTipeStyle = suite ? "badge-gold" : (standard ? "badge-green" : "badge-blue");
        String bandStyle = suite ? "listing-band-suite" : (standard ? "listing-band-standard" : "listing-band-custom");

        Label badgeTipe = UiHelper.badge(tipe, badgeTipeStyle);
        Label lblLantai = new Label("Lantai " + kamar.getLantai());
        lblLantai.getStyleClass().add("listing-meta");
        Label badgeStatus = UiHelper.badge(
                kamar.getStatus().getLabel(), UiHelper.styleStatusKamar(kamar.getStatus()));

        Region spacerTop = new Region();
        HBox.setHgrow(spacerTop, Priority.ALWAYS);
        HBox band = new HBox(8, badgeTipe, lblLantai, spacerTop, badgeStatus);
        band.setAlignment(Pos.CENTER_LEFT);
        band.getStyleClass().add(bandStyle);

        Label lblJudul = new Label(kamar.getNamaKamar());
        lblJudul.getStyleClass().add("listing-title");
        lblJudul.setWrapText(true);
        Label lblKap = new Label("Kamar " + kamar.getNomorKamar() + "  •  Maks " + kamar.getKapasitas() + " tamu");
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
        ComboBox<String> cbTipe = new ComboBox<>(FXCollections.observableArrayList(
                "Standard", "Suite", "Deluxe", "Executive", "Family", "Penthouse"));
        cbTipe.setEditable(true);
        cbTipe.setValue("Standard");
        cbTipe.getEditor().setText("Standard");
        cbTipe.setMaxWidth(Double.MAX_VALUE);

        TextField tfNama = new TextField();
        tfNama.setPromptText("Contoh: Ocean View Deluxe / Nusantara Suite");
        TextField tfNomor = new TextField();
        tfNomor.setPromptText("Contoh: 301");
        TextField tfLantai = new TextField();
        tfLantai.setPromptText("Contoh: 3");
        TextField tfKapasitas = new TextField();
        tfKapasitas.setPromptText("1 - 10 orang");
        TextField tfHarga = new TextField();
        tfHarga.setPromptText("Contoh: 650000");

        Label lblBiayaTambahan = UiHelper.labelField("Biaya Butler / Tambahan (Rp)");
        TextField tfBiayaTambahan = new TextField("0");
        tfBiayaTambahan.setDisable(true);

        CheckBox cbOpsi = new CheckBox("Termasuk sarapan pagi (+Rp75.000/malam)");
        HBox boxOpsi = new HBox(cbOpsi);
        boxOpsi.setAlignment(Pos.CENTER_LEFT);
        boxOpsi.getStyleClass().add("modal-perk-box");

        Label lblEstimasiHarga = new Label("—");
        lblEstimasiHarga.getStyleClass().add("modal-price-val");

        Runnable perbaruiEstimasi = () -> {
            String tipe = cbTipe.getEditor().getText() == null ? "" : cbTipe.getEditor().getText().trim();
            try {
                double harga = Double.parseDouble(tfHarga.getText().trim());
                double tambahan = tfBiayaTambahan.isDisabled() || tfBiayaTambahan.getText().isBlank()
                        ? 0.0
                        : Double.parseDouble(tfBiayaTambahan.getText().trim());
                double est = service.estimasiHargaPerMalam(tipe, harga, tambahan, cbOpsi.isSelected());
                lblEstimasiHarga.setText(est > 0 ? UiHelper.rupiah(est) : "—");
            } catch (NumberFormatException ex) {
                lblEstimasiHarga.setText("—");
            }
        };

        List<String> fasilitasDipilih = new ArrayList<>(KamarStandard.fasilitasDefault());
        boolean[] dieditManual = {false};
        Label lblJumlahFas = UiHelper.badge("4 dipilih", "badge-gold");
        FlowPane paneChips = new FlowPane(6, 6);
        List<Button> tombolPreset = new ArrayList<>();

        Runnable[] segarkanFasilitasRef = new Runnable[1];
        segarkanFasilitasRef[0] = () -> {
            lblJumlahFas.setText(fasilitasDipilih.size() + " dipilih");
            paneChips.getChildren().clear();
            if (fasilitasDipilih.isEmpty()) {
                Label kosong = new Label("Belum ada fasilitas dipilih (minimal 1).");
                kosong.getStyleClass().add("card-subtitle");
                kosong.setStyle("-fx-font-style: italic;");
                paneChips.getChildren().add(kosong);
            } else {
                for (String fas : fasilitasDipilih) {
                    Label lblText = new Label(fas);
                    lblText.setStyle("-fx-font-size: 11px; -fx-font-weight: 600; -fx-text-fill: #374151;");
                    Button btnX = new Button("×");
                    btnX.getStyleClass().add("facility-chip-remove");
                    btnX.setOnAction(e -> {
                        dieditManual[0] = true;
                        fasilitasDipilih.remove(fas);
                        segarkanFasilitasRef[0].run();
                    });
                    HBox chip = new HBox(4, lblText, btnX);
                    chip.setAlignment(Pos.CENTER_LEFT);
                    chip.getStyleClass().add("facility-chip-removable");
                    paneChips.getChildren().add(chip);
                }
            }

            for (Button btnPreset : tombolPreset) {
                String presetNama = (String) btnPreset.getUserData();
                boolean terpilih = fasilitasDipilih.stream().anyMatch(f -> f.equalsIgnoreCase(presetNama));
                btnPreset.getStyleClass().remove("facility-preset-active");
                if (terpilih) {
                    btnPreset.setText("✓ " + presetNama);
                    btnPreset.getStyleClass().add("facility-preset-active");
                } else {
                    btnPreset.setText("+ " + presetNama);
                }
            }
        };

        FlowPane presetPane = new FlowPane(6, 6);
        for (String preset : PRESET_FASILITAS) {
            Button btnPreset = new Button("+ " + preset);
            btnPreset.setUserData(preset);
            btnPreset.getStyleClass().add("facility-preset-btn");
            btnPreset.setOnAction(e -> {
                String cocok = fasilitasDipilih.stream()
                        .filter(f -> f.equalsIgnoreCase(preset))
                        .findFirst()
                        .orElse(null);
                if (cocok != null) {
                    fasilitasDipilih.remove(cocok);
                } else {
                    fasilitasDipilih.add(preset);
                }
                dieditManual[0] = true;
                segarkanFasilitasRef[0].run();
            });
            tombolPreset.add(btnPreset);
            presetPane.getChildren().add(btnPreset);
        }
        segarkanFasilitasRef[0].run();

        TextField tfFasilitasBaru = new TextField();
        tfFasilitasBaru.setPromptText("Ketik fasilitas kustom (mis. View Pantai, Bathtub)...");
        HBox.setHgrow(tfFasilitasBaru, Priority.ALWAYS);

        Runnable submitFasilitasInput = () -> {
            String teks = tfFasilitasBaru.getText();
            if (teks != null && !teks.isBlank()) {
                String rapi = teks.trim();
                boolean sudahAda = fasilitasDipilih.stream().anyMatch(f -> f.equalsIgnoreCase(rapi));
                if (!sudahAda) {
                    fasilitasDipilih.add(rapi);
                    dieditManual[0] = true;
                    segarkanFasilitasRef[0].run();
                } else {
                    UiHelper.peringatan("Fasilitas '" + rapi + "' sudah ada di daftar.");
                }
                tfFasilitasBaru.clear();
            }
        };
        tfFasilitasBaru.setOnAction(e -> submitFasilitasInput.run());
        Button btnTambahFas = UiHelper.buatTombol("Tambah", "btn-outline-sm", submitFasilitasInput);

        Runnable sesuaikanTipe = () -> {
            String tipe = cbTipe.getEditor().getText() == null ? "" : cbTipe.getEditor().getText().trim();
            boolean suite = "Suite".equalsIgnoreCase(tipe);
            boolean standard = "Standard".equalsIgnoreCase(tipe);

            if (standard) {
                lblBiayaTambahan.setText("Biaya Butler (Khusus Suite)");
                tfBiayaTambahan.setDisable(true);
                tfBiayaTambahan.setText("0");
                boxOpsi.setVisible(true);
                boxOpsi.setManaged(true);
                cbOpsi.setText("Termasuk sarapan pagi (+Rp75.000/malam)");
            } else if (suite) {
                lblBiayaTambahan.setText("Biaya Layanan Butler (Rp)");
                tfBiayaTambahan.setDisable(false);
                if ("0".equals(tfBiayaTambahan.getText().trim()) || tfBiayaTambahan.getText().isBlank()) {
                    tfBiayaTambahan.setText("150000");
                }
                boxOpsi.setVisible(true);
                boxOpsi.setManaged(true);
                cbOpsi.setText("Akses VIP Lounge (+Rp200.000/malam)");
            } else {
                lblBiayaTambahan.setText("Biaya Tambahan / Layanan (Rp)");
                tfBiayaTambahan.setDisable(false);
                if (tfBiayaTambahan.getText().isBlank()) {
                    tfBiayaTambahan.setText("0");
                }
                boxOpsi.setVisible(false);
                boxOpsi.setManaged(false);
                cbOpsi.setSelected(false);
            }

            if (!dieditManual[0]) {
                fasilitasDipilih.clear();
                fasilitasDipilih.addAll(defaultFasilitasUntukTipe(tipe));
                segarkanFasilitasRef[0].run();
            }
            perbaruiEstimasi.run();
        };

        cbTipe.setOnAction(e -> sesuaikanTipe.run());
        cbTipe.getEditor().textProperty().addListener((obs, lama, baru) -> sesuaikanTipe.run());
        tfHarga.textProperty().addListener((obs, lama, baru) -> perbaruiEstimasi.run());
        tfBiayaTambahan.textProperty().addListener((obs, lama, baru) -> perbaruiEstimasi.run());
        cbOpsi.setOnAction(e -> perbaruiEstimasi.run());
        sesuaikanTipe.run();

        Button btnResetFas = UiHelper.buatTombol("Reset", "btn-chip-reset", () -> {
            String tipe = cbTipe.getEditor().getText() == null ? "" : cbTipe.getEditor().getText().trim();
            fasilitasDipilih.clear();
            fasilitasDipilih.addAll(defaultFasilitasUntukTipe(tipe));
            dieditManual[0] = false;
            segarkanFasilitasRef[0].run();
        });

        GridPane gridKiri = new GridPane();
        gridKiri.setHgap(12);
        gridKiri.setVgap(10);
        for (int i = 0; i < 2; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(50.0);
            gridKiri.getColumnConstraints().add(col);
        }

        gridKiri.add(new VBox(4, UiHelper.labelField("Tipe Kamar (Pilih / Ketik)"), cbTipe), 0, 0);
        gridKiri.add(new VBox(4, UiHelper.labelField("Nomor Kamar"), tfNomor), 1, 0);
        gridKiri.add(new VBox(4, UiHelper.labelField("Lantai"), tfLantai), 0, 1);
        gridKiri.add(new VBox(4, UiHelper.labelField("Kapasitas Maksimal"), tfKapasitas), 1, 1);
        gridKiri.add(new VBox(4, UiHelper.labelField("Harga Dasar / Malam (Rp)"), tfHarga), 0, 2);
        gridKiri.add(new VBox(4, lblBiayaTambahan, tfBiayaTambahan), 1, 2);

        Label lblJudulKiri = new Label("DETAIL & TARIF KAMAR");
        lblJudulKiri.getStyleClass().add("modal-section-title");

        VBox kolomKiri = new VBox(
                10,
                lblJudulKiri,
                new VBox(4, UiHelper.labelField("Nama Kamar"), tfNama),
                gridKiri,
                boxOpsi
        );
        kolomKiri.getStyleClass().add("modal-section-card");
        kolomKiri.setPrefWidth(395);
        kolomKiri.setMinWidth(385);

        Label lblJudulKanan = new Label("FASILITAS KAMAR");
        lblJudulKanan.getStyleClass().add("modal-section-title");
        Region spHeaderFas = new Region();
        HBox.setHgrow(spHeaderFas, Priority.ALWAYS);
        HBox headerFas = new HBox(8, lblJudulKanan, lblJumlahFas, spHeaderFas, btnResetFas);
        headerFas.setAlignment(Pos.CENTER_LEFT);

        VBox boxTerpilih = new VBox(paneChips);
        boxTerpilih.getStyleClass().add("facility-selected-box");
        boxTerpilih.setMinHeight(86);

        HBox inputFasRow = new HBox(8, tfFasilitasBaru, btnTambahFas);
        inputFasRow.setAlignment(Pos.CENTER_LEFT);

        Label lblSubPreset = new Label("Pilihan cepat (klik untuk tambah / hapus):");
        lblSubPreset.getStyleClass().add("card-subtitle");

        VBox kolomKanan = new VBox(10, headerFas, boxTerpilih, inputFasRow, lblSubPreset, presetPane);
        kolomKanan.getStyleClass().add("modal-section-card");
        HBox.setHgrow(kolomKanan, Priority.ALWAYS);

        HBox layoutDuaKolom = new HBox(16, kolomKiri, kolomKanan);
        layoutDuaKolom.setAlignment(Pos.TOP_LEFT);

        Label lblEstLabel = new Label("ESTIMASI TARIF / MALAM");
        lblEstLabel.getStyleClass().add("modal-price-label");
        VBox boxEstimasi = new VBox(1, lblEstLabel, lblEstimasiHarga);

        Button btnBatal = UiHelper.buatTombol("Batal", "btn-outline", UiHelper::tutupModal);
        Button btnSimpan = UiHelper.buatTombol("Simpan Kamar", "btn-gold", () -> {
            try {
                String tipe = cbTipe.getEditor().getText() == null ? "" : cbTipe.getEditor().getText().trim();
                int lantai = Integer.parseInt(tfLantai.getText().trim());
                int kapasitas = Integer.parseInt(tfKapasitas.getText().trim());
                double harga = Double.parseDouble(tfHarga.getText().trim());
                double biayaTambahan = tfBiayaTambahan.isDisabled()
                        ? 0.0
                        : Double.parseDouble(tfBiayaTambahan.getText().trim());

                Kamar baru = service.tambahKamarFleksibel(
                        tfNomor.getText(),
                        tfNama.getText(),
                        tipe,
                        lantai,
                        harga,
                        kapasitas,
                        biayaTambahan,
                        cbOpsi.isSelected(),
                        fasilitasDipilih);
                UiHelper.tutupModal();
                refresh();
                onDataChanged.run();
                UiHelper.info(baru.getNamaKamar() + " (" + baru.getTipeKamar() + ") berhasil ditambahkan.");
            } catch (NumberFormatException ex) {
                UiHelper.peringatan("Lantai, kapasitas, harga dasar, dan biaya tambahan harus berupa angka valid.");
            } catch (ValidasiInputException ex) {
                UiHelper.peringatan(ex.getMessage());
            } catch (KamarTidakTersediaException ex) {
                UiHelper.error(ex.getMessage());
            }
        });

        Region spacerFooter = new Region();
        HBox.setHgrow(spacerFooter, Priority.ALWAYS);
        HBox footer = new HBox(10, boxEstimasi, spacerFooter, btnBatal, btnSimpan);
        footer.setAlignment(Pos.CENTER_LEFT);

        VBox isiModal = new VBox(14, layoutDuaKolom, footer);
        UiHelper.bukaModal(
                "Tambah Kamar Baru",
                "Atur detail kamar, tipe kustom, serta fasilitas secara fleksibel.",
                isiModal,
                820);
    }

    private List<String> defaultFasilitasUntukTipe(String tipe) {
        String rapi = (tipe == null) ? "" : tipe.trim().toLowerCase(Locale.ROOT);
        if ("standard".equals(rapi)) {
            return KamarStandard.fasilitasDefault();
        }
        if ("suite".equals(rapi)) {
            return KamarSuite.fasilitasDefault();
        }
        return KamarKustom.fasilitasDefault();
    }

    private void aksiHapusKamar(Kamar kamar) {
        UiHelper.konfirmasi(
                "Hapus Kamar " + kamar.getNomorKamar(),
                "Yakin ingin menghapus " + kamar.getNamaKamar() + " (" + kamar.getTipeKamar() + ") dari inventaris?",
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
        perbaruiFilterTipe();
        muatKartuKamar();
    }
}
