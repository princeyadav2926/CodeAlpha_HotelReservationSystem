package com.hotelreservation.model;

/**
 * Represents a Deluxe Room in the hotel.
 * Demonstrates Inheritance and Polymorphism by extending Room.
 */
public class DeluxeRoom extends Room {

    public static final String TYPE_NAME = "Deluxe Room";

    public DeluxeRoom(int roomNumber, double pricePerNight, boolean available) {
        super(roomNumber, pricePerNight, available);
    }

    @Override
    public String getRoomType() {
        return TYPE_NAME;
    }

    @Override
    public int getMaxGuests() {
        return 3;
    }

    @Override
    public String getAmenities() {
        return "King Bed, City View Balcony, Free Wi-Fi, Mini Fridge, Breakfast Included";
    }
}
