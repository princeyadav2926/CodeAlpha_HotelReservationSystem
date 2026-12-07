package com.hotelreservation.storage;

import com.hotelreservation.model.Customer;
import com.hotelreservation.model.Payment;
import com.hotelreservation.model.Reservation;
import com.hotelreservation.model.Room;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles reading and writing Hotel Reservation data using Java File I/O (CSV files).
 * Saves rooms, customers, payments, and reservations inside the 'data' directory.
 */
public class FileManager {

    private final Path dataDirectory;
    private final Path roomsFile;
    private final Path customersFile;
    private final Path paymentsFile;
    private final Path reservationsFile;

    public FileManager() {
        this(Paths.get("data"));
    }

    public FileManager(Path dataDirectory) {
        this.dataDirectory = dataDirectory;
        this.roomsFile = dataDirectory.resolve("rooms.csv");
        this.customersFile = dataDirectory.resolve("customers.csv");
        this.paymentsFile = dataDirectory.resolve("payments.csv");
        this.reservationsFile = dataDirectory.resolve("reservations.csv");
        ensureDataDirectoryExists();
    }

    private void ensureDataDirectoryExists() {
        try {
            if (!Files.exists(dataDirectory)) {
                Files.createDirectories(dataDirectory);
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not create data directory: " + dataDirectory, e);
        }
    }

    public boolean hasRoomsFile() {
        return Files.exists(roomsFile);
    }

    // ==================== SAVE METHODS ====================

    public void saveRooms(List<Room> rooms) {
        ensureDataDirectoryExists();
        try (BufferedWriter writer = Files.newBufferedWriter(roomsFile, StandardCharsets.UTF_8)) {
            writer.write("roomNumber,roomType,pricePerNight,available");
            writer.newLine();
            for (Room room : rooms) {
                writer.write(joinCsv(
                        String.valueOf(room.getRoomNumber()),
                        room.getRoomType(),
                        String.valueOf(room.getPricePerNight()),
                        String.valueOf(room.isAvailable())
                ));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to save rooms to " + roomsFile, e);
        }
    }

    public void saveCustomers(List<Customer> customers) {
        ensureDataDirectoryExists();
        try (BufferedWriter writer = Files.newBufferedWriter(customersFile, StandardCharsets.UTF_8)) {
            writer.write("customerId,name,phoneNumber");
            writer.newLine();
            for (Customer customer : customers) {
                writer.write(joinCsv(
                        customer.getCustomerId(),
                        customer.getName(),
                        customer.getPhoneNumber()
                ));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to save customers to " + customersFile, e);
        }
    }

    public void savePayments(List<Payment> payments) {
        ensureDataDirectoryExists();
        try (BufferedWriter writer = Files.newBufferedWriter(paymentsFile, StandardCharsets.UTF_8)) {
            writer.write("paymentId,bookingId,amount,paymentMethod,paymentStatus,referenceDetails,paymentDate");
            writer.newLine();
            for (Payment payment : payments) {
                writer.write(joinCsv(
                        payment.getPaymentId(),
                        payment.getBookingId(),
                        String.valueOf(payment.getAmount()),
                        payment.getPaymentMethod().name(),
                        payment.getPaymentStatus().name(),
                        payment.getReferenceDetails(),
                        payment.getPaymentDate().toString()
                ));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to save payments to " + paymentsFile, e);
        }
    }

    public void saveReservations(List<Reservation> reservations) {
        ensureDataDirectoryExists();
        try (BufferedWriter writer = Files.newBufferedWriter(reservationsFile, StandardCharsets.UTF_8)) {
            writer.write("bookingId,customerId,roomNumber,checkInDate,checkOutDate,numberOfGuests,totalAmount,paymentId,bookingStatus,createdAt");
            writer.newLine();
            for (Reservation res : reservations) {
                writer.write(joinCsv(
                        res.getBookingId(),
                        res.getCustomer().getCustomerId(),
                        String.valueOf(res.getRoom().getRoomNumber()),
                        res.getCheckInDate().toString(),
                        res.getCheckOutDate().toString(),
                        String.valueOf(res.getNumberOfGuests()),
                        String.valueOf(res.getTotalAmount()),
                        res.getPayment() != null ? res.getPayment().getPaymentId() : "",
                        res.getBookingStatus().name(),
                        res.getCreatedAt().toString()
                ));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to save reservations to " + reservationsFile, e);
        }
    }

    // ==================== LOAD METHODS ====================

    public List<Room> loadRooms() {
        List<Room> rooms = new ArrayList<>();
        if (!Files.exists(roomsFile)) {
            return rooms;
        }
        try (BufferedReader reader = Files.newBufferedReader(roomsFile, StandardCharsets.UTF_8)) {
            String line = reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                List<String> cols = parseCsvLine(line);
                if (cols.size() < 4) {
                    continue;
                }
                int roomNumber = Integer.parseInt(cols.get(0).trim());
                String roomType = cols.get(1).trim();
                double price = Double.parseDouble(cols.get(2).trim());
                boolean available = Boolean.parseBoolean(cols.get(3).trim());
                rooms.add(Room.createRoom(roomNumber, roomType, price, available));
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load rooms from " + roomsFile, e);
        }
        return rooms;
    }

    public List<Customer> loadCustomers() {
        List<Customer> customers = new ArrayList<>();
        if (!Files.exists(customersFile)) {
            return customers;
        }
        try (BufferedReader reader = Files.newBufferedReader(customersFile, StandardCharsets.UTF_8)) {
            String line = reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                List<String> cols = parseCsvLine(line);
                if (cols.size() < 3) {
                    continue;
                }
                customers.add(new Customer(cols.get(0), cols.get(1), cols.get(2)));
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load customers from " + customersFile, e);
        }
        return customers;
    }

    public List<Payment> loadPayments() {
        List<Payment> payments = new ArrayList<>();
        if (!Files.exists(paymentsFile)) {
            return payments;
        }
        try (BufferedReader reader = Files.newBufferedReader(paymentsFile, StandardCharsets.UTF_8)) {
            String line = reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                List<String> cols = parseCsvLine(line);
                if (cols.size() < 7) {
                    continue;
                }
                String paymentId = cols.get(0);
                String bookingId = cols.get(1);
                double amount = Double.parseDouble(cols.get(2).trim());
                Payment.PaymentMethod method = Payment.PaymentMethod.fromString(cols.get(3));
                Payment.PaymentStatus status = Payment.PaymentStatus.fromString(cols.get(4));
                String details = cols.get(5);
                LocalDateTime dateTime = LocalDateTime.parse(cols.get(6).trim());
                payments.add(new Payment(paymentId, bookingId, amount, method, status, details, dateTime));
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load payments from " + paymentsFile, e);
        }
        return payments;
    }

    public List<Reservation> loadReservations(List<Room> rooms, List<Customer> customers, List<Payment> payments) {
        List<Reservation> reservations = new ArrayList<>();
        if (!Files.exists(reservationsFile)) {
            return reservations;
        }

        Map<Integer, Room> roomMap = new LinkedHashMap<>();
        for (Room r : rooms) {
            roomMap.put(r.getRoomNumber(), r);
        }
        Map<String, Customer> customerMap = new LinkedHashMap<>();
        for (Customer c : customers) {
            customerMap.put(c.getCustomerId(), c);
        }
        Map<String, Payment> paymentMap = new LinkedHashMap<>();
        for (Payment p : payments) {
            paymentMap.put(p.getPaymentId(), p);
        }

        try (BufferedReader reader = Files.newBufferedReader(reservationsFile, StandardCharsets.UTF_8)) {
            String line = reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                List<String> cols = parseCsvLine(line);
                if (cols.size() < 10) {
                    continue;
                }
                String bookingId = cols.get(0);
                String customerId = cols.get(1);
                int roomNumber = Integer.parseInt(cols.get(2).trim());
                LocalDate checkIn = LocalDate.parse(cols.get(3).trim());
                LocalDate checkOut = LocalDate.parse(cols.get(4).trim());
                int guests = Integer.parseInt(cols.get(5).trim());
                double totalAmount = Double.parseDouble(cols.get(6).trim());
                String paymentId = cols.get(7).trim();
                Reservation.BookingStatus status = Reservation.BookingStatus.fromString(cols.get(8));
                LocalDateTime createdAt = LocalDateTime.parse(cols.get(9).trim());

                Customer customer = customerMap.get(customerId);
                Room room = roomMap.get(roomNumber);
                Payment payment = paymentId.isEmpty() ? null : paymentMap.get(paymentId);

                if (customer != null && room != null) {
                    reservations.add(new Reservation(
                            bookingId, customer, room, checkIn, checkOut,
                            guests, totalAmount, payment, status, createdAt
                    ));
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load reservations from " + reservationsFile, e);
        }
        return reservations;
    }

    // ==================== CSV HELPERS ====================

    private static String joinCsv(String... fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escapeCsv(fields[i]));
        }
        return sb.toString();
    }

    private static String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuotes = value.contains(",") || value.contains("\"")
                || value.contains("\n") || value.contains("\r");
        if (!needsQuotes) {
            return value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private static List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(ch);
                }
            } else {
                if (ch == '"') {
                    inQuotes = true;
                } else if (ch == ',') {
                    fields.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(ch);
                }
            }
        }
        fields.add(current.toString());
        return fields;
    }

    public Path getDataDirectory() {
        return dataDirectory;
    }
}
