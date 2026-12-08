package com.hotelreservation.view;

import javafx.scene.Group;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

/**
 * Pabrik ikon vektor SVGPath bawaan JavaFX (gaya Feather/Lucide 24x24)
 * agar seluruh ikon sidebar, tombol aksi, dan kartu KPI tampil seragam dan tajam
 * tanpa bergantung pada font Unicode atau library eksternal tambahan.
 */
public final class IconFactory {

    public static final String DASHBOARD =
            "M3 3h7v7H3zM14 3h7v7h-7zM14 14h7v7h-7zM3 14h7v7H3z";
    public static final String KAMAR =
            "M2 4v16M2 8h18a2 2 0 0 1 2 2v10M2 17h20M6 8v9";
    public static final String TAMU =
            "M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2M9 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8zM22 21v-2a4 4 0 0 0-3-3.87M16 3.13a4 4 0 0 1 0 7.75";
    public static final String RESERVASI =
            "M8 2v4M16 2v4M3 10h18M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z";
    public static final String PEMBAYARAN =
            "M3 5h18a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H3a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2zM1 10h22";
    public static final String REFRESH =
            "M21 12a9 9 0 0 0-9-9 9.75 9.75 0 0 0-6.74 2.74L3 8M3 3v5h5M3 12a9 9 0 0 0 9 9 9.75 9.75 0 0 0 6.74-2.74L21 16M16 16h5v5";
    public static final String CHECK_CIRCLE =
            "M22 11.08V12a10 10 0 1 1-5.93-9.14M22 4 12 14.01l-3-3";
    public static final String TRENDING_UP =
            "M22 7 13.5 15.5 8.5 10.5 2 17M16 7h6v6";
    public static final String WALLET =
            "M19 7V4a1 1 0 0 0-1-1H5a2 2 0 0 0 0 4h15a1 1 0 0 1 1 1v4h-3a2 2 0 0 0 0 4h3a1 1 0 0 0 1-1v-2a1 1 0 0 0-1-1M3 5v14a2 2 0 0 0 2 2h15a1 1 0 0 0 1-1v-4";
    public static final String CROWN =
            "M11.562 3.266a.5.5 0 0 1 .876 0L15.39 8.87a1 1 0 0 0 1.516.294L21.183 5.5a.5.5 0 0 1 .798.519l-2.834 10.246a1 1 0 0 1-.956.734H5.81a1 1 0 0 1-.957-.734L2.02 6.02a.5.5 0 0 1 .798-.519l4.276 3.664a1 1 0 0 0 1.516-.294zM5 21h14";
    public static final String PLUS =
            "M12 5v14M5 12h14";
    public static final String CHECK =
            "M20 6 9 17l-5-5";
    public static final String MAXIMIZE =
            "M8 3H5a2 2 0 0 0-2 2v3M21 8V5a2 2 0 0 0-2-2h-3M3 16v3a2 2 0 0 0 2 2h3M16 21h3a2 2 0 0 0 2-2v-3";
    public static final String MINIMIZE =
            "M8 3v3a2 2 0 0 1-2 2H3M21 8h-3a2 2 0 0 1-2-2V3M3 16h3a2 2 0 0 1 2 2v3M16 21v-3a2 2 0 0 1 2-2h3";
    public static final String PRINTER =
            "M6 9V2h12v7M6 18H4a2 2 0 0 1-2-2v-5a2 2 0 0 1 2-2h16a2 2 0 0 1 2 2v5a2 2 0 0 1-2 2h-2M6 14h12v8H6z";
    public static final String DOWNLOAD =
            "M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4M7 10l5 5 5-5M12 15V3";

    private IconFactory() {
    }

    public static StackPane buat(String svgData, double ukuran) {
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
        StackPane box = new StackPane(buat(svgData, 17));
        box.getStyleClass().addAll("kpi-icon", styleClass);
        return box;
    }
}
