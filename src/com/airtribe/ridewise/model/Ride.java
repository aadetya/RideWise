package com.airtribe.ridewise.model;

import java.util.Objects;

public final class Ride {
    private final String id;
    private final Rider rider;
    private Driver driver;
    private final double distance;
    private RideStatus status;
    private FareReceipt fareReceipt;

    public Ride(String id, Rider rider, double distance) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Ride id must not be blank.");
        }
        if (!Double.isFinite(distance) || distance <= 0) {
            throw new IllegalArgumentException("Ride distance must be greater than zero.");
        }
        this.id = id.trim();
        this.rider = Objects.requireNonNull(rider, "rider must not be null");
        this.distance = distance;
        this.status = RideStatus.REQUESTED;
    }

    public String getId() {
        return id;
    }

    public Rider getRider() {
        return rider;
    }

    public Driver getDriver() {
        return driver;
    }

    public double getDistance() {
        return distance;
    }

    public RideStatus getStatus() {
        return status;
    }

    public String getRiderId() {
        return rider.getId();
    }

    public String getRiderName() {
        return rider.getName();
    }

    public String getDriverId() {
        return driver == null ? "N/A" : driver.getId();
    }

    public String getDriverName() {
        return driver == null ? "N/A" : driver.getName();
    }

    public VehicleType getVehicleType() {
        if (driver == null) {
            throw new IllegalStateException("Ride " + id + " does not have an assigned driver.");
        }
        return driver.getVehicleType();
    }

    public boolean hasFareReceipt() {
        return fareReceipt != null;
    }

    public FareReceipt getFareReceipt() {
        return fareReceipt;
    }

    public void assignDriver(Driver selectedDriver) {
        Objects.requireNonNull(selectedDriver, "driver must not be null");
        if (status != RideStatus.REQUESTED) {
            throw new IllegalStateException("Only requested rides can be assigned.");
        }
        driver = selectedDriver;
        status = RideStatus.ASSIGNED;
    }

    public void complete(FareReceipt receipt) {
        Objects.requireNonNull(receipt, "fare receipt must not be null");
        if (status != RideStatus.ASSIGNED) {
            throw new IllegalStateException("Only assigned rides can be completed.");
        }
        if (!id.equals(receipt.getRideId())) {
            throw new IllegalArgumentException("Fare receipt ride id must match the ride.");
        }
        fareReceipt = receipt;
        status = RideStatus.COMPLETED;
    }

    public void cancel() {
        if (status == RideStatus.COMPLETED) {
            throw new IllegalStateException("Completed rides cannot be cancelled.");
        }
        if (status == RideStatus.CANCELLED) {
            throw new IllegalStateException("Ride " + id + " is already cancelled.");
        }
        status = RideStatus.CANCELLED;
    }

    @Override
    public String toString() {
        String receiptText = hasFareReceipt() ? String.format("%.2f", fareReceipt.getAmount()) : "N/A";
        return "Ride{id='" + id + "', rider=" + getRiderId() + "/" + getRiderName()
                + ", driver=" + getDriverId() + "/" + getDriverName()
                + ", distance=" + String.format("%.2f", distance)
                + ", status=" + status + ", fare=" + receiptText + "}";
    }
}
