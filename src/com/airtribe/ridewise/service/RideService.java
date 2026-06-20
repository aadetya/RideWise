package com.airtribe.ridewise.service;

import com.airtribe.ridewise.exception.NoDriverAvailableException;
import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.FareReceipt;
import com.airtribe.ridewise.model.Ride;
import com.airtribe.ridewise.model.RideStatus;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.strategy.FareStrategy;
import com.airtribe.ridewise.strategy.RideMatchingStrategy;
import com.airtribe.ridewise.util.IdGenerator;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class RideService {
    private static final String RIDE_PREFIX = "RIDE";

    private final Map<String, Ride> rides = new LinkedHashMap<>();
    private final IdGenerator idGenerator;
    private final RiderQueryService riderQueryService;
    private final AvailableDriverProvider availableDriverProvider;
    private final DriverAssignmentManager driverAssignmentManager;
    private final RideMatchingStrategy rideMatchingStrategy;
    private final FareStrategy fareStrategy;

    public RideService(
            IdGenerator idGenerator,
            RiderQueryService riderQueryService,
            AvailableDriverProvider availableDriverProvider,
            DriverAssignmentManager driverAssignmentManager,
            RideMatchingStrategy rideMatchingStrategy,
            FareStrategy fareStrategy) {
        this.idGenerator = Objects.requireNonNull(idGenerator, "id generator must not be null");
        this.riderQueryService = Objects.requireNonNull(riderQueryService, "rider query service must not be null");
        this.availableDriverProvider = Objects.requireNonNull(availableDriverProvider, "driver provider must not be null");
        this.driverAssignmentManager = Objects.requireNonNull(driverAssignmentManager, "driver assignment manager must not be null");
        this.rideMatchingStrategy = Objects.requireNonNull(rideMatchingStrategy, "ride matching strategy must not be null");
        this.fareStrategy = Objects.requireNonNull(fareStrategy, "fare strategy must not be null");
    }

    /**
     * Creates a ride, asks the injected matching strategy for a driver, and keeps failed requests in history.
     */
    public Ride requestRide(String riderId, double distance) {
        String validRiderId = requireNonBlank(riderId, "Rider id");
        validateDistance(distance);

        Rider rider = riderQueryService.getRiderById(validRiderId);
        Ride ride = new Ride(idGenerator.generateId(RIDE_PREFIX), rider, distance);
        rides.put(ride.getId(), ride);

        List<Driver> availableDrivers = availableDriverProvider.listAvailableDrivers();
        Driver selectedDriver = rideMatchingStrategy.findDriver(rider, availableDrivers);
        if (selectedDriver == null) {
            ride.cancel();
            throw new NoDriverAvailableException(ride.getId(),
                    "No available driver could be assigned to ride " + ride.getId() + ".");
        }

        ride.assignDriver(selectedDriver);
        driverAssignmentManager.markDriverAssigned(selectedDriver.getId());
        return ride;
    }

    /**
     * Completes an assigned ride and attaches the generated fare receipt to the ride.
     */
    public FareReceipt completeRide(String rideId) {
        Ride ride = getRideById(rideId);
        if (ride.getStatus() != RideStatus.ASSIGNED) {
            throw new IllegalStateException("Only assigned rides can be completed. Current status: " + ride.getStatus() + ".");
        }

        double fare = fareStrategy.calculateFare(ride);
        FareReceipt receipt = new FareReceipt(ride.getId(), fare, LocalDateTime.now());
        ride.complete(receipt);
        driverAssignmentManager.markDriverCompleted(ride.getDriverId());
        return receipt;
    }

    public void cancelRide(String rideId) {
        Ride ride = getRideById(rideId);
        if (ride.getStatus() == RideStatus.COMPLETED) {
            throw new IllegalStateException("Completed rides cannot be cancelled.");
        }
        if (ride.getStatus() == RideStatus.ASSIGNED) {
            driverAssignmentManager.markDriverAvailableAfterCancellation(ride.getDriverId());
        }
        ride.cancel();
    }

    public List<Ride> listRides() {
        return Collections.unmodifiableList(new ArrayList<>(rides.values()));
    }

    public Ride getRideById(String rideId) {
        String id = requireNonBlank(rideId, "Ride id");
        Ride ride = rides.get(id);
        if (ride == null) {
            throw new IllegalArgumentException("No ride found for id " + id + ".");
        }
        return ride;
    }

    private static void validateDistance(double distance) {
        if (!Double.isFinite(distance) || distance <= 0) {
            throw new IllegalArgumentException("Ride distance must be greater than zero.");
        }
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }
}
