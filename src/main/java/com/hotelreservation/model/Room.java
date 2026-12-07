package com.hotelreservation.model;

/**
 * Abstract base class representing a hotel room.
 * Demonstrates Abstraction, Encapsulation, and Polymorphism in OOP.
 */
public abstract class Room {

    private final int roomNumber;
    private double pricePerNight;
    private boolean available;

    /**
     * Constructs a Room with room number, nightly rate, and availability status.
     *
     * @param roomNumber    unique room number (e.g., 101)
     * @param pricePerNight nightly price (must be positive)
     * @param available     true if room is available for booking
     */
    protected Room(int roomNumber, double pricePerNight, boolean available) {
        if (roomNumber <= 0) {
            throw new IllegalArgumentException("Room number must be positive.");
        }
        if (pricePerNight <= 0) {
            throw new IllegalArgumentException("Price per night must be greater than zero.");
        }
        this.roomNumber = roomNumber;
        this.pricePerNight = pricePerNight;
        this.available = available;
    }

    /**
     * Returns the category/type name of this room (e.g., "Standard Room").
     */
    public abstract String getRoomType();

    /**
     * Returns the maximum number of guests allowed in this room.
     */
    public abstract int getMaxGuests();

    /**
     * Returns a short description of amenities included with this room category.
     */
    public abstract String getAmenities();

    /**
     * Calculates total room charge for the given number of nights.
     * Subclasses may override this method to apply category-specific pricing rules.
     *
     * @param nights number of nights (must be >= 1)
     * @return total price for the stay
     */
    public double calculatePrice(long nights) {
        if (nights <= 0) {
            throw new IllegalArgumentException("Number of nights must be at least 1.");
        }
        return nights * pricePerNight;
    }

    /**
     * Factory method to instantiate the proper Room subclass from a room type string.
     */
    public static Room createRoom(int roomNumber, String roomType, double pricePerNight, boolean available) {
        if (roomType == null) {
            throw new IllegalArgumentException("Room type cannot be null.");
        }
        String normalized = roomType.trim().toLowerCase();
        if (normalized.contains("standard")) {
            return new StandardRoom(roomNumber, pricePerNight, available);
        } else if (normalized.contains("deluxe")) {
            return new DeluxeRoom(roomNumber, pricePerNight, available);
        } else if (normalized.contains("suite")) {
            return new SuiteRoom(roomNumber, pricePerNight, available);
        }
        throw new IllegalArgumentException("Unknown room type: " + roomType);
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public void setPricePerNight(double pricePerNight) {
        if (pricePerNight <= 0) {
            throw new IllegalArgumentException("Price per night must be greater than zero.");
        }
        this.pricePerNight = pricePerNight;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public String getAvailabilityText() {
        return available ? "Available" : "Booked";
    }

    @Override
    public String toString() {
        return String.format("Room %d (%s) - INR %.2f/night [%s]",
                roomNumber, getRoomType(), pricePerNight, getAvailabilityText());
    }
}
