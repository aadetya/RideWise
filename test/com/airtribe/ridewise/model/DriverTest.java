package com.airtribe.ridewise.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DriverTest {
    @Test
    void newDriverStartsAvailableWithZeroCounts() {
        Driver driver = driver("DRIVER-1");

        assertTrue(driver.isAvailable());
        assertEquals(0, driver.getAssignedRideCount());
        assertEquals(0, driver.getCompletedRideCount());
    }

    @Test
    void assignRideMarksUnavailableAndIncrementsAssignedCount() {
        Driver driver = driver("DRIVER-1");

        driver.assignRide();

        assertFalse(driver.isAvailable());
        assertEquals(1, driver.getAssignedRideCount());
        assertEquals(0, driver.getCompletedRideCount());
    }

    @Test
    void completeRideMarksAvailableAndIncrementsCompletedCount() {
        Driver driver = driver("DRIVER-1");

        driver.assignRide();
        driver.completeRide();

        assertTrue(driver.isAvailable());
        assertEquals(1, driver.getAssignedRideCount());
        assertEquals(1, driver.getCompletedRideCount());
    }

    @Test
    void cancelAssignedRideMarksAvailableWithoutCompleting() {
        Driver driver = driver("DRIVER-1");

        driver.assignRide();
        driver.cancelAssignedRide();

        assertTrue(driver.isAvailable());
        assertEquals(1, driver.getAssignedRideCount());
        assertEquals(0, driver.getCompletedRideCount());
    }

    @Test
    void rejectsInvalidStateChanges() {
        Driver driver = driver("DRIVER-1");

        assertThrows(IllegalStateException.class, driver::completeRide);
        assertThrows(IllegalStateException.class, driver::cancelAssignedRide);

        driver.assignRide();

        assertThrows(IllegalStateException.class, driver::assignRide);
    }

    @Test
    void updateAvailabilityIsControlledToDriverState() {
        Driver driver = driver("DRIVER-1");

        driver.updateAvailability(false);

        assertFalse(driver.isAvailable());
    }

    @Test
    void constructorValidatesInputs() {
        Location location = new Location(0, 0);

        assertThrows(IllegalArgumentException.class, () -> new Driver("", "Driver", location, VehicleType.CAR));
        assertThrows(IllegalArgumentException.class, () -> new Driver("DRIVER-1", "", location, VehicleType.CAR));
        assertThrows(NullPointerException.class, () -> new Driver("DRIVER-1", "Driver", null, VehicleType.CAR));
        assertThrows(NullPointerException.class, () -> new Driver("DRIVER-1", "Driver", location, null));
    }

    @Test
    void distanceFromUsesCurrentLocation() {
        Driver driver = new Driver("DRIVER-1", "Driver", new Location(1, 1), VehicleType.CAR);

        assertEquals(5.0, driver.distanceFrom(new Location(4, 5)));
    }

    private static Driver driver(String id) {
        return new Driver(id, "Driver", new Location(0, 0), VehicleType.CAR);
    }
}
