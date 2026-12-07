package com.hotelreservation.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Represents a room reservation linking a Customer, Room, Stay Dates, and Payment.
 */
public class Reservation {

    public enum BookingStatus {
        CONFIRMED("Confirmed"),
        PENDING_PAYMENT("Pending Payment"),
        CANCELLED("Cancelled");

        private final String displayName;

        BookingStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }

        public static BookingStatus fromString(String value) {
            if (value == null) {
                throw new IllegalArgumentException("Booking status cannot be null.");
            }
            String v = value.trim().toUpperCase();
            for (BookingStatus status : values()) {
                if (status.name().equals(v) || status.displayName.equalsIgnoreCase(value.trim())) {
                    return status;
                }
            }
            throw new IllegalArgumentException("Unknown booking status: " + value);
        }
    }

    private static final DateTimeFormatter TS_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String bookingId;
    private final Customer customer;
    private final Room room;
    private final LocalDate checkInDate;
    private final LocalDate checkOutDate;
    private final int numberOfGuests;
    private final double totalAmount;
    private Payment payment;
    private BookingStatus bookingStatus;
    private final LocalDateTime createdAt;

    public Reservation(String bookingId, Customer customer, Room room,
                       LocalDate checkInDate, LocalDate checkOutDate,
                       int numberOfGuests, double totalAmount,
                       Payment payment, BookingStatus bookingStatus,
                       LocalDateTime createdAt) {
        if (bookingId == null || bookingId.isBlank()) {
            throw new IllegalArgumentException("Booking ID cannot be empty.");
        }
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null.");
        }
        if (room == null) {
            throw new IllegalArgumentException("Room cannot be null.");
        }
        if (checkInDate == null || checkOutDate == null || !checkOutDate.isAfter(checkInDate)) {
            throw new IllegalArgumentException("Check-out date must be after check-in date.");
        }
        if (numberOfGuests < 1 || numberOfGuests > room.getMaxGuests()) {
            throw new IllegalArgumentException("Guests must be between 1 and " + room.getMaxGuests() + " for " + room.getRoomType() + ".");
        }
        this.bookingId = bookingId.trim();
        this.customer = customer;
        this.room = room;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.numberOfGuests = numberOfGuests;
        this.totalAmount = totalAmount;
        this.payment = payment;
        this.bookingStatus = bookingStatus != null ? bookingStatus : BookingStatus.CONFIRMED;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
    }

    /**
     * Returns the number of nights for this reservation.
     */
    public long getNumberOfNights() {
        return ChronoUnit.DAYS.between(checkInDate, checkOutDate);
    }

    /**
     * Checks whether this reservation is currently active (not cancelled).
     */
    public boolean isActive() {
        return bookingStatus != BookingStatus.CANCELLED;
    }

    /**
     * Checks if this reservation overlaps with the requested date range [start, end).
     * Note: Back-to-back check-out on the same day as another check-in does NOT overlap.
     */
    public boolean overlapsWith(LocalDate requestedCheckIn, LocalDate requestedCheckOut) {
        if (!isActive() || requestedCheckIn == null || requestedCheckOut == null) {
            return false;
        }
        return requestedCheckIn.isBefore(checkOutDate) && requestedCheckOut.isAfter(checkInDate);
    }

    /**
     * Checks if this active reservation covers the given date (inclusive of check-in, exclusive of check-out).
     */
    public boolean occupiesOn(LocalDate date) {
        if (!isActive() || date == null) {
            return false;
        }
        return !date.isBefore(checkInDate) && date.isBefore(checkOutDate);
    }

    public void cancel() {
        this.bookingStatus = BookingStatus.CANCELLED;
    }

    public String getBookingId() {
        return bookingId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Room getRoom() {
        return room;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }

    public int getNumberOfGuests() {
        return numberOfGuests;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public BookingStatus getBookingStatus() {
        return bookingStatus;
    }

    public void setBookingStatus(BookingStatus bookingStatus) {
        this.bookingStatus = bookingStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getFormattedCreatedAt() {
        return createdAt.format(TS_FORMATTER);
    }

    @Override
    public String toString() {
        return String.format("%s | %s | Room %d | %s to %s | %s",
                bookingId, customer.getName(), room.getRoomNumber(),
                checkInDate, checkOutDate, bookingStatus.getDisplayName());
    }
}
