package com.hotelreservation.view;

import com.hotelreservation.exception.KamarTidakTersediaException;
import com.hotelreservation.exception.ValidasiInputException;
import com.hotelreservation.model.Kamar;
import com.hotelreservation.model.Reservasi;
import com.hotelreservation.model.StatusReservasi;
import com.hotelreservation.model.Tamu;
import com.hotelreservation.service.HotelService;

import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Layar 4 (Reservasi): tabel transaksi full-height dengan pill filter status,
 * tombol aksi Check-In/Check-Out/Batal, serta modal pembuatan reservasi baru.
 */
public final class ReservasiPanel extends VBox {

    private final HotelService service;
    private final Runnable onDataChanged;

    private final TextField tfCari = new TextField();
    private final Label lblJumlah = new Label();
    private final TableView<Reservasi> tabel = new TableView<>();
    private StatusReservasi statusFilterAktif = null;
    private List<Button> filterPills;

    public ReservasiPanel(HotelService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;
        getStyleClass().add("page-container");
        setSpacing(16);

        VBox topBar = buatTopBar();
        VBox kartuTabel = buatKartuTabel();
        VBox.setVgrow(kartuTabel, Priority.ALWAYS);

        getChildren().addAll(topBar, kartuTabel);
        refresh();
    }

    private VBox buatTopBar() {
        List<Button> pills = new ArrayList<>();
        Button pillSemua = UiHelper.buatFilterPill("Semua", true, () -> pilihStatus(null));
        pills.add(pillSemua);

        HBox filterGroup = new HBox(4, pillSemua);
        filterGroup.getStyleClass().add("filter-bar");

        for (StatusReservasi status : StatusReservasi.values()) {
            String labelSingkat = (status == StatusReservasi.MENUNGGU_PEMBAYARAN) ? "Belum Bayar" : status.getLabel();
            Button pill = UiHelper.buatFilterPill(labelSingkat, false, () -> pilihStatus(status));
            pills.add(pill);
            filterGroup.getChildren().add(pill);
        }
        this.filterPills = pills;

        for (int i = 0; i < filterPills.size(); i++) {
            final int idx = i;
            final StatusReservasi target = (i == 0) ? null : StatusReservasi.values()[i - 1];
            filterPills.get(i).setOnAction(e -> {
                pilihStatus(target);
                UiHelper.aktifkanPill(filterPills, filterPills.get(idx));
            });
        }

        tfCari.setPromptText("Cari kode, nama tamu, kamar, atau tipe...");
        tfCari.setPrefWidth(290);
        tfCari.textProperty().addListener((obs, lama, baru) -> muatTabel());

        Region spBaris1 = new Region();
        HBox.setHgrow(spBaris1, Priority.ALWAYS);
        HBox barisFilter = new HBox(12, filterGroup, spBaris1, tfCari);
        barisFilter.setAlignment(Pos.CENTER_LEFT);

        lblJumlah.getStyleClass().add("card-subtitle");

        Button btnCheckIn = UiHelper.buatTombol("Check-In", "btn-emerald", UiHelper.ICON_CHECK, () -> aksiStatus("checkin"));
        Button btnCheckOut = UiHelper.buatTombol("Check-Out", "btn-outline", () -> aksiStatus("checkout"));
        Button btnBatal = UiHelper.buatTombol("Batalkan", "btn-danger-soft", () -> aksiStatus("batal"));
        Button btnBuat = UiHelper.buatTombol("Buat Reservasi", "btn-accent", UiHelper.ICON_PLUS, this::bukaModalBuatReservasi);

        Region spBaris2 = new Region();
        HBox.setHgrow(spBaris2, Priority.ALWAYS);
        HBox barisAksi = new HBox(8, lblJumlah, spBaris2, btnCheckIn, btnCheckOut, btnBatal, btnBuat);
        barisAksi.setAlignment(Pos.CENTER_LEFT);

        VBox bar = new VBox(10, barisFilter, barisAksi);
        bar.getStyleClass().add("bento-card");
        bar.setStyle("-fx-padding: 12 16 12 16;");
        return bar;
    }

