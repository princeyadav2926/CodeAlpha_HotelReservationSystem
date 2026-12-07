package com.hotelreservation;

import com.hotelreservation.model.Hotel;
import com.hotelreservation.model.Payment;
import com.hotelreservation.model.Reservation;
import com.hotelreservation.model.Room;
import com.hotelreservation.service.BookingManager;
import com.hotelreservation.storage.FileManager;
import com.hotelreservation.ui.HotelReservationGUI;

import javax.swing.SwingUtilities;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/**
 * Automated verification suite for the Hotel Reservation System.
 * Covers room searching, booking, payment simulation, booking details,
 * cancellation, file persistence across restarts, and validation rules.
 */
public class HotelSystemTest {

    private static int passed = 0;

    public static void main(String[] args) throws IOException {
        Path tempDataDir = Files.createTempDirectory("hotel-reservation-test-");
        try {
            runAllTests(tempDataDir);
            System.out.println("\nALL " + passed + " TESTS PASSED SUCCESSFULLY!");
        } finally {
            deleteDirectory(tempDataDir);
        }
    }

    private static void runAllTests(Path dataDir) {
        testRoomSearchingAndCategories(dataDir);
        testNewBookingAndUniqueIds(dataDir);
        testPaymentSimulations(dataDir);
        testBookingDetailsAndSearch(dataDir);
        testCancellationReleasesAvailability(dataDir);
        testFilePersistenceAcrossRestart(dataDir);
        testValidationRules(dataDir);
        testSwingGuiLaunch(dataDir);
    }

