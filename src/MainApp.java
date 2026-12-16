import gui.MainFrame;
import model.Hotel;
import service.HotelService;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point langsung aplikasi Sistem Reservasi Hotel (Swing, tanpa Launcher).
 */
public class MainApp {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Gunakan look-and-feel bawaan Swing bila tema OS tidak tersedia
        }

        SwingUtilities.invokeLater(() -> {
            Hotel hotel = new Hotel("Grand Nusantara Hotel", "Jl. Jenderal Sudirman No. 88, Jakarta");
            HotelService service = new HotelService(hotel);
            service.muatDataAwal();

            MainFrame frame = new MainFrame(service);
            frame.setVisible(true);
        });
    }
}
