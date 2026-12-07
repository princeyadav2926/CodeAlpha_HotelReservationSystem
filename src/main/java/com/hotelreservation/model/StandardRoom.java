package com.hotelreservation.model;

/**
 * Represents a Standard Room in the hotel.
 * Demonstrates Inheritance and Polymorphism by extending Room.
 */
public class StandardRoom extends Room {

    public static final String TYPE_NAME = "Standard Room";

    public StandardRoom(int roomNumber, double pricePerNight, boolean available) {
        super(roomNumber, pricePerNight, available);
    }

    @Override
    public String getRoomType() {
        return TYPE_NAME;
    }

    @Override
    public int getMaxGuests() {
        return 2;
    }

    @Override
    public String getAmenities() {
        return "Queen Bed, Free Wi-Fi, AC, LED TV, Attached Bath";
    }
}
