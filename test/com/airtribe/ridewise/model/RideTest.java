package com.airtribe.ridewise.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class RideTest {
    @Test
    void newRideStartsRequestedWithoutDriverOrReceipt() {
        Ride ride = ride();

        assertEquals(RideStatus.REQUESTED, ride.getStatus());
        assertNull(ride.getDriver());
        assertFalse(ride.hasFareReceipt());
        assertEquals("N/A", ride.getDriverId());
        assertEquals("N/A", ride.getDriverName());
    }

    @Test
    void assignDriverMovesRideToAssigned() {
        Ride ride = ride();
        Driver driver = driver("DRIVER-1");

        ride.assignDriver(driver);

        assertEquals(RideStatus.ASSIGNED, ride.getStatus());
        assertEquals("DRIVER-1", ride.getDriverId());
        assertEquals(VehicleType.CAR, ride.getVehicleType());
    }

    @Test
    void completeAssignedRideAttachesReceipt() {
        Ride ride = ride();
        ride.assignDriver(driver("DRIVER-1"));
        FareReceipt receipt = new FareReceipt("RIDE-1", 120.50, LocalDateTime.now());

        ride.complete(receipt);

        assertEquals(RideStatus.COMPLETED, ride.getStatus());
        assertTrue(ride.hasFareReceipt());
        assertEquals(receipt, ride.getFareReceipt());
    }

    @Test
    void cancelRequestedOrAssignedRide() {
        Ride requestedRide = ride();
        requestedRide.cancel();
        assertEquals(RideStatus.CANCELLED, requestedRide.getStatus());

        Ride assignedRide = ride("RIDE-2");
        assignedRide.assignDriver(driver("DRIVER-1"));
        assignedRide.cancel();
        assertEquals(RideStatus.CANCELLED, assignedRide.getStatus());
    }

    @Test
    void rejectsIllegalTransitions() {
        Ride ride = ride();

        assertThrows(IllegalStateException.class, () -> ride.complete(new FareReceipt("RIDE-1", 10, LocalDateTime.now())));
        ride.cancel();
        assertThrows(IllegalStateException.class, () -> ride.assignDriver(driver("DRIVER-1")));
        assertThrows(IllegalStateException.class, ride::cancel);
    }

    @Test
    void completedRideCannotBeCancelledOrCompletedAgain() {
        Ride ride = ride();
        ride.assignDriver(driver("DRIVER-1"));
        ride.complete(new FareReceipt("RIDE-1", 100, LocalDateTime.now()));

        assertThrows(IllegalStateException.class, ride::cancel);
        assertThrows(IllegalStateException.class, () -> ride.complete(new FareReceipt("RIDE-1", 100, LocalDateTime.now())));
    }

    @Test
    void validatesReceiptRideIdDuringCompletion() {
        Ride ride = ride();
        ride.assignDriver(driver("DRIVER-1"));

        assertThrows(IllegalArgumentException.class,
                () -> ride.complete(new FareReceipt("OTHER-RIDE", 100, LocalDateTime.now())));
    }

    @Test
    void validatesConstructorInputs() {
        Rider rider = rider();

        assertThrows(IllegalArgumentException.class, () -> new Ride("", rider, 5));
        assertThrows(NullPointerException.class, () -> new Ride("RIDE-1", null, 5));
        assertThrows(IllegalArgumentException.class, () -> new Ride("RIDE-1", rider, 0));
        assertThrows(IllegalArgumentException.class, () -> new Ride("RIDE-1", rider, Double.NaN));
    }

    @Test
    void getVehicleTypeRequiresAssignedDriver() {
        Ride ride = ride();

        assertThrows(IllegalStateException.class, ride::getVehicleType);
    }

    private static Ride ride() {
        return ride("RIDE-1");
    }

    private static Ride ride(String id) {
        return new Ride(id, rider(), 5);
    }

    private static Rider rider() {
        return new Rider("RIDER-1", "Aadi", new Location(0, 0));
    }

    private static Driver driver(String id) {
        return new Driver(id, "Driver", new Location(1, 1), VehicleType.CAR);
    }
}
