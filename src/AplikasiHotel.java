import exception.HotelException;
import layanan.SistemHotel;
import model.Hotel;
import tampilan.TampilanUtama;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Font;

/**
 * Titik masuk utama aplikasi Sistem Reservasi Hotel (Swing murni).
 */
public class AplikasiHotel {

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Gunakan tampilan bawaan Swing bila tema OS tidak tersedia
        }

        terapkanTemaPutihMinimalis();

        SwingUtilities.invokeLater(() -> {
            Hotel hotel = new Hotel("Hotel Nusantara", "Jl. Jenderal Sudirman No. 88, Jakarta");
            SistemHotel sistem = new SistemHotel(hotel);
            try {
                sistem.muatAtauInisialisasiData();
            } catch (HotelException e) {
                JOptionPane.showMessageDialog(
                        null,
                        "Gagal memuat data CSV: " + e.getMessage(),
                        "Kesalahan Data",
                        JOptionPane.ERROR_MESSAGE);
            }

            TampilanUtama tampilan = new TampilanUtama(sistem);
            tampilan.setVisible(true);
        });
    }

    private static void terapkanTemaPutihMinimalis() {
        Color putih = Color.WHITE;
        Color latar = new Color(250, 250, 250);
        Color teks = new Color(17, 17, 17);
        Color garis = new Color(228, 228, 231);
        Color pilih = new Color(244, 244, 245);
        Color redup = new Color(82, 82, 91);
        Font fontBiasa = new Font("Segoe UI", Font.PLAIN, 12);

        UIManager.put("Panel.background", latar);
        UIManager.put("Viewport.background", putih);
        UIManager.put("ScrollPane.background", putih);
        UIManager.put("OptionPane.background", putih);
        UIManager.put("Label.foreground", teks);
        UIManager.put("Label.font", fontBiasa);
        UIManager.put("Button.font", fontBiasa);
        UIManager.put("TextField.background", putih);
        UIManager.put("TextField.foreground", teks);
        UIManager.put("TextField.font", fontBiasa);
        UIManager.put("ComboBox.background", putih);
        UIManager.put("ComboBox.foreground", teks);
        UIManager.put("ComboBox.font", fontBiasa);
        UIManager.put("CheckBox.background", putih);
        UIManager.put("CheckBox.foreground", teks);
        UIManager.put("CheckBox.font", fontBiasa);
        UIManager.put("Table.background", putih);
        UIManager.put("Table.foreground", teks);
        UIManager.put("Table.font", fontBiasa);
        UIManager.put("Table.gridColor", garis);
        UIManager.put("Table.selectionBackground", pilih);
        UIManager.put("Table.selectionForeground", teks);
        UIManager.put("TableHeader.background", latar);
        UIManager.put("TableHeader.foreground", redup);
        UIManager.put("TableHeader.font", new Font("Segoe UI", Font.BOLD, 11));
    }
}