    private static void testSwingGuiLaunch(Path baseDir) {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("[SKIP] testSwingGuiLaunch (headless environment)");
            return;
        }
        Path dir = baseDir.resolve("t8-gui");
        BookingManager bm = createFreshManager(dir);
        try {
            SwingUtilities.invokeAndWait(() -> {
                HotelReservationGUI gui = new HotelReservationGUI(bm);
                gui.setVisible(true);
                assertTrue(gui.isDisplayable(), "Swing GUI frame must be displayable");
                gui.dispose();
            });
            pass("testSwingGuiLaunch");
        } catch (Exception e) {
            throw new AssertionError("Swing GUI failed to launch: " + e.getMessage(), e);
        }
    }

    private static BookingManager createFreshManager(Path dir) {
        Hotel hotel = new Hotel("Test Grand Hotel", "Test City");
        FileManager fileManager = new FileManager(dir);
        return new BookingManager(hotel, fileManager);
    }

    private static void testRoomSearchingAndCategories(Path baseDir) {
        Path dir = baseDir.resolve("t1");
        BookingManager bm = createFreshManager(dir);

        assertEquals(11, bm.getAllRooms().size(), "Should initialize 11 sample rooms");
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        LocalDate dayAfter = LocalDate.now().plusDays(2);

        List<Room> standards = bm.searchAvailableRooms("Standard Room", tomorrow, dayAfter);
        List<Room> deluxes = bm.searchAvailableRooms("Deluxe Room", tomorrow, dayAfter);
        List<Room> suites = bm.searchAvailableRooms("Suite Room", tomorrow, dayAfter);

        assertEquals(4, standards.size(), "Should have 4 Standard Rooms");
        assertEquals(4, deluxes.size(), "Should have 4 Deluxe Rooms");
        assertEquals(3, suites.size(), "Should have 3 Suite Rooms");
        pass("testRoomSearchingAndCategories");
    }

    private static void testNewBookingAndUniqueIds(Path baseDir) {
        Path dir = baseDir.resolve("t2");
        BookingManager bm = createFreshManager(dir);

        LocalDate checkIn = LocalDate.now();
        LocalDate checkOut = LocalDate.now().plusDays(3);

        Reservation r1 = bm.createReservation(
                "Aarav Sharma", "9876543210", 101, checkIn, checkOut, 2,
                Payment.PaymentMethod.CASH, "Cash paid", Payment.PaymentStatus.SUCCESSFUL
        );
        Reservation r2 = bm.createReservation(
                "Priya Nair", "+91 9123456789", 201, checkIn, checkOut, 2,
                Payment.PaymentMethod.UPI, "priya@upi", Payment.PaymentStatus.SUCCESSFUL
        );

        assertTrue(r1 != null && r2 != null, "Both bookings should be created");
        assertTrue(!r1.getBookingId().equals(r2.getBookingId()), "Booking IDs must be unique");
        assertEquals(3L, r1.getNumberOfNights(), "Stay nights should be 3");
        assertEquals(6000.0, r1.getTotalAmount(), "Standard Room 101 x 3 nights = 6000.0");
        assertEquals(10500.0, r2.getTotalAmount(), "Deluxe Room 201 x 3 nights = 10500.0");
        assertTrue(!bm.getHotel().findRoomByNumber(101).isAvailable(), "Room 101 booked today should mark unavailable");
        pass("testNewBookingAndUniqueIds");
    }

    private static void testPaymentSimulations(Path baseDir) {
        Path dir = baseDir.resolve("t3");
        BookingManager bm = createFreshManager(dir);
        LocalDate checkIn = LocalDate.now().plusDays(2);
        LocalDate checkOut = LocalDate.now().plusDays(4);

        // 1. Failed payment simulation should NOT lock the room
        Reservation failedRes = bm.createReservation(
                "Rohan Verma", "9988776655", 301, checkIn, checkOut, 2,
                Payment.PaymentMethod.CARD, "4111-0000-0000-1111", Payment.PaymentStatus.FAILED
        );
        assertTrue(failedRes == null, "Failed payment must not create an active reservation");
        assertTrue(bm.isRoomAvailableForDates(301, checkIn, checkOut), "Room 301 must stay available after failed payment");
        assertEquals(1, bm.getAllPayments().size(), "Failed payment attempt should still be logged");
        assertEquals(Payment.PaymentStatus.FAILED, bm.getAllPayments().get(0).getPaymentStatus(), "Status should be FAILED");

        // 2. Pending payment simulation, then settle via UPI
        Reservation pendingRes = bm.createReservation(
                "Rohan Verma", "9988776655", 301, checkIn, checkOut, 2,
                Payment.PaymentMethod.CASH, "", Payment.PaymentStatus.PENDING
        );
        assertTrue(pendingRes != null, "Pending reservation should succeed");
        assertEquals(Reservation.BookingStatus.PENDING_PAYMENT, pendingRes.getBookingStatus(), "Status should be PENDING_PAYMENT");
        assertEquals(Payment.PaymentStatus.PENDING, pendingRes.getPayment().getPaymentStatus(), "Payment should be PENDING");

        Payment settled = bm.processPendingPayment(pendingRes.getBookingId(), Payment.PaymentMethod.UPI, "rohan@upi", false);
        assertEquals(Payment.PaymentStatus.SUCCESSFUL, settled.getPaymentStatus(), "Payment should now be SUCCESSFUL");
        assertEquals(Reservation.BookingStatus.CONFIRMED, pendingRes.getBookingStatus(), "Booking should now be CONFIRMED");
        pass("testPaymentSimulations");
    }

    private static void testBookingDetailsAndSearch(Path baseDir) {
        Path dir = baseDir.resolve("t4");
        BookingManager bm = createFreshManager(dir);
        Reservation r = bm.createReservation(
                "Sneha Patel", "9876501234", 102,
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(2), 1,
                Payment.PaymentMethod.CARD, "4532123456789012", Payment.PaymentStatus.SUCCESSFUL
        );

        Reservation byId = bm.findReservationById(r.getBookingId());
        assertTrue(byId != null, "Should find reservation by Booking ID");
        assertEquals("Sneha Patel", byId.getCustomer().getName(), "Customer name should match");
        assertEquals(1, bm.searchReservations("9876501234").size(), "Should find reservation by phone search");
        pass("testBookingDetailsAndSearch");
    }

    private static void testCancellationReleasesAvailability(Path baseDir) {
        Path dir = baseDir.resolve("t5");
        BookingManager bm = createFreshManager(dir);
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);

        Reservation r = bm.createReservation(
                "Karan Mehta", "9000011111", 103, today, tomorrow, 2,
                Payment.PaymentMethod.CASH, "Cash", Payment.PaymentStatus.SUCCESSFUL
        );
        assertTrue(!bm.isRoomAvailableForDates(103, today, tomorrow), "Room 103 should be unavailable while booked");

        bm.cancelReservation(r.getBookingId());
        assertEquals(Reservation.BookingStatus.CANCELLED, r.getBookingStatus(), "Reservation should be CANCELLED");
        assertTrue(bm.getHotel().findRoomByNumber(103).isAvailable(), "Room 103 availability flag must be released");
        assertTrue(bm.isRoomAvailableForDates(103, today, tomorrow), "Room 103 must be bookable again after cancellation");
        pass("testCancellationReleasesAvailability");
    }

    private static void testFilePersistenceAcrossRestart(Path baseDir) {
        Path dir = baseDir.resolve("t6");
        BookingManager session1 = createFreshManager(dir);
        Reservation created = session1.createReservation(
                "Meera Iyer", "9811122233", 302,
                LocalDate.now(), LocalDate.now().plusDays(2), 3,
                Payment.PaymentMethod.UPI, "meera@okaxis", Payment.PaymentStatus.SUCCESSFUL
        );
        String bookingId = created.getBookingId();

        // Simulate closing and restarting application with a brand new BookingManager instance
        BookingManager session2 = createFreshManager(dir);
        Reservation reloaded = session2.findReservationById(bookingId);
        assertTrue(reloaded != null, "Reservation must persist on disk and reload on restart");
        assertEquals("Meera Iyer", reloaded.getCustomer().getName(), "Reloaded customer name must match");
        assertEquals(302, reloaded.getRoom().getRoomNumber(), "Reloaded room number must match");
        assertEquals(13000.0, reloaded.getTotalAmount(), "Reloaded total amount must match");
        assertEquals(Payment.PaymentStatus.SUCCESSFUL, reloaded.getPayment().getPaymentStatus(), "Reloaded payment status must match");
        assertTrue(!session2.getHotel().findRoomByNumber(302).isAvailable(), "Reloaded room availability must stay booked");
        pass("testFilePersistenceAcrossRestart");
    }

    private static void testValidationRules(Path baseDir) {
        Path dir = baseDir.resolve("t7");
        BookingManager bm = createFreshManager(dir);
        LocalDate today = LocalDate.now();

        // Check-out must be after check-in
        assertThrows(IllegalArgumentException.class, () ->
                bm.createReservation("Test User", "9876543210", 101, today, today, 1,
                        Payment.PaymentMethod.CASH, "", Payment.PaymentStatus.SUCCESSFUL),
                "Same-day check-out should fail");

        assertThrows(IllegalArgumentException.class, () ->
                bm.createReservation("Test User", "9876543210", 101, today.plusDays(3), today.plusDays(1), 1,
                        Payment.PaymentMethod.CASH, "", Payment.PaymentStatus.SUCCESSFUL),
                "Check-out before check-in should fail");

        // Past check-in rejected
        assertThrows(IllegalArgumentException.class, () ->
                bm.createReservation("Test User", "9876543210", 101, today.minusDays(1), today.plusDays(1), 1,
                        Payment.PaymentMethod.CASH, "", Payment.PaymentStatus.SUCCESSFUL),
                "Past check-in date should fail");

        // Empty customer name rejected
        assertThrows(IllegalArgumentException.class, () ->
                bm.createReservation("   ", "9876543210", 101, today, today.plusDays(1), 1,
                        Payment.PaymentMethod.CASH, "", Payment.PaymentStatus.SUCCESSFUL),
                "Empty customer name should fail");

        // Invalid phone number rejected
        assertThrows(IllegalArgumentException.class, () ->
                bm.createReservation("Valid Name", "12345", 101, today, today.plusDays(1), 1,
                        Payment.PaymentMethod.CASH, "", Payment.PaymentStatus.SUCCESSFUL),
                "Short/invalid phone number should fail");

        // Guest count limit rejected
        assertThrows(IllegalArgumentException.class, () ->
                bm.createReservation("Valid Name", "9876543210", 101, today, today.plusDays(1), 4,
                        Payment.PaymentMethod.CASH, "", Payment.PaymentStatus.SUCCESSFUL),
                "Standard room max 2 guests should reject 4 guests");

        // Unavailable room rejected
        bm.toggleRoomAvailability(104);
        assertThrows(IllegalStateException.class, () ->
                bm.createReservation("Valid Name", "9876543210", 104, today.plusDays(2), today.plusDays(4), 1,
                        Payment.PaymentMethod.CASH, "", Payment.PaymentStatus.SUCCESSFUL),
                "Unavailable room should not be bookable");

        // Overlapping dates rejected, back-to-back allowed
        bm.createReservation("Guest One", "9876543210", 202, today.plusDays(5), today.plusDays(8), 2,
                Payment.PaymentMethod.CASH, "", Payment.PaymentStatus.SUCCESSFUL);

        assertThrows(IllegalStateException.class, () ->
                bm.createReservation("Guest Two", "9876543211", 202, today.plusDays(6), today.plusDays(9), 2,
                        Payment.PaymentMethod.CASH, "", Payment.PaymentStatus.SUCCESSFUL),
                "Overlapping reservation dates must be prevented");

        Reservation backToBack = bm.createReservation("Guest Three", "9876543212", 202, today.plusDays(8), today.plusDays(10), 2,
                Payment.PaymentMethod.CASH, "", Payment.PaymentStatus.SUCCESSFUL);
        assertTrue(backToBack != null, "Back-to-back check-in on previous check-out day should be allowed");

        pass("testValidationRules");
    }

    // ==================== ASSERTION HELPERS ====================

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Assertion failed: " + message);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + " | Expected: " + expected + ", Actual: " + actual);
        }
    }

    private static void assertThrows(Class<? extends Throwable> expectedType, Runnable action, String message) {
        try {
            action.run();
        } catch (Throwable t) {
            if (expectedType.isInstance(t)) {
                return;
            }
            throw new AssertionError(message + " | Expected " + expectedType.getSimpleName() + " but got " + t.getClass().getSimpleName());
        }
        throw new AssertionError(message + " | Expected " + expectedType.getSimpleName() + " but nothing was thrown.");
    }

    private static void pass(String testName) {
        passed++;
        System.out.println("[PASS] " + testName);
    }

    private static void deleteDirectory(Path dir) throws IOException {
        if (Files.exists(dir)) {
            try (var stream = Files.walk(dir)) {
                stream.sorted(Comparator.reverseOrder()).forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (IOException ignored) {
                    }
                });
            }
        }
    }
}
