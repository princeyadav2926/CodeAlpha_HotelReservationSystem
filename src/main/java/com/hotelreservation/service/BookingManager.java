package com.hotelreservation.service;

import com.hotelreservation.model.Customer;
import com.hotelreservation.model.Hotel;
import com.hotelreservation.model.Payment;
import com.hotelreservation.model.Reservation;
import com.hotelreservation.model.Room;
import com.hotelreservation.storage.FileManager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Core business logic service for managing rooms, customers, reservations,
 * payment simulation, validation rules, and persistent file storage.
 */
public class BookingManager {

    private final Hotel hotel;
    private final FileManager fileManager;
    private final List<Customer> customers;
    private final List<Payment> payments;
    private final List<Reservation> reservations;

    public BookingManager() {
        this(new Hotel("Grand Horizon Hotel", "MG Road, Bengaluru"), new FileManager());
    }

    public BookingManager(Hotel hotel, FileManager fileManager) {
        this.hotel = hotel;
        this.fileManager = fileManager;
        this.customers = new ArrayList<>();
        this.payments = new ArrayList<>();
        this.reservations = new ArrayList<>();
        loadAllData();
    }

    /**
     * Loads rooms, customers, payments, and reservations from disk.
     * Initializes sample rooms if no saved rooms file exists yet.
     */
    public void loadAllData() {
        if (fileManager.hasRoomsFile()) {
            List<Room> loadedRooms = fileManager.loadRooms();
            if (loadedRooms.isEmpty()) {
                hotel.initializeSampleRooms();
                fileManager.saveRooms(hotel.getAllRooms());
            } else {
                hotel.setRooms(loadedRooms);
            }
        } else {
            hotel.initializeSampleRooms();
            fileManager.saveRooms(hotel.getAllRooms());
        }

        customers.clear();
        customers.addAll(fileManager.loadCustomers());

        payments.clear();
        payments.addAll(fileManager.loadPayments());

        reservations.clear();
        reservations.addAll(fileManager.loadReservations(hotel.getAllRooms(), customers, payments));
        reservations.sort(Comparator.comparing(Reservation::getCreatedAt).reversed());
    }

    /**
     * Persists all current rooms, customers, payments, and reservations to disk.
     */
    public void saveAllData() {
        fileManager.saveRooms(hotel.getAllRooms());
        fileManager.saveCustomers(customers);
        fileManager.savePayments(payments);
        fileManager.saveReservations(reservations);
    }

    // ==================== ROOM SEARCH & AVAILABILITY ====================

    public Hotel getHotel() {
        return hotel;
    }

    public List<Room> getAllRooms() {
        return hotel.getAllRooms();
    }

    /**
     * Searches rooms matching an optional category that are available for the given date range.
     */
    public List<Room> searchAvailableRooms(String category, LocalDate checkIn, LocalDate checkOut) {
        validateDates(checkIn, checkOut);
        List<Room> candidates = hotel.getRoomsByCategory(category);
        List<Room> availableRooms = new ArrayList<>();
        for (Room room : candidates) {
            if (isRoomAvailableForDates(room.getRoomNumber(), checkIn, checkOut)) {
                availableRooms.add(room);
            }
        }
        return availableRooms;
    }

    /**
     * Checks if a specific room is available for the requested [checkIn, checkOut) range.
     */
    public boolean isRoomAvailableForDates(int roomNumber, LocalDate checkIn, LocalDate checkOut) {
        Room room = hotel.findRoomByNumber(roomNumber);
        if (room == null) {
            return false;
        }
        // If room is marked unavailable AND has no active reservation today, treat as out-of-service.
        if (!room.isAvailable() && !isRoomOccupiedOnDate(roomNumber, LocalDate.now())) {
            return false;
        }
        // If checking dates that include today and the room itself is flagged unavailable, block it.
        if (!room.isAvailable() && !checkIn.isAfter(LocalDate.now())) {
            return false;
        }
        return !hasOverlappingReservation(roomNumber, checkIn, checkOut);
    }

    /**
     * Checks whether any active reservation overlaps with [checkIn, checkOut) for the given room.
     */
    public boolean hasOverlappingReservation(int roomNumber, LocalDate checkIn, LocalDate checkOut) {
        for (Reservation res : reservations) {
            if (res.getRoom().getRoomNumber() == roomNumber && res.overlapsWith(checkIn, checkOut)) {
                return true;
            }
        }
        return false;
    }

