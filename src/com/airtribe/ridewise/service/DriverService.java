package com.airtribe.ridewise.service;

import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.VehicleType;
import com.airtribe.ridewise.util.IdGenerator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public final class DriverService implements AvailableDriverProvider, DriverAssignmentManager {
    private static final String DRIVER_PREFIX = "DRIVER";

    private final Map<String, Driver> drivers = new LinkedHashMap<>();
    private final IdGenerator idGenerator;

    public DriverService(IdGenerator idGenerator) {
        this.idGenerator = Objects.requireNonNull(idGenerator, "id generator must not be null");
    }

    /**
     * Registers an available driver with a generated id and stores it in memory.
     */
    public Driver registerDriver(String name, Location currentLocation, VehicleType vehicleType) {
        String id = idGenerator.generateId(DRIVER_PREFIX);
        Driver driver = new Driver(id, name, currentLocation, vehicleType);
        drivers.put(id, driver);
        return driver;
    }

    public Driver getDriverById(String driverId) {
        String id = requireNonBlank(driverId, "Driver id");
        Driver driver = drivers.get(id);
        if (driver == null) {
            throw new IllegalArgumentException("No driver found for id " + id + ".");
        }
        return driver;
    }

    @Override
    public List<Driver> listAvailableDrivers() {
        List<Driver> availableDrivers = drivers.values().stream()
                .filter(Driver::isAvailable)
                .collect(Collectors.toList());
        return Collections.unmodifiableList(availableDrivers);
    }

    public List<Driver> listDrivers() {
        return Collections.unmodifiableList(new ArrayList<>(drivers.values()));
    }

    public void updateAvailability(String driverId, boolean available) {
        getDriverById(driverId).updateAvailability(available);
    }

    @Override
    public void markDriverAssigned(String driverId) {
        getDriverById(driverId).assignRide();
    }

    @Override
    public void markDriverCompleted(String driverId) {
        getDriverById(driverId).completeRide();
    }

    @Override
    public void markDriverAvailableAfterCancellation(String driverId) {
        getDriverById(driverId).cancelAssignedRide();
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }
}
