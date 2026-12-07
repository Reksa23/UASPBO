package com.hotelreservation.view;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Komponen kalender terpadu (Date Range Picker) untuk memilih tanggal Check-In
 * dan Check-Out dalam satu tampilan. Pengguna cukup mengklik dua tanggal dan
 * sistem otomatis mengurutkan tanggal lebih awal sebagai Check-In dan tanggal
 * lebih akhir sebagai Check-Out.
 */
public final class DateRangeCalendar extends VBox {

    private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter FMT_RINGKAS = DateTimeFormatter.ofPattern("dd MMM yyyy", ID_LOCALE);
    private static final DateTimeFormatter FMT_BULAN = DateTimeFormatter.ofPattern("MMMM yyyy", ID_LOCALE);
    private static final String[] HARI_PEKAN = {"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"};

    private YearMonth bulanTampil;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private LocalDate anchorDate;
    private LocalDate hoverDate;
    private boolean menungguTanggalKedua;
    private final Runnable onRangeChanged;

    private final Label lblCheckInVal = new Label();
    private final Label lblCheckOutVal = new Label();
    private final Label lblDurasi = new Label();
    private final Label lblBulan = new Label();
    private final Button btnPrev = new Button("‹");
    private final Button btnNext = new Button("›");
    private final GridPane gridTanggal = new GridPane();
    private final Map<LocalDate, Button> tombolTanggalMap = new HashMap<>();

    public DateRangeCalendar(LocalDate initialCheckIn, LocalDate initialCheckOut, Runnable onRangeChanged) {
        this.onRangeChanged = onRangeChanged;

        LocalDate hariIni = LocalDate.now();
        LocalDate awal = (initialCheckIn == null || initialCheckIn.isBefore(hariIni)) ? hariIni : initialCheckIn;
        LocalDate akhir = (initialCheckOut == null || initialCheckOut.isBefore(hariIni)) ? awal.plusDays(1) : initialCheckOut;
        if (akhir.isBefore(awal)) {
            LocalDate tmp = awal;
            awal = akhir;
            akhir = tmp;
        }
        if (!akhir.isAfter(awal)) {
            akhir = awal.plusDays(1);
        }

        this.checkIn = awal;
        this.checkOut = akhir;
        this.bulanTampil = YearMonth.from(awal);

        getStyleClass().add("cal-box");
        setSpacing(10);

        HBox summaryBar = buatSummaryBar();
        HBox navBar = buatNavBar();
        konfigurasiGridTanggal();

        getChildren().addAll(summaryBar, navBar, gridTanggal);

        renderBulan();
        perbaruiRingkasan();
    }