    public boolean isRoomOccupiedOnDate(int roomNumber, LocalDate date) {
        for (Reservation res : reservations) {
            if (res.getRoom().getRoomNumber() == roomNumber && res.occupiesOn(date)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns a human-friendly status string for a room on today's date.
     */
    public String getRoomDisplayStatus(Room room) {
        if (isRoomOccupiedOnDate(room.getRoomNumber(), LocalDate.now())) {
            return "Booked";
        }
        if (!room.isAvailable()) {
            return "Unavailable";
        }
        for (Reservation res : reservations) {
            if (res.isActive() && res.getRoom().getRoomNumber() == room.getRoomNumber()
                    && res.getCheckInDate().isAfter(LocalDate.now())) {
                return "Reserved (" + res.getCheckInDate() + ")";
            }
        }
        return "Available";
    }

    /**
     * Allows toggling manual room availability when no active booking occupies it today.
     */
    public void toggleRoomAvailability(int roomNumber) {
        Room room = hotel.findRoomByNumber(roomNumber);
        if (room == null) {
            throw new IllegalArgumentException("Room " + roomNumber + " not found.");
        }
        if (isRoomOccupiedOnDate(roomNumber, LocalDate.now())) {
            throw new IllegalStateException("Room " + roomNumber + " has an active booking today. Cancel the booking first.");
        }
        room.setAvailable(!room.isAvailable());
        saveAllData();
    }

    // ==================== PRICING & VALIDATION ====================

    public void validateDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null) {
            throw new IllegalArgumentException("Both check-in and check-out dates are required.");
        }
        if (checkIn.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Check-in date cannot be in the past.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("Check-out date must be after check-in date.");
        }
    }

    public double calculateTotalAmount(Room room, LocalDate checkIn, LocalDate checkOut) {
        if (room == null) {
            throw new IllegalArgumentException("Please select a valid room.");
        }
        validateDates(checkIn, checkOut);
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        return room.calculatePrice(nights);
    }

    public void validatePaymentDetails(Payment.PaymentMethod method, String details) {
        if (method == Payment.PaymentMethod.UPI) {
            if (details == null || details.trim().isEmpty() || !details.contains("@")) {
                throw new IllegalArgumentException("Please enter a valid simulated UPI ID (e.g., name@upi).");
            }
        } else if (method == Payment.PaymentMethod.CARD) {
            String digits = details == null ? "" : details.replaceAll("[\\s-]", "");
            if (digits.length() < 4 || !digits.matches("^[0-9]+$")) {
                throw new IllegalArgumentException("Please enter at least the last 4 digits (or 16 digits) of the card.");
            }
        }
    }

    // ==================== BOOKING & PAYMENT ====================

    /**
     * Creates a new reservation with simulated payment handling.
     * If desiredPaymentStatus is FAILED, logs the failed payment attempt without locking the room.
     */
    public Reservation createReservation(
            String customerName,
            String phoneNumber,
            int roomNumber,
            LocalDate checkIn,
            LocalDate checkOut,
            int numberOfGuests,
            Payment.PaymentMethod paymentMethod,
            String paymentDetails,
            Payment.PaymentStatus desiredPaymentStatus) {

        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        if (!Customer.isValidPhone(phoneNumber)) {
            throw new IllegalArgumentException("Invalid phone number. Enter 10-15 digits.");
        }
        validateDates(checkIn, checkOut);

        Room room = hotel.findRoomByNumber(roomNumber);
        if (room == null) {
            throw new IllegalArgumentException("Selected room does not exist.");
        }
        if (!isRoomAvailableForDates(roomNumber, checkIn, checkOut)) {
            throw new IllegalStateException(
                    "Room " + roomNumber + " is unavailable or already booked for " + checkIn + " to " + checkOut + ".");
        }
        if (numberOfGuests < 1 || numberOfGuests > room.getMaxGuests()) {
            throw new IllegalArgumentException(
                    "Number of guests must be between 1 and " + room.getMaxGuests() + " for " + room.getRoomType() + ".");
        }

        if (desiredPaymentStatus == Payment.PaymentStatus.SUCCESSFUL) {
            validatePaymentDetails(paymentMethod, paymentDetails);
        }

        double totalAmount = calculateTotalAmount(room, checkIn, checkOut);
        String bookingId = generateBookingId();
        String paymentId = generatePaymentId();
        String sanitizedDetails = formatPaymentDetails(paymentMethod, paymentDetails, desiredPaymentStatus);

        Payment payment = new Payment(
                paymentId,
                bookingId,
                totalAmount,
                paymentMethod,
                desiredPaymentStatus,
                sanitizedDetails,
                LocalDateTime.now()
        );

        // If payment simulation failed, record the failed payment attempt without confirming the room
        if (desiredPaymentStatus == Payment.PaymentStatus.FAILED) {
            payments.add(0, payment);
            fileManager.savePayments(payments);
            return null;
        }

        Customer customer = findOrCreateCustomer(customerName.trim(), Customer.normalizePhone(phoneNumber));
        Reservation.BookingStatus bookingStatus = (desiredPaymentStatus == Payment.PaymentStatus.SUCCESSFUL)
                ? Reservation.BookingStatus.CONFIRMED
                : Reservation.BookingStatus.PENDING_PAYMENT;

        Reservation reservation = new Reservation(
                bookingId,
                customer,
                room,
                checkIn,
                checkOut,
                numberOfGuests,
                totalAmount,
                payment,
                bookingStatus,
                LocalDateTime.now()
        );

        payments.add(0, payment);
        reservations.add(0, reservation);

        if (reservation.occupiesOn(LocalDate.now())) {
            room.setAvailable(false);
        }

        saveAllData();
        return reservation;
    }

    /**
     * Completes or retries payment for an existing reservation with Pending payment.
     */
    public Payment processPendingPayment(
            String bookingId,
            Payment.PaymentMethod method,
            String paymentDetails,
            boolean simulateFailure) {

        Reservation reservation = findReservationById(bookingId);
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation not found for Booking ID: " + bookingId);
        }
        if (!reservation.isActive()) {
            throw new IllegalStateException("Cannot pay for a cancelled reservation.");
        }

        Payment payment = reservation.getPayment();
        if (payment == null) {
            payment = new Payment(
                    generatePaymentId(),
                    reservation.getBookingId(),
                    reservation.getTotalAmount(),
                    method,
                    Payment.PaymentStatus.PENDING,
                    "",
                    LocalDateTime.now()
            );
            reservation.setPayment(payment);
            payments.add(0, payment);
        }

        if (simulateFailure) {
            payment.setPaymentMethod(method);
            payment.markFailed("Simulated payment gateway decline (" + method.getDisplayName() + ")");
            reservation.setBookingStatus(Reservation.BookingStatus.PENDING_PAYMENT);
            saveAllData();
            return payment;
        }

        validatePaymentDetails(method, paymentDetails);
        String formattedDetails = formatPaymentDetails(method, paymentDetails, Payment.PaymentStatus.SUCCESSFUL);
        payment.markSuccessful(method, formattedDetails);
        reservation.setBookingStatus(Reservation.BookingStatus.CONFIRMED);
        saveAllData();
        return payment;
    }

