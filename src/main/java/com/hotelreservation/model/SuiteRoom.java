package com.hotelreservation.model;

/**
 * Represents a luxury Suite Room in the hotel.
 * Demonstrates Inheritance and Polymorphism by extending Room.
 */
public class SuiteRoom extends Room {

    public static final String TYPE_NAME = "Suite Room";

    public SuiteRoom(int roomNumber, double pricePerNight, boolean available) {
        super(roomNumber, pricePerNight, available);
    }

    @Override
    public String getRoomType() {
        return TYPE_NAME;
    }

    @Override
    public int getMaxGuests() {
        return 5;
    }

    @Override
    public String getAmenities() {
        return "Master King Bed + Living Lounge, Bathtub, Wi-Fi, Mini Bar, Complimentary Dining";
    }
}
