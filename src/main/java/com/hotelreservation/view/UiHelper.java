package com.hotelreservation.view;

import com.hotelreservation.model.StatusKamar;
import com.hotelreservation.model.StatusReservasi;
import com.hotelreservation.model.TipeMember;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.util.Duration;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/**
 * Utilitas UI modern: notifikasi Toast meluncur, dialog Modal in-app, avatar inisial tamu,
 * pill filter, badge status, format Rupiah/tanggal, serta mesin animasi smooth.
 */
public final class UiHelper {

    private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd MMM yyyy", ID_LOCALE);
    private static final Interpolator EASE_OUT = Interpolator.SPLINE(0.22, 1.0, 0.36, 1.0);

    public static final String ICON_DASHBOARD =
            "M3 3h7v7H3zM14 3h7v7h-7zM14 14h7v7h-7zM3 14h7v7H3z";
    public static final String ICON_KAMAR =
            "M2 4v16M2 8h18a2 2 0 0 1 2 2v10M2 17h20M6 8v9";
    public static final String ICON_TAMU =
            "M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2M9 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8zM22 21v-2a4 4 0 0 0-3-3.87M16 3.13a4 4 0 0 1 0 7.75";
    public static final String ICON_RESERVASI =
            "M8 2v4M16 2v4M3 10h18M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z";
    public static final String ICON_PEMBAYARAN =
            "M3 5h18a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H3a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2zM1 10h22";
    public static final String ICON_REFRESH =
            "M21 12a9 9 0 0 0-9-9 9.75 9.75 0 0 0-6.74 2.74L3 8M3 3v5h5M3 12a9 9 0 0 0 9 9 9.75 9.75 0 0 0 6.74-2.74L21 16M16 16h5v5";
    public static final String ICON_CHECK_CIRCLE =
            "M22 11.08V12a10 10 0 1 1-5.93-9.14M22 4 12 14.01l-3-3";
    public static final String ICON_TRENDING_UP =
            "M22 7 13.5 15.5 8.5 10.5 2 17M16 7h6v6";
    public static final String ICON_WALLET =
            "M19 7V4a1 1 0 0 0-1-1H5a2 2 0 0 0 0 4h15a1 1 0 0 1 1 1v4h-3a2 2 0 0 0 0 4h3a1 1 0 0 0 1-1v-2a1 1 0 0 0-1-1M3 5v14a2 2 0 0 0 2 2h15a1 1 0 0 0 1-1v-4";
    public static final String ICON_CROWN =
            "M11.562 3.266a.5.5 0 0 1 .876 0L15.39 8.87a1 1 0 0 0 1.516.294L21.183 5.5a.5.5 0 0 1 .798.519l-2.834 10.246a1 1 0 0 1-.956.734H5.81a1 1 0 0 1-.957-.734L2.02 6.02a.5.5 0 0 1 .798-.519l4.276 3.664a1 1 0 0 0 1.516-.294zM5 21h14";
    public static final String ICON_PLUS =
            "M12 5v14M5 12h14";
    public static final String ICON_CHECK =
            "M20 6 9 17l-5-5";
    public static final String ICON_PRINTER =
            "M6 9V2h12v7M6 18H4a2 2 0 0 1-2-2v-5a2 2 0 0 1 2-2h16a2 2 0 0 1 2 2v5a2 2 0 0 1-2 2h-2M6 14h12v8H6z";
    public static final String ICON_DOWNLOAD =
            "M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4M7 10l5 5 5-5M12 15V3";

    private static StackPane modalHost;
    private static VBox toastHost;

    private UiHelper() {
    }

    /**
     * Dipanggil sekali saat startup oleh HotelApp untuk mengaktifkan Modal & Toast in-app.
     */
    public static void initOverlay(StackPane modalContainer, VBox toastContainer) {
        modalHost = modalContainer;
        toastHost = toastContainer;
    }

