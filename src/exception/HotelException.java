package exception;

/**
 * Custom exception tunggal untuk validasi input dan aturan bisnis hotel (Soal 2b).
 */
public class HotelException extends Exception {

    private static final long serialVersionUID = 1L;

    public HotelException(String message) {
        super(message);
    }
}
