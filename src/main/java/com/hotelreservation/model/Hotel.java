package com.hotelreservation.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Represents the Hotel entity containing its metadata and room inventory.
 */
public class Hotel {

    private final String hotelName;
    private final String address;
    private final List<Room> rooms;

    public Hotel(String hotelName, String address) {
        this.hotelName = hotelName;
        this.address = address;
        this.rooms = new ArrayList<>();
    }

    /**
     * Populates default sample rooms across Standard, Deluxe, and Suite categories.
     */
    public void initializeSampleRooms() {
        rooms.clear();
        // Standard Rooms (Floor 1)
        rooms.add(new StandardRoom(101, 2000.00, true));
        rooms.add(new StandardRoom(102, 2000.00, true));
        rooms.add(new StandardRoom(103, 2200.00, true));
        rooms.add(new StandardRoom(104, 2200.00, true));

        // Deluxe Rooms (Floor 2)
        rooms.add(new DeluxeRoom(201, 3500.00, true));
        rooms.add(new DeluxeRoom(202, 3500.00, true));
        rooms.add(new DeluxeRoom(203, 3800.00, true));
        rooms.add(new DeluxeRoom(204, 3800.00, true));

        // Suite Rooms (Floor 3)
        rooms.add(new SuiteRoom(301, 6000.00, true));
        rooms.add(new SuiteRoom(302, 6500.00, true));
        rooms.add(new SuiteRoom(303, 7000.00, true));
    }

    public void addRoom(Room room) {
        if (room != null && findRoomByNumber(room.getRoomNumber()) == null) {
            rooms.add(room);
            rooms.sort(Comparator.comparingInt(Room::getRoomNumber));
        }
    }

    public void setRooms(List<Room> loadedRooms) {
        rooms.clear();
        if (loadedRooms != null) {
            rooms.addAll(loadedRooms);
            rooms.sort(Comparator.comparingInt(Room::getRoomNumber));
        }
    }

    public Room findRoomByNumber(int roomNumber) {
        for (Room room : rooms) {
            if (room.getRoomNumber() == roomNumber) {
                return room;
            }
        }
        return null;
    }

    public List<Room> getAllRooms() {
        return Collections.unmodifiableList(rooms);
    }

    public List<Room> getRoomsByCategory(String category) {
        if (category == null || category.isBlank() || category.equalsIgnoreCase("All")) {
            return getAllRooms();
        }
        List<Room> filtered = new ArrayList<>();
        for (Room room : rooms) {
            if (room.getRoomType().equalsIgnoreCase(category.trim())) {
                filtered.add(room);
            }
        }
        return filtered;
    }

    public String getHotelName() {
        return hotelName;
    }

    public String getAddress() {
        return address;
    }
}
