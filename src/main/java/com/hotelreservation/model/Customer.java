package com.hotelreservation.model;

/**
 * Represents a hotel customer with validated contact details.
 * Demonstrates Encapsulation with private fields and validation methods.
 */
public class Customer {

    private final String customerId;
    private String name;
    private String phoneNumber;

    public Customer(String customerId, String name, String phoneNumber) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Customer ID cannot be empty.");
        }
        this.customerId = customerId.trim();
        setName(name);
        setPhoneNumber(phoneNumber);
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        String trimmed = name.trim();
        if (trimmed.length() < 2) {
            throw new IllegalArgumentException("Customer name must be at least 2 characters.");
        }
        this.name = trimmed;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        String normalized = normalizePhone(phoneNumber);
        if (!isValidPhone(normalized)) {
            throw new IllegalArgumentException(
                    "Invalid phone number. Please enter a 10 to 15 digit number (optional leading +).");
        }
        this.phoneNumber = normalized;
    }

    /**
     * Strips spaces, hyphens, and parentheses from a phone input string.
     */
    public static String normalizePhone(String rawPhone) {
        if (rawPhone == null) {
            return "";
        }
        return rawPhone.trim().replaceAll("[\\s\\-()]", "");
    }

    /**
     * Validates that a normalized phone number has 10-15 digits and optional leading '+'.
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return false;
        }
        String normalized = normalizePhone(phone);
        return normalized.matches("^[+]?[0-9]{10,15}$");
    }

    @Override
    public String toString() {
        return name + " (" + phoneNumber + ")";
    }
}