    private VBox buatKartuTabel() {
        tabel.getColumns().add(UiHelper.<Reservasi>kolom("Kode", Reservasi::getKodeReservasi, 85));
        tabel.getColumns().add(UiHelper.<Reservasi>kolom("Nama Tamu", r -> r.getTamu().getNama(), 205));
        tabel.getColumns().add(UiHelper.<Reservasi>kolom(
                "Kamar", r -> "Kamar " + r.getKamar().getNomorKamar() + " — " + r.getKamar().getNamaKamar(), 195));
        tabel.getColumns().add(UiHelper.<Reservasi>kolom("Check-In", r -> UiHelper.tanggal(r.getTanggalCheckIn()), 105));
        tabel.getColumns().add(UiHelper.<Reservasi>kolom("Check-Out", r -> UiHelper.tanggal(r.getTanggalCheckOut()), 105));
        tabel.getColumns().add(UiHelper.<Reservasi>kolom("Durasi", r -> r.hitungJumlahMalam() + " mlm", 75));
        tabel.getColumns().add(UiHelper.<Reservasi>kolom("Total Biaya", r -> UiHelper.rupiah(r.hitungTotalBiaya()), 125));
        tabel.getColumns().add(UiHelper.<Reservasi>kolomBadge(
                "Status", r -> r.getStatus().getLabel(), r -> UiHelper.styleStatusReservasi(r.getStatus()), 160));
        UiHelper.konfigurasiTabel(tabel, "Tidak ada data reservasi yang cocok dengan filter atau pencarian.");
        VBox.setVgrow(tabel, Priority.ALWAYS);

        return UiHelper.kartu(12, tabel);
    }

    private void pilihStatus(StatusReservasi status) {
        this.statusFilterAktif = status;
        muatTabel();
    }

    private void bukaModalBuatReservasi() {
        ComboBox<Tamu> cbTamu = new ComboBox<>(FXCollections.observableArrayList(service.ambilSemuaTamu()));
        cbTamu.setPromptText("Pilih tamu terdaftar");
        cbTamu.setMaxWidth(Double.MAX_VALUE);

        SpinnerValueFactory.IntegerSpinnerValueFactory jumlahFactory =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 1, 1);
        Spinner<Integer> spJumlah = new Spinner<>(jumlahFactory);
        spJumlah.setEditable(false);
        spJumlah.setMaxWidth(Double.MAX_VALUE);
        Label lblJumlahTamu = UiHelper.labelField("Jumlah Tamu");

        ComboBox<Kamar> cbKamar = new ComboBox<>();
        cbKamar.setPromptText("Pilih kamar tersedia");
        cbKamar.setMaxWidth(Double.MAX_VALUE);

        Runnable perbaruiBatasTamu = () -> {
            Kamar kamarTerpilih = cbKamar.getValue();
            if (kamarTerpilih == null) {
                jumlahFactory.setMax(1);
                jumlahFactory.setValue(1);
                spJumlah.setDisable(true);
                lblJumlahTamu.setText("Jumlah Tamu");
                return;
            }
            int maks = Math.max(1, kamarTerpilih.getKapasitas());
            jumlahFactory.setMax(maks);
            if (jumlahFactory.getValue() == null || jumlahFactory.getValue() > maks) {
                jumlahFactory.setValue(maks);
            }
            spJumlah.setDisable(false);
            lblJumlahTamu.setText("Jumlah Tamu (Maks " + maks + " orang)");
        };
        cbKamar.valueProperty().addListener((obs, lama, baru) -> perbaruiBatasTamu.run());

        Label lblInfoKamar = UiHelper.badge("Memeriksa ketersediaan kamar...", "badge-gray");
        lblInfoKamar.setWrapText(true);
        lblInfoKamar.setMaxWidth(Double.MAX_VALUE);