    /**
     * Cancels an active reservation and releases the room's availability if no other active booking occupies today.
     */
    public boolean cancelReservation(String bookingId) {
        Reservation reservation = findReservationById(bookingId);
        if (reservation == null) {
            throw new IllegalArgumentException("No reservation found with Booking ID: " + bookingId);
        }
        if (reservation.getBookingStatus() == Reservation.BookingStatus.CANCELLED) {
            throw new IllegalStateException("Reservation " + bookingId + " is already cancelled.");
        }

        reservation.cancel();
        int roomNumber = reservation.getRoom().getRoomNumber();
        if (!isRoomOccupiedOnDate(roomNumber, LocalDate.now())) {
            reservation.getRoom().setAvailable(true);
        }

        saveAllData();
        return true;
    }

    // ==================== LOOKUPS & HELPERS ====================

    public Reservation findReservationById(String bookingId) {
        if (bookingId == null || bookingId.isBlank()) {
            return null;
        }
        String target = bookingId.trim();
        for (Reservation res : reservations) {
            if (res.getBookingId().equalsIgnoreCase(target)) {
                return res;
            }
        }
        return null;
    }

    public List<Reservation> searchReservations(String query) {
        if (query == null || query.isBlank()) {
            return getAllReservations();
        }
        String q = query.trim().toLowerCase();
        List<Reservation> matches = new ArrayList<>();
        for (Reservation res : reservations) {
            if (res.getBookingId().toLowerCase().contains(q)
                    || res.getCustomer().getName().toLowerCase().contains(q)
                    || res.getCustomer().getPhoneNumber().toLowerCase().contains(q)
                    || String.valueOf(res.getRoom().getRoomNumber()).contains(q)) {
                matches.add(res);
            }
        }
        return matches;
    }