    // ================= TOAST NOTIFICATION =================

    public static void info(String pesan) {
        tampilkanToast("Berhasil", pesan, "toast-success");
    }

    public static void peringatan(String pesan) {
        tampilkanToast("Periksa Input", pesan, "toast-warning");
    }

    public static void error(String pesan) {
        tampilkanToast("Tidak Dapat Diproses", pesan, "toast-error");
    }

    public static void infoDenganAksi(
            String judul,
            String pesan,
            String labelAksi1,
            Runnable aksi1,
            String labelAksi2,
            Runnable aksi2) {
        if (toastHost == null) {
            return;
        }
        Label lblJudul = new Label(judul);
        lblJudul.getStyleClass().add("toast-title");

        Button btnTutup = new Button("✕");
        btnTutup.getStyleClass().add("toast-close-btn");

        Region spHeader = new Region();
        HBox.setHgrow(spHeader, Priority.ALWAYS);
        HBox header = new HBox(8, lblJudul, spHeader, btnTutup);
        header.setAlignment(Pos.CENTER_LEFT);

        Label lblPesan = new Label(pesan);
        lblPesan.getStyleClass().add("toast-msg");
        lblPesan.setWrapText(true);

        Button btnAksi1 = new Button(labelAksi1);
        btnAksi1.getStyleClass().add("btn-gold-xs");
        Button btnAksi2 = new Button(labelAksi2);
        btnAksi2.getStyleClass().add("btn-outline-xs");

        HBox barisAksi = new HBox(8, btnAksi1, btnAksi2);
        barisAksi.setAlignment(Pos.CENTER_LEFT);
        barisAksi.setStyle("-fx-padding: 6 0 0 0;");

        VBox toast = new VBox(4, header, lblPesan, barisAksi);
        toast.getStyleClass().addAll("toast-card", "toast-success");

        PauseTransition autoTutup = new PauseTransition(Duration.seconds(8.5));
        btnTutup.setOnAction(e -> {
            e.consume();
            autoTutup.stop();
            tutupToast(toast);
        });
        btnAksi1.setOnAction(e -> {
            e.consume();
            autoTutup.stop();
            tutupToast(toast);
            if (aksi1 != null) {
                aksi1.run();
            }
        });
        btnAksi2.setOnAction(e -> {
            e.consume();
            autoTutup.stop();
            tutupToast(toast);
            if (aksi2 != null) {
                aksi2.run();
            }
        });

        tampilkanKartuToast(toast, autoTutup);
    }

    private static void tampilkanToast(String judul, String pesan, String styleClass) {
        if (toastHost == null) {
            return;
        }
        Label lblJudul = new Label(judul);
        lblJudul.getStyleClass().add("toast-title");

        Label lblPesan = new Label(pesan);
        lblPesan.getStyleClass().add("toast-msg");
        lblPesan.setWrapText(true);

        VBox toast = new VBox(3, lblJudul, lblPesan);
        toast.getStyleClass().addAll("toast-card", styleClass);

        PauseTransition autoTutup = new PauseTransition(Duration.seconds(3.4));
        toast.setOnMouseClicked(e -> {
            autoTutup.stop();
            tutupToast(toast);
        });
        tampilkanKartuToast(toast, autoTutup);
    }

    private static void tampilkanKartuToast(VBox toast, PauseTransition autoTutup) {
        toast.setOpacity(0);
        toast.setTranslateX(42);
        toastHost.getChildren().add(0, toast);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(220), toast);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.setInterpolator(EASE_OUT);

        TranslateTransition slideIn = new TranslateTransition(Duration.millis(240), toast);
        slideIn.setFromX(42);
        slideIn.setToX(0);
        slideIn.setInterpolator(EASE_OUT);

        new ParallelTransition(fadeIn, slideIn).play();