        DatePicker dpCheckIn = new DatePicker(LocalDate.now());
        dpCheckIn.setEditable(false);
        dpCheckIn.setMaxWidth(Double.MAX_VALUE);
        dpCheckIn.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setDisable(empty || item == null || item.isBefore(LocalDate.now()));
            }
        });

        DatePicker dpCheckOut = new DatePicker(LocalDate.now().plusDays(1));
        dpCheckOut.setEditable(false);
        dpCheckOut.setMaxWidth(Double.MAX_VALUE);
        dpCheckOut.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                LocalDate batas = (dpCheckIn.getValue() != null) ? dpCheckIn.getValue() : LocalDate.now();
                setDisable(empty || item == null || !item.isAfter(batas));
            }
        });

        Runnable segarkanKamarTersedia = () -> {
            LocalDate checkIn = dpCheckIn.getValue();
            LocalDate checkOut = dpCheckOut.getValue();
            if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
                cbKamar.getItems().clear();
                lblInfoKamar.setText("Pilih tanggal check-in dan check-out yang valid.");
                lblInfoKamar.getStyleClass().setAll("badge", "badge-amber");
                perbaruiBatasTamu.run();
                return;
            }
            try {
                Kamar sebelumnya = cbKamar.getValue();
                List<Kamar> tersedia = service.cariKamarTersedia(checkIn, checkOut);
                cbKamar.setItems(FXCollections.observableArrayList(tersedia));
                UiHelper.animasiSorot(cbKamar);
                long malam = ChronoUnit.DAYS.between(checkIn, checkOut);
                if (tersedia.isEmpty()) {
                    cbKamar.getSelectionModel().clearSelection();
                    lblInfoKamar.setText("Tidak ada kamar tersedia pada rentang ini");
                    lblInfoKamar.getStyleClass().setAll("badge", "badge-red");
                } else {
                    if (sebelumnya != null && tersedia.contains(sebelumnya)) {
                        cbKamar.setValue(sebelumnya);
                    } else {
                        cbKamar.getSelectionModel().selectFirst();
                    }
                    lblInfoKamar.setText("✓ " + tersedia.size() + " kamar tersedia (" + malam + " malam)");
                    lblInfoKamar.getStyleClass().setAll("badge", "badge-green");
                }
                perbaruiBatasTamu.run();
            } catch (ValidasiInputException ex) {
                UiHelper.peringatan(ex.getMessage());
            }
        };

        dpCheckIn.valueProperty().addListener((obs, lama, baru) -> {
            if (baru != null && (dpCheckOut.getValue() == null || !dpCheckOut.getValue().isAfter(baru))) {
                dpCheckOut.setValue(baru.plusDays(1));
            }
            segarkanKamarTersedia.run();
        });
        dpCheckOut.valueProperty().addListener((obs, lama, baru) -> segarkanKamarTersedia.run());

        segarkanKamarTersedia.run();
        perbaruiBatasTamu.run();

        VBox boxCheckIn = new VBox(5, UiHelper.labelField("Tanggal Check-In"), dpCheckIn);
        VBox boxCheckOut = new VBox(5, UiHelper.labelField("Tanggal Check-Out"), dpCheckOut);
        HBox.setHgrow(boxCheckIn, Priority.ALWAYS);
        HBox.setHgrow(boxCheckOut, Priority.ALWAYS);
        HBox barisTanggal = new HBox(12, boxCheckIn, boxCheckOut);

        VBox layoutForm = new VBox(
                12,
                new VBox(5, UiHelper.labelField("Tamu"), cbTamu),
                barisTanggal,
                new VBox(5, UiHelper.labelField("Status Ketersediaan"), lblInfoKamar),
                new VBox(5, UiHelper.labelField("Pilihan Kamar"), cbKamar),
                new VBox(5, lblJumlahTamu, spJumlah)
        );

        Button btnBatal = UiHelper.buatTombol("Batal", "btn-outline", UiHelper::tutupModal);
        Button btnSimpan = UiHelper.buatTombol("Simpan Reservasi", "btn-gold", () -> {
            LocalDate checkIn = dpCheckIn.getValue();
            LocalDate checkOut = dpCheckOut.getValue();
            if (checkIn == null || checkOut == null) {
                UiHelper.peringatan("Tanggal check-in dan check-out wajib dipilih.");
                return;
            }
            Tamu tamu = cbTamu.getValue();
            Kamar kamar = cbKamar.getValue();
            if (tamu == null || kamar == null) {
                UiHelper.peringatan("Pilih tamu dan kamar terlebih dahulu.");
                return;
            }
            try {
                Reservasi r = service.buatReservasi(
                        tamu.getIdTamu(),
                        kamar.getNomorKamar(),
                        checkIn,
                        checkOut,
                        spJumlah.getValue());
                UiHelper.tutupModal();
                refresh();
                onDataChanged.run();
                UiHelper.info("Reservasi " + r.getKodeReservasi() + " dibuat (Total "
                        + UiHelper.rupiah(r.hitungTotalBiaya()) + ").");
            } catch (ValidasiInputException ex) {
                UiHelper.peringatan(ex.getMessage());
            } catch (KamarTidakTersediaException ex) {
                UiHelper.error(ex.getMessage());
            }
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox aksi = new HBox(10, spacer, btnBatal, btnSimpan);

        VBox isiModal = new VBox(16, layoutForm, aksi);
        UiHelper.bukaModal(
                "Buat Reservasi Baru",
                "Pilih tamu, tanggal menginap, dan kamar tersedia.",
                isiModal,
                520);
    }

    private void aksiStatus(String aksi) {
        Reservasi terpilih = tabel.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            UiHelper.peringatan("Pilih baris reservasi pada tabel terlebih dahulu.");
            return;
        }
        if ("batal".equals(aksi)) {
            UiHelper.konfirmasi(
                    "Batalkan Reservasi",
                    "Yakin ingin membatalkan reservasi " + terpilih.getKodeReservasi()
                            + " atas nama " + terpilih.getTamu().getNama() + "?",
                    "Batalkan Reservasi",
                    () -> jalankanAksiStatus(terpilih, aksi));
            return;
        }
        jalankanAksiStatus(terpilih, aksi);
    }

    private void jalankanAksiStatus(Reservasi terpilih, String aksi) {
        try {
            switch (aksi) {
                case "checkin" -> {
                    service.lakukanCheckIn(terpilih.getKodeReservasi());
                    UiHelper.info("Check-In berhasil untuk " + terpilih.getKodeReservasi() + ".");
                }
                case "checkout" -> {
                    service.lakukanCheckOut(terpilih.getKodeReservasi());
                    UiHelper.info("Check-Out selesai. Kamar " + terpilih.getKamar().getNomorKamar() + " kini diperbarui.");
                }
                default -> {
                    service.batalkanReservasi(terpilih.getKodeReservasi());
                    UiHelper.info("Reservasi " + terpilih.getKodeReservasi() + " telah dibatalkan.");
                }
            }
            refresh();
            onDataChanged.run();
        } catch (ValidasiInputException e) {
            UiHelper.peringatan(e.getMessage());
        } catch (KamarTidakTersediaException e) {
            UiHelper.error(e.getMessage());
        }
    }

    private void muatTabel() {
        List<Reservasi> hasil = service.cariReservasi(tfCari.getText(), statusFilterAktif);
        lblJumlah.setText("Menampilkan " + hasil.size() + " reservasi");
        tabel.setItems(FXCollections.observableArrayList(hasil));
        tabel.refresh();
    }

    public void refresh() {
        muatTabel();
    }
}