    public List<Reservation> getAllReservations() {
        return Collections.unmodifiableList(reservations);
    }

    public List<Customer> getAllCustomers() {
        return Collections.unmodifiableList(customers);
    }

    public List<Payment> getAllPayments() {
        return Collections.unmodifiableList(payments);
    }

    public int getTotalRoomsCount() {
        return hotel.getAllRooms().size();
    }

    public int getAvailableRoomsTodayCount() {
        int count = 0;
        for (Room room : hotel.getAllRooms()) {
            if (room.isAvailable() && !isRoomOccupiedOnDate(room.getRoomNumber(), LocalDate.now())) {
                count++;
            }
        }
        return count;
    }

    public int getActiveReservationsCount() {
        int count = 0;
        for (Reservation res : reservations) {
            if (res.isActive()) {
                count++;
            }
        }
        return count;
    }

    public double getTotalConfirmedRevenue() {
        double total = 0.0;
        for (Payment p : payments) {
            if (p.getPaymentStatus() == Payment.PaymentStatus.SUCCESSFUL) {
                Reservation res = findReservationById(p.getBookingId());
                if (res != null && res.isActive()) {
                    total += p.getAmount();
                }
            }
        }
        return total;
    }

    private Customer findOrCreateCustomer(String name, String phone) {
        for (Customer c : customers) {
            if (c.getPhoneNumber().equals(phone) && c.getName().equalsIgnoreCase(name)) {
                return c;
            }
        }
        String customerId = generateCustomerId();
        Customer newCustomer = new Customer(customerId, name, phone);
        customers.add(newCustomer);
        return newCustomer;
    }

    private String formatPaymentDetails(Payment.PaymentMethod method, String rawDetails, Payment.PaymentStatus status) {
        if (status == Payment.PaymentStatus.FAILED) {
            return "Simulated payment declined (" + method.getDisplayName() + ")";
        }
        if (method == Payment.PaymentMethod.CASH) {
            return (rawDetails == null || rawDetails.isBlank())
                    ? (status == Payment.PaymentStatus.PENDING ? "Cash due at reception" : "Cash received at front desk")
                    : rawDetails.trim();
        }
        if (method == Payment.PaymentMethod.UPI) {
            return (rawDetails == null || rawDetails.isBlank()) ? "UPI Pending" : "UPI ID: " + rawDetails.trim();
        }
        // CARD
        String digits = rawDetails == null ? "" : rawDetails.replaceAll("[^0-9]", "");
        if (digits.length() >= 4) {
            String last4 = digits.substring(digits.length() - 4);
            return "Card ending ****" + last4;
        }
        return (rawDetails == null || rawDetails.isBlank()) ? "Card Pending" : rawDetails.trim();
    }

    public synchronized String generateBookingId() {
        int max = 1000;
        for (Reservation res : reservations) {
            max = Math.max(max, extractNumericSuffix(res.getBookingId()));
        }
        for (Payment p : payments) {
            max = Math.max(max, extractNumericSuffix(p.getBookingId()));
        }
        return "BK-" + (max + 1);
    }

    private synchronized String generateCustomerId() {
        int max = 100;
        for (Customer c : customers) {
            max = Math.max(max, extractNumericSuffix(c.getCustomerId()));
        }
        return "CUST-" + (max + 1);
    }

    private synchronized String generatePaymentId() {
        int max = 5000;
        for (Payment p : payments) {
            max = Math.max(max, extractNumericSuffix(p.getPaymentId()));
        }
        return "PAY-" + (max + 1);
    }

    private int extractNumericSuffix(String id) {
        if (id == null) {
            return 0;
        }
        int dash = id.lastIndexOf('-');
        if (dash >= 0 && dash + 1 < id.length()) {
            try {
                return Integer.parseInt(id.substring(dash + 1).trim());
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }
        return 0;
    }
}