        autoTutup.setOnFinished(e -> tutupToast(toast));
        autoTutup.play();
    }

    private static void tutupToast(VBox toast) {
        if (toastHost == null || !toastHost.getChildren().contains(toast)) {
            return;
        }
        FadeTransition fadeOut = new FadeTransition(Duration.millis(180), toast);
        fadeOut.setToValue(0);

        TranslateTransition slideOut = new TranslateTransition(Duration.millis(180), toast);
        slideOut.setToY(-10);

        ParallelTransition anim = new ParallelTransition(fadeOut, slideOut);
        anim.setOnFinished(e -> toastHost.getChildren().remove(toast));
        anim.play();
    }

    // ================= IN-APP MODAL DIALOGS =================

    public static void bukaModal(String judul, String subjudul, Node konten, double lebar) {
        if (modalHost == null) {
            return;
        }
        Label lblJudul = new Label(judul);
        lblJudul.getStyleClass().add("modal-title");
        Label lblSub = new Label(subjudul);
        lblSub.getStyleClass().add("card-subtitle");
        lblSub.setWrapText(true);

        Button btnTutup = new Button("✕");
        btnTutup.getStyleClass().add("btn-icon-close");
        btnTutup.setOnAction(e -> tutupModal());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(12, new VBox(2, lblJudul, lblSub), spacer, btnTutup);
        header.setAlignment(Pos.TOP_LEFT);

        VBox card = new VBox(16, header, konten);
        card.getStyleClass().add("modal-card");
        card.setMaxWidth(lebar);
        card.setPrefWidth(lebar);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        card.addEventHandler(MouseEvent.MOUSE_CLICKED, MouseEvent::consume);

        modalHost.getChildren().setAll(card);
        modalHost.setOnMouseClicked(e -> tutupModal());
        modalHost.setVisible(true);
        modalHost.setManaged(true);

        modalHost.setOpacity(0);
        card.setScaleX(0.94);
        card.setScaleY(0.94);
        card.setTranslateY(10);

        FadeTransition fadeBackdrop = new FadeTransition(Duration.millis(160), modalHost);
        fadeBackdrop.setFromValue(0);
        fadeBackdrop.setToValue(1);

        ScaleTransition zoomCard = new ScaleTransition(Duration.millis(210), card);
        zoomCard.setToX(1.0);
        zoomCard.setToY(1.0);
        zoomCard.setInterpolator(EASE_OUT);

        TranslateTransition slideCard = new TranslateTransition(Duration.millis(210), card);
        slideCard.setToY(0);
        slideCard.setInterpolator(EASE_OUT);

        new ParallelTransition(fadeBackdrop, zoomCard, slideCard).play();
    }

    public static void tutupModal() {
        if (modalHost == null || !modalHost.isVisible()) {
            return;
        }
        Node card = modalHost.getChildren().isEmpty() ? null : modalHost.getChildren().get(0);
        FadeTransition fade = new FadeTransition(Duration.millis(140), modalHost);
        fade.setToValue(0);

        if (card != null) {
            ScaleTransition shrink = new ScaleTransition(Duration.millis(140), card);
            shrink.setToX(0.95);
            shrink.setToY(0.95);
            ParallelTransition anim = new ParallelTransition(fade, shrink);
            anim.setOnFinished(e -> {
                modalHost.setVisible(false);
                modalHost.setManaged(false);
                modalHost.getChildren().clear();
            });
            anim.play();
        } else {
            fade.setOnFinished(e -> {
                modalHost.setVisible(false);
                modalHost.setManaged(false);
            });
            fade.play();
        }
    }

    public static void konfirmasi(String judul, String pesan, String labelSetuju, Runnable onSetuju) {
        Label lblPesan = new Label(pesan);
        lblPesan.getStyleClass().add("toast-msg");
        lblPesan.setWrapText(true);

        Button btnBatal = buatTombol("Batal", "btn-outline", UiHelper::tutupModal);
        Button btnYa = buatTombol(labelSetuju, "btn-danger-soft", () -> {
            tutupModal();
            onSetuju.run();
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox tombol = new HBox(10, spacer, btnBatal, btnYa);
        tombol.setAlignment(Pos.CENTER_RIGHT);

        bukaModal(judul, "Tindakan ini tidak dapat dibatalkan setelah dikonfirmasi.", new VBox(18, lblPesan, tombol), 430);
    }

    // ================= KOMPONEN UI & TABEL =================

    public static <T> TableColumn<T, String> kolom(String judul, Function<T, String> isi, double lebar) {
        TableColumn<T, String> kolom = new TableColumn<>(judul);
        kolom.setCellValueFactory(data -> new SimpleStringProperty(isi.apply(data.getValue())));
        kolom.setPrefWidth(lebar);
        return kolom;
    }

    public static <T> TableColumn<T, String> kolomBadge(
            String judul,
            Function<T, String> isiTeks,
            Function<T, String> isiStyleClass,
            double lebar) {
        TableColumn<T, String> kolom = new TableColumn<>(judul);
        kolom.setCellValueFactory(data -> new SimpleStringProperty(isiTeks.apply(data.getValue())));
        kolom.setPrefWidth(lebar);
        kolom.setCellFactory(col -> new TableCell<T, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    T rowItem = (getTableView() != null
                            && getIndex() >= 0
                            && getIndex() < getTableView().getItems().size())
                            ? getTableView().getItems().get(getIndex())
                            : null;
                    String style = (rowItem == null) ? "badge-gray" : isiStyleClass.apply(rowItem);
                    setGraphic(badge(item, style));
                    setText(null);
                    setAlignment(Pos.CENTER_LEFT);
                }
            }
        });
        return kolom;
    }

    public static Label badge(String teks, String styleClass) {
        Label label = new Label(teks);
        label.getStyleClass().addAll("badge", styleClass);
        return label;
    }

    public static String styleStatusKamar(StatusKamar status) {
        return switch (status) {
            case TERSEDIA -> "badge-green";
            case DIPESAN -> "badge-amber";
            case TERISI -> "badge-blue";
        };
    }

    public static String styleStatusReservasi(StatusReservasi status) {
        return switch (status) {
            case MENUNGGU_PEMBAYARAN -> "badge-amber";
            case TERKONFIRMASI -> "badge-gold";
            case CHECK_IN -> "badge-blue";
            case CHECK_OUT -> "badge-gray";
            case DIBATALKAN -> "badge-red";
        };
    }

    public static String styleTipeMember(TipeMember tipe) {
        return switch (tipe) {
            case VIP -> "badge-vip";
            case MEMBER -> "badge-gold";
            case REGULER -> "badge-gray";
        };
    }

    public static HBox buatAvatar(String nama, TipeMember tipe) {
        Label lingkaran = new Label(inisialNama(nama));
        String avatarStyle = switch (tipe) {
            case VIP -> "avatar-vip";
            case MEMBER -> "avatar-member";
            case REGULER -> "avatar-reguler";
        };
        lingkaran.getStyleClass().addAll("avatar-circle", avatarStyle);
        return new HBox(lingkaran);
    }

    public static String inisialNama(String nama) {
        if (nama == null || nama.isBlank()) {
            return "?";
        }
        String[] bagian = nama.trim().split("\\s+");
        if (bagian.length == 1) {
            return bagian[0].substring(0, 1).toUpperCase(ID_LOCALE);
        }
        return (bagian[0].substring(0, 1) + bagian[1].substring(0, 1)).toUpperCase(ID_LOCALE);
    }

    public static VBox kartu(double spacing, Node... isi) {
        VBox box = new VBox(spacing, isi);
        box.getStyleClass().add("bento-card");
        return box;
    }

    public static Label labelField(String teks) {
        Label lbl = new Label(teks);
        lbl.getStyleClass().add("field-label");
        return lbl;
    }

    public static Button buatTombol(String teks, String styleClass, Runnable aksi) {
        Button btn = new Button(teks);
        btn.getStyleClass().add(styleClass);
        btn.setOnAction(e -> aksi.run());
        pasangEfekTombol(btn);
        return btn;
    }

    public static Button buatTombol(String teks, String styleClass, String iconPath, Runnable aksi) {
        Button btn = buatTombol(teks, styleClass, aksi);
        btn.setGraphic(buatIkon(iconPath, 14));
        btn.setGraphicTextGap(8);
        return btn;
    }

    public static StackPane buatIkon(String svgData, double ukuran) {
        Rectangle viewBox = new Rectangle(24, 24);
        viewBox.setFill(Color.TRANSPARENT);

        SVGPath svg = new SVGPath();
        svg.setContent(svgData);
        svg.setFill(Color.TRANSPARENT);
        svg.setStrokeLineCap(StrokeLineCap.ROUND);
        svg.setStrokeLineJoin(StrokeLineJoin.ROUND);
        svg.setStrokeWidth(2.0);
        svg.getStyleClass().add("svg-icon");

        Group group = new Group(viewBox, svg);
        double skala = ukuran / 24.0;
        group.setScaleX(skala);
        group.setScaleY(skala);

        double kotak = ukuran + 4;
        StackPane wrapper = new StackPane(group);
        wrapper.setMinSize(kotak, kotak);
        wrapper.setPrefSize(kotak, kotak);
        wrapper.setMaxSize(kotak, kotak);
        return wrapper;
    }

    public static StackPane buatKotakKpi(String svgData, String styleClass) {
        StackPane box = new StackPane(buatIkon(svgData, 17));
        box.getStyleClass().addAll("kpi-icon", styleClass);
        return box;
    }

    public static Button buatFilterPill(String teks, boolean aktif, Runnable aksi) {
        Button pill = new Button(teks);
        pill.getStyleClass().add("filter-pill");
        if (aktif) {
            pill.getStyleClass().add("filter-pill-active");
        }
        pill.setOnAction(e -> aksi.run());
        return pill;
    }

    public static void aktifkanPill(List<Button> grup, Button aktif) {
        for (Button btn : grup) {
            btn.getStyleClass().remove("filter-pill-active");
        }
        if (aktif != null && !aktif.getStyleClass().contains("filter-pill-active")) {
            aktif.getStyleClass().add("filter-pill-active");
        }
    }

    public static <T> void konfigurasiTabel(TableView<T> tabel, String pesanKosong) {
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        Label placeholder = new Label(pesanKosong);
        placeholder.getStyleClass().add("card-subtitle");
        tabel.setPlaceholder(placeholder);
    }

    // ================= ANIMASI & TRANSISI SMOOTH =================

    public static void animasiMasukHalaman(Node node) {
        if (node == null) {
            return;
        }
        node.setOpacity(0);
        node.setTranslateY(14);

        FadeTransition fade = new FadeTransition(Duration.millis(230), node);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.setInterpolator(EASE_OUT);

        TranslateTransition slide = new TranslateTransition(Duration.millis(250), node);
        slide.setFromY(14);
        slide.setToY(0);
        slide.setInterpolator(EASE_OUT);

        new ParallelTransition(fade, slide).play();
    }

    public static void animasiStagger(List<? extends Node> nodes, int delayStepMs) {
        if (nodes == null || nodes.isEmpty()) {
            return;
        }
        for (int i = 0; i < nodes.size(); i++) {
            Node item = nodes.get(i);
            int delayMs = Math.min(280, i * delayStepMs);
            item.setOpacity(0);
            item.setTranslateY(10);

            FadeTransition fade = new FadeTransition(Duration.millis(220), item);
            fade.setFromValue(0);
            fade.setToValue(1);
            fade.setInterpolator(EASE_OUT);

            TranslateTransition slide = new TranslateTransition(Duration.millis(220), item);
            slide.setFromY(10);
            slide.setToY(0);
            slide.setInterpolator(EASE_OUT);

            ParallelTransition anim = new ParallelTransition(fade, slide);
            anim.setDelay(Duration.millis(delayMs));
            anim.play();
        }
    }

    public static void animasiSorot(Node node) {
        if (node == null) {
            return;
        }
        node.setOpacity(0.5);
        FadeTransition fade = new FadeTransition(Duration.millis(190), node);
        fade.setFromValue(0.5);
        fade.setToValue(1.0);
        fade.setInterpolator(EASE_OUT);
        fade.play();
    }

    public static void animasiProgress(ProgressBar bar, double targetProgress) {
        if (bar == null) {
            return;
        }
        double clamped = Math.min(1.0, Math.max(0.0, targetProgress));
        Timeline timeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(bar.progressProperty(), bar.getProgress())),
                new KeyFrame(Duration.millis(500), new KeyValue(bar.progressProperty(), clamped, Interpolator.EASE_BOTH))
        );
        timeline.play();
    }

    public static void pasangHoverKartu(Node node) {
        node.setOnMouseEntered(e -> {
            TranslateTransition lift = new TranslateTransition(Duration.millis(140), node);
            lift.setToY(-3);
            lift.setInterpolator(EASE_OUT);

            ScaleTransition scale = new ScaleTransition(Duration.millis(140), node);
            scale.setToX(1.012);
            scale.setToY(1.012);
            scale.setInterpolator(EASE_OUT);

            new ParallelTransition(lift, scale).play();
        });
        node.setOnMouseExited(e -> {
            TranslateTransition drop = new TranslateTransition(Duration.millis(160), node);
            drop.setToY(0);
            drop.setInterpolator(EASE_OUT);

            ScaleTransition scale = new ScaleTransition(Duration.millis(160), node);
            scale.setToX(1.0);
            scale.setToY(1.0);
            scale.setInterpolator(EASE_OUT);

            new ParallelTransition(drop, scale).play();
        });
    }

    public static void pasangEfekTombol(Button btn) {
        btn.setOnMousePressed(e -> {
            ScaleTransition tekan = new ScaleTransition(Duration.millis(90), btn);
            tekan.setToX(0.97);
            tekan.setToY(0.97);
            tekan.play();
        });
        btn.setOnMouseReleased(e -> {
            ScaleTransition lepas = new ScaleTransition(Duration.millis(120), btn);
            lepas.setToX(1.0);
            lepas.setToY(1.0);
            lepas.setInterpolator(EASE_OUT);
            lepas.play();
        });
        btn.setOnMouseExited(e -> {
            if (btn.getScaleX() != 1.0) {
                ScaleTransition reset = new ScaleTransition(Duration.millis(120), btn);
                reset.setToX(1.0);
                reset.setToY(1.0);
                reset.play();
            }
        });
    }

    public static void pasangEfekNav(Button navBtn) {
        navBtn.setOnMouseEntered(e -> {
            TranslateTransition geser = new TranslateTransition(Duration.millis(140), navBtn);
            geser.setToX(4);
            geser.setInterpolator(EASE_OUT);
            geser.play();
        });
        navBtn.setOnMouseExited(e -> {
            TranslateTransition kembali = new TranslateTransition(Duration.millis(150), navBtn);
            kembali.setToX(0);
            kembali.setInterpolator(EASE_OUT);
            kembali.play();
        });
    }

    // ================= FORMAT DATA =================

    public static String rupiah(double nilai) {
        NumberFormat idr = NumberFormat.getCurrencyInstance(ID_LOCALE);
        idr.setMaximumFractionDigits(0);
        return idr.format(nilai);
    }

    public static String tanggal(LocalDate date) {
        return (date == null) ? "-" : date.format(FORMAT_TANGGAL);
    }
}