    private HBox buatSummaryBar() {
        VBox pillIn = buatSummaryPill("CHECK-IN", lblCheckInVal);
        VBox pillOut = buatSummaryPill("CHECK-OUT", lblCheckOutVal);
        HBox.setHgrow(pillIn, Priority.ALWAYS);
        HBox.setHgrow(pillOut, Priority.ALWAYS);

        Label panah = new Label("→");
        panah.getStyleClass().add("card-subtitle");

        lblDurasi.getStyleClass().add("cal-duration-chip");

        HBox bar = new HBox(8, pillIn, panah, pillOut, lblDurasi);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    private VBox buatSummaryPill(String judul, Label valueLabel) {
        Label lblJudul = new Label(judul);
        lblJudul.getStyleClass().add("cal-summary-label");
        valueLabel.getStyleClass().add("cal-summary-val");
        VBox pill = new VBox(2, lblJudul, valueLabel);
        pill.getStyleClass().add("cal-summary-pill");
        return pill;
    }

    private HBox buatNavBar() {
        btnPrev.getStyleClass().add("cal-nav-btn");
        btnNext.getStyleClass().add("cal-nav-btn");

        btnPrev.setOnAction(e -> {
            YearMonth target = bulanTampil.minusMonths(1);
            if (!target.isBefore(YearMonth.now())) {
                bulanTampil = target;
                renderBulan();
            }
        });
        btnNext.setOnAction(e -> {
            bulanTampil = bulanTampil.plusMonths(1);
            renderBulan();
        });

        lblBulan.getStyleClass().add("cal-month-label");

        Region spLeft = new Region();
        Region spRight = new Region();
        HBox.setHgrow(spLeft, Priority.ALWAYS);
        HBox.setHgrow(spRight, Priority.ALWAYS);

        HBox nav = new HBox(8, btnPrev, spLeft, lblBulan, spRight, btnNext);
        nav.setAlignment(Pos.CENTER);
        return nav;
    }

    private void konfigurasiGridTanggal() {
        gridTanggal.setHgap(4);
        gridTanggal.setVgap(4);
        gridTanggal.setAlignment(Pos.CENTER);
    }

    private void renderBulan() {
        gridTanggal.getChildren().clear();
        tombolTanggalMap.clear();

        String teksBulan = bulanTampil.format(FMT_BULAN);
        if (!teksBulan.isEmpty()) {
            teksBulan = teksBulan.substring(0, 1).toUpperCase(ID_LOCALE) + teksBulan.substring(1);
        }
        lblBulan.setText(teksBulan);
        btnPrev.setDisable(!bulanTampil.isAfter(YearMonth.now()));

        for (int col = 0; col < 7; col++) {
            Label lblHari = new Label(HARI_PEKAN[col]);
            lblHari.getStyleClass().add("cal-weekday");
            lblHari.setMinWidth(36);
            lblHari.setPrefWidth(36);
            lblHari.setAlignment(Pos.CENTER);
            gridTanggal.add(lblHari, col, 0);
        }

        LocalDate hariIni = LocalDate.now();
        LocalDate tanggalPertama = bulanTampil.atDay(1);
        int offsetMulai = tanggalPertama.getDayOfWeek().getValue() - 1; // Senin = 0 .. Minggu = 6
        int jumlahHari = bulanTampil.lengthOfMonth();

        for (int slot = 0; slot < 42; slot++) {
            int row = 1 + (slot / 7);
            int col = slot % 7;
            int nomorHari = slot - offsetMulai + 1;

            if (nomorHari < 1 || nomorHari > jumlahHari) {
                Region kosong = new Region();
                kosong.setMinSize(36, 30);
                kosong.setPrefSize(36, 30);
                gridTanggal.add(kosong, col, row);
                continue;
            }

            LocalDate tgl = bulanTampil.atDay(nomorHari);
            Button btnHari = new Button(String.valueOf(nomorHari));
            btnHari.setMinSize(36, 30);
            btnHari.setPrefSize(36, 30);
            btnHari.setMaxSize(36, 30);
            btnHari.getStyleClass().add("cal-day");

            if (tgl.isBefore(hariIni)) {
                btnHari.getStyleClass().add("cal-day-disabled");
                btnHari.setDisable(true);
            } else {
                btnHari.setOnAction(e -> pilihTanggal(tgl));
                btnHari.setOnMouseEntered(e -> {
                    if (menungguTanggalKedua) {
                        hoverDate = tgl;
                        perbaruiGayaTombol();
                    }
                });
                btnHari.setOnMouseExited(e -> {
                    if (menungguTanggalKedua && tgl.equals(hoverDate)) {
                        hoverDate = null;
                        perbaruiGayaTombol();
                    }
                });
            }

            tombolTanggalMap.put(tgl, btnHari);
            gridTanggal.add(btnHari, col, row);
        }

        perbaruiGayaTombol();
    }

    /**
     * Memilih tanggal pada kalender. Klik pertama menentukan anchor sementara,
     * dan klik kedua otomatis menempatkan tanggal lebih awal sebagai Check-In
     * dan tanggal lebih akhir sebagai Check-Out.
     */
    public void pilihTanggal(LocalDate tanggal) {
        if (tanggal == null || tanggal.isBefore(LocalDate.now())) {
            return;
        }
        if (!menungguTanggalKedua) {
            this.anchorDate = tanggal;
            this.checkIn = tanggal;
            this.checkOut = null;
            this.hoverDate = null;
            this.menungguTanggalKedua = true;
        } else if (tanggal.equals(anchorDate)) {
            return;
        } else {
            this.checkIn = tanggal.isBefore(anchorDate) ? tanggal : anchorDate;
            this.checkOut = tanggal.isBefore(anchorDate) ? anchorDate : tanggal;
            this.anchorDate = null;
            this.hoverDate = null;
            this.menungguTanggalKedua = false;
        }

        perbaruiGayaTombol();
        perbaruiRingkasan();
        if (onRangeChanged != null) {
            onRangeChanged.run();
        }
    }

    private void perbaruiGayaTombol() {
        LocalDate hariIni = LocalDate.now();
        for (Map.Entry<LocalDate, Button> entry : tombolTanggalMap.entrySet()) {
            LocalDate tgl = entry.getKey();
            Button btn = entry.getValue();
            btn.getStyleClass().removeAll("cal-day-today", "cal-day-edge", "cal-day-in-range", "cal-day-preview");

            if (tgl.equals(hariIni)) {
                btn.getStyleClass().add("cal-day-today");
            }

            if (menungguTanggalKedua && anchorDate != null) {
                if (tgl.equals(anchorDate)) {
                    btn.getStyleClass().add("cal-day-edge");
                } else if (hoverDate != null && !hoverDate.equals(anchorDate)) {
                    LocalDate lo = hoverDate.isBefore(anchorDate) ? hoverDate : anchorDate;
                    LocalDate hi = hoverDate.isBefore(anchorDate) ? anchorDate : hoverDate;
                    if (tgl.equals(hoverDate)) {
                        btn.getStyleClass().add("cal-day-edge");
                    } else if (tgl.isAfter(lo) && tgl.isBefore(hi)) {
                        btn.getStyleClass().add("cal-day-preview");
                    }
                }
            } else if (checkIn != null && checkOut != null) {
                if (tgl.equals(checkIn) || tgl.equals(checkOut)) {
                    btn.getStyleClass().add("cal-day-edge");
                } else if (tgl.isAfter(checkIn) && tgl.isBefore(checkOut)) {
                    btn.getStyleClass().add("cal-day-in-range");
                }
            }
        }
    }

    private void perbaruiRingkasan() {
        if (menungguTanggalKedua && anchorDate != null) {
            lblCheckInVal.setText(anchorDate.format(FMT_RINGKAS));
            lblCheckOutVal.setText("Pilih tgl ke-2");
            lblDurasi.setText("...");
        } else if (checkIn != null && checkOut != null) {
            long malam = ChronoUnit.DAYS.between(checkIn, checkOut);
            lblCheckInVal.setText(checkIn.format(FMT_RINGKAS));
            lblCheckOutVal.setText(checkOut.format(FMT_RINGKAS));
            lblDurasi.setText(malam + " malam");
        } else {
            lblCheckInVal.setText("-");
            lblCheckOutVal.setText("-");
            lblDurasi.setText("0 malam");
        }
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public boolean isRentangLengkap() {
        return !menungguTanggalKedua
                && checkIn != null
                && checkOut != null
                && checkOut.isAfter(checkIn);
    }
}
