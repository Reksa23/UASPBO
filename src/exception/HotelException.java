package exception;

/**
 * Kelas pengecualian khusus untuk validasi masukan dan aturan bisnis hotel (Soal 2b).
 */
public class HotelException extends Exception {

    private static final long serialVersionUID = 1L;

    public HotelException(String pesan) {
        super(pesan);
    }
}
