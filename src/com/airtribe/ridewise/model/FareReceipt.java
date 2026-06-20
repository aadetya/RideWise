package com.airtribe.ridewise.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public final class FareReceipt {
    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String rideId;
    private final double amount;
    private final LocalDateTime generatedAt;

    public FareReceipt(String rideId, double amount, LocalDateTime generatedAt) {
        if (rideId == null || rideId.trim().isEmpty()) {
            throw new IllegalArgumentException("Ride id must not be blank.");
        }
        if (!Double.isFinite(amount) || amount < 0) {
            throw new IllegalArgumentException("Fare amount must be a non-negative finite number.");
        }
        this.rideId = rideId.trim();
        this.amount = amount;
        this.generatedAt = Objects.requireNonNull(generatedAt, "generatedAt must not be null");
    }

    public String getRideId() {
        return rideId;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    @Override
    public String toString() {
        return String.format("FareReceipt{rideId='%s', amount=%.2f, generatedAt=%s}",
                rideId, amount, generatedAt.format(DISPLAY_FORMAT));
    }
}
