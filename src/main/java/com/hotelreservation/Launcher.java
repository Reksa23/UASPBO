package com.hotelreservation;

/**
 * Entry point non-modular. Dipisah dari HotelApp (turunan Application)
 * agar JavaFX dapat berjalan di classpath tanpa module-info.java.
 */
public class Launcher {

    public static void main(String[] args) {
        HotelApp.main(args);
    }
}
