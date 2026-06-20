package com.airtribe.ridewise.model;

import java.util.Objects;

public final class Driver {
    private final String id;
    private final String name;
    private final Location currentLocation;
    private boolean available;
    private final VehicleType vehicleType;
    private int assignedRideCount;
    private int completedRideCount;

    public Driver(String id, String name, Location currentLocation, VehicleType vehicleType) {
        this.id = requireNonBlank(id, "Driver id");
        this.name = requireNonBlank(name, "Driver name");
        this.currentLocation = Objects.requireNonNull(currentLocation, "driver location must not be null");
        this.vehicleType = Objects.requireNonNull(vehicleType, "vehicle type must not be null");
        this.available = true;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Location getCurrentLocation() {
        return currentLocation;
    }

    public boolean isAvailable() {
        return available;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public int getAssignedRideCount() {
        return assignedRideCount;
    }

    public int getCompletedRideCount() {
        return completedRideCount;
    }

    public double distanceFrom(Location location) {
        return currentLocation.distanceTo(location);
    }

    public void assignRide() {
        if (!available) {
            throw new IllegalStateException("Driver " + id + " is already unavailable.");
        }
        available = false;
        assignedRideCount++;
    }

    public void completeRide() {
        if (available) {
            throw new IllegalStateException("Driver " + id + " does not have an active ride.");
        }
        available = true;
        completedRideCount++;
    }

    public void cancelAssignedRide() {
        if (available) {
            throw new IllegalStateException("Driver " + id + " does not have an assigned ride.");
        }
        available = true;
    }

    public void updateAvailability(boolean available) {
        this.available = available;
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }

    @Override
    public String toString() {
        return "Driver{id='" + id + "', name='" + name + "', location=" + currentLocation
                + ", available=" + available + ", vehicleType=" + vehicleType
                + ", assignedRideCount=" + assignedRideCount
                + ", completedRideCount=" + completedRideCount + "}";
    }
}
