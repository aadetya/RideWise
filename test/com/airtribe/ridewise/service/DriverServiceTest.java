package com.airtribe.ridewise.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.VehicleType;
import com.airtribe.ridewise.util.IdGenerator;
import java.util.List;
import org.junit.jupiter.api.Test;

class DriverServiceTest {
    @Test
    void registersAndListsDrivers() {
        DriverService driverService = new DriverService(new IdGenerator());

        Driver driver = driverService.registerDriver("Driver A", new Location(1, 1), VehicleType.CAR);

        assertEquals("DRIVER-1", driver.getId());
        assertEquals(driver, driverService.getDriverById("DRIVER-1"));
        assertEquals(List.of(driver), driverService.listDrivers());
        assertEquals(List.of(driver), driverService.listAvailableDrivers());
    }

    @Test
    void listMethodsReturnUnmodifiableCopies() {
        DriverService driverService = new DriverService(new IdGenerator());
        driverService.registerDriver("Driver A", new Location(1, 1), VehicleType.CAR);

        assertThrows(UnsupportedOperationException.class, () -> driverService.listDrivers().clear());
        assertThrows(UnsupportedOperationException.class, () -> driverService.listAvailableDrivers().clear());
    }

    @Test
    void assignmentCompletionAndCancellationUpdateAvailabilityAndCounts() {
        DriverService driverService = new DriverService(new IdGenerator());
        Driver driver = driverService.registerDriver("Driver A", new Location(1, 1), VehicleType.CAR);

        driverService.markDriverAssigned(driver.getId());
        assertFalse(driver.isAvailable());
        assertEquals(1, driver.getAssignedRideCount());

        driverService.markDriverCompleted(driver.getId());
        assertTrue(driver.isAvailable());
        assertEquals(1, driver.getCompletedRideCount());

        driverService.markDriverAssigned(driver.getId());
        driverService.markDriverAvailableAfterCancellation(driver.getId());
        assertTrue(driver.isAvailable());
        assertEquals(2, driver.getAssignedRideCount());
        assertEquals(1, driver.getCompletedRideCount());
    }

    @Test
    void updateAvailabilityChangesAvailability() {
        DriverService driverService = new DriverService(new IdGenerator());
        Driver driver = driverService.registerDriver("Driver A", new Location(1, 1), VehicleType.CAR);

        driverService.updateAvailability(driver.getId(), false);

        assertFalse(driver.isAvailable());
        assertEquals(List.of(), driverService.listAvailableDrivers());
    }

    @Test
    void validatesDriverIds() {
        DriverService driverService = new DriverService(new IdGenerator());

        assertThrows(IllegalArgumentException.class, () -> driverService.getDriverById(""));
        assertThrows(IllegalArgumentException.class, () -> driverService.getDriverById("DRIVER-404"));
        assertThrows(IllegalArgumentException.class, () -> driverService.markDriverAssigned("DRIVER-404"));
    }
}
