package com.hotelreservation.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a simulated payment transaction for a hotel reservation.
 * Supports Cash, UPI, and Card payment methods with Pending, Successful, and Failed statuses.
 */
public class Payment {

    public enum PaymentMethod {
        CASH("Cash Payment"),
        UPI("UPI Payment"),
        CARD("Card Payment");

        private final String displayName;

        PaymentMethod(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }

        public static PaymentMethod fromString(String value) {
            if (value == null) {
                throw new IllegalArgumentException("Payment method cannot be null.");
            }
            String v = value.trim().toUpperCase();
            for (PaymentMethod m : values()) {
                if (m.name().equals(v) || m.displayName.equalsIgnoreCase(value.trim())) {
                    return m;
                }
            }
            throw new IllegalArgumentException("Unknown payment method: " + value);
        }
    }

    public enum PaymentStatus {
        PENDING("Pending"),
        SUCCESSFUL("Successful"),
        FAILED("Failed");

        private final String displayName;

        PaymentStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }

        public static PaymentStatus fromString(String value) {
            if (value == null) {
                throw new IllegalArgumentException("Payment status cannot be null.");
            }
            String v = value.trim().toUpperCase();
            for (PaymentStatus s : values()) {
                if (s.name().equals(v) || s.displayName.equalsIgnoreCase(value.trim())) {
                    return s;
                }
            }
            throw new IllegalArgumentException("Unknown payment status: " + value);
        }
    }

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String paymentId;
    private final String bookingId;
    private final double amount;
    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;
    private String referenceDetails;
    private LocalDateTime paymentDate;

    public Payment(String paymentId, String bookingId, double amount,
                   PaymentMethod paymentMethod, PaymentStatus paymentStatus,
                   String referenceDetails, LocalDateTime paymentDate) {
        if (paymentId == null || paymentId.isBlank()) {
            throw new IllegalArgumentException("Payment ID cannot be empty.");
        }
        if (bookingId == null || bookingId.isBlank()) {
            throw new IllegalArgumentException("Booking ID cannot be empty.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }
        this.paymentId = paymentId.trim();
        this.bookingId = bookingId.trim();
        this.amount = amount;
        this.paymentMethod = paymentMethod != null ? paymentMethod : PaymentMethod.CASH;
        this.paymentStatus = paymentStatus != null ? paymentStatus : PaymentStatus.PENDING;
        this.referenceDetails = (referenceDetails == null || referenceDetails.isBlank())
                ? "Simulated transaction"
                : referenceDetails.trim();
        this.paymentDate = paymentDate != null ? paymentDate : LocalDateTime.now();
    }

    /**
     * Simulates completing this payment successfully.
     */
    public void markSuccessful(PaymentMethod method, String details) {
        if (method != null) {
            this.paymentMethod = method;
        }
        if (details != null && !details.isBlank()) {
            this.referenceDetails = details.trim();
        }
        this.paymentStatus = PaymentStatus.SUCCESSFUL;
        this.paymentDate = LocalDateTime.now();
    }

    /**
     * Marks this payment as pending (e.g., pay at check-in).
     */
    public void markPending() {
        this.paymentStatus = PaymentStatus.PENDING;
        this.paymentDate = LocalDateTime.now();
    }

    /**
     * Simulates a failed payment attempt with a reason.
     */
    public void markFailed(String reason) {
        this.paymentStatus = PaymentStatus.FAILED;
        if (reason != null && !reason.isBlank()) {
            this.referenceDetails = reason.trim();
        }
        this.paymentDate = LocalDateTime.now();
    }

    public String getPaymentId() {
        return paymentId;
    }

    public String getBookingId() {
        return bookingId;
    }

    public double getAmount() {
        return amount;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getReferenceDetails() {
        return referenceDetails;
    }

    public void setReferenceDetails(String referenceDetails) {
        this.referenceDetails = referenceDetails;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public String getFormattedPaymentDate() {
        return paymentDate.format(FORMATTER);
    }

    @Override
    public String toString() {
        return String.format("%s | %s | INR %.2f | %s",
                paymentId, paymentMethod.getDisplayName(), amount, paymentStatus.getDisplayName());
    }
}
