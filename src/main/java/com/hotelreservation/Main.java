package com.hotelreservation;

import com.hotelreservation.service.BookingManager;
import com.hotelreservation.ui.HotelReservationGUI;

import javax.swing.SwingUtilities;

/**
 * Application entry point for the Hotel Reservation System.
 * Initializes BookingManager (which loads saved File I/O data) and launches the Swing GUI.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            BookingManager bookingManager = new BookingManager();
            HotelReservationGUI gui = new HotelReservationGUI(bookingManager);
            gui.setVisible(true);
        });
    }
}
