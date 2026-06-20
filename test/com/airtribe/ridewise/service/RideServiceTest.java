package com.airtribe.ridewise.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.airtribe.ridewise.exception.NoDriverAvailableException;
import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.FareReceipt;
import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.Ride;
import com.airtribe.ridewise.model.RideStatus;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.model.VehicleType;
import com.airtribe.ridewise.strategy.DefaultFareStrategy;
import com.airtribe.ridewise.strategy.FareStrategy;
import com.airtribe.ridewise.strategy.NearestDriverStrategy;
import com.airtribe.ridewise.strategy.RideMatchingStrategy;
import com.airtribe.ridewise.util.IdGenerator;
import java.util.List;
import org.junit.jupiter.api.Test;

class RideServiceTest {
    @Test
    void requestRideAssignsDriverAndMarksDriverUnavailable() {
        TestContext context = testContext(new NearestDriverStrategy(), new DefaultFareStrategy());
        Rider rider = context.riderService.registerRider("Aadi", new Location(0, 0));
        Driver nearDriver = context.driverService.registerDriver("Driver A", new Location(1, 1), VehicleType.CAR);
        context.driverService.registerDriver("Driver B", new Location(10, 10), VehicleType.BIKE);

        Ride ride = context.rideService.requestRide(rider.getId(), 5);

        assertEquals("RIDE-1", ride.getId());
        assertEquals(RideStatus.ASSIGNED, ride.getStatus());
        assertEquals(nearDriver.getId(), ride.getDriverId());
        assertFalse(nearDriver.isAvailable());
        assertEquals(1, nearDriver.getAssignedRideCount());
        assertEquals(List.of(ride), context.rideService.listRides());
    }

    @Test
    void requestRideUsesInjectedMatchingStrategy() {
        RideMatchingStrategy chooseSecondDriver = (rider, drivers) -> drivers.get(1);
        TestContext context = testContext(chooseSecondDriver, new DefaultFareStrategy());
        Rider rider = context.riderService.registerRider("Aadi", new Location(0, 0));
        Driver firstDriver = context.driverService.registerDriver("Driver A", new Location(1, 1), VehicleType.CAR);
        Driver secondDriver = context.driverService.registerDriver("Driver B", new Location(100, 100), VehicleType.BIKE);

        Ride ride = context.rideService.requestRide(rider.getId(), 5);

        assertEquals(secondDriver.getId(), ride.getDriverId());
        assertTrue(firstDriver.isAvailable());
        assertFalse(secondDriver.isAvailable());
    }

    @Test
    void noDriverAvailableCancelsStoredRideAndThrowsCleanException() {
        TestContext context = testContext(new NearestDriverStrategy(), new DefaultFareStrategy());
        Rider rider = context.riderService.registerRider("Aadi", new Location(0, 0));

        NoDriverAvailableException exception = assertThrows(NoDriverAvailableException.class,
                () -> context.rideService.requestRide(rider.getId(), 3));

        assertEquals("RIDE-1", exception.getRideId());
        Ride cancelledRide = context.rideService.getRideById("RIDE-1");
        assertEquals(RideStatus.CANCELLED, cancelledRide.getStatus());
        assertEquals("N/A", cancelledRide.getDriverId());
        assertFalse(cancelledRide.hasFareReceipt());
    }

    @Test
    void completeRideUsesInjectedFareStrategyAndRestoresDriverAvailability() {
        FareStrategy fixedFare = ride -> 77.77;
        TestContext context = testContext(new NearestDriverStrategy(), fixedFare);
        Rider rider = context.riderService.registerRider("Aadi", new Location(0, 0));
        Driver driver = context.driverService.registerDriver("Driver A", new Location(1, 1), VehicleType.CAR);
        Ride ride = context.rideService.requestRide(rider.getId(), 5);

        FareReceipt receipt = context.rideService.completeRide(ride.getId());

        assertEquals(77.77, receipt.getAmount());
        assertEquals(RideStatus.COMPLETED, ride.getStatus());
        assertTrue(ride.hasFareReceipt());
        assertNotNull(receipt.getGeneratedAt());
        assertTrue(driver.isAvailable());
        assertEquals(1, driver.getCompletedRideCount());
    }

    @Test
    void completeRideRejectsCancelledCompletedAndUnknownRides() {
        TestContext context = testContext(new NearestDriverStrategy(), new DefaultFareStrategy());
        Rider rider = context.riderService.registerRider("Aadi", new Location(0, 0));
        Driver driver = context.driverService.registerDriver("Driver A", new Location(1, 1), VehicleType.CAR);
        Ride completedRide = context.rideService.requestRide(rider.getId(), 5);
        context.rideService.completeRide(completedRide.getId());

        assertThrows(IllegalStateException.class, () -> context.rideService.completeRide(completedRide.getId()));

        context.driverService.updateAvailability(driver.getId(), false);
        NoDriverAvailableException exception = assertThrows(NoDriverAvailableException.class,
                () -> context.rideService.requestRide(rider.getId(), 3));

        assertThrows(IllegalStateException.class, () -> context.rideService.completeRide(exception.getRideId()));
        assertThrows(IllegalArgumentException.class, () -> context.rideService.completeRide("RIDE-404"));
    }

    @Test
    void cancelAssignedRideRestoresDriverAvailability() {
        TestContext context = testContext(new NearestDriverStrategy(), new DefaultFareStrategy());
        Rider rider = context.riderService.registerRider("Aadi", new Location(0, 0));
        Driver driver = context.driverService.registerDriver("Driver A", new Location(1, 1), VehicleType.CAR);
        Ride ride = context.rideService.requestRide(rider.getId(), 5);

        context.rideService.cancelRide(ride.getId());

        assertEquals(RideStatus.CANCELLED, ride.getStatus());
        assertTrue(driver.isAvailable());
        assertEquals(1, driver.getAssignedRideCount());
        assertEquals(0, driver.getCompletedRideCount());
    }

    @Test
    void cancelRideRejectsCompletedAlreadyCancelledAndUnknownRides() {
        TestContext context = testContext(new NearestDriverStrategy(), new DefaultFareStrategy());
        Rider rider = context.riderService.registerRider("Aadi", new Location(0, 0));
        context.driverService.registerDriver("Driver A", new Location(1, 1), VehicleType.CAR);
        Ride completedRide = context.rideService.requestRide(rider.getId(), 5);
        context.rideService.completeRide(completedRide.getId());

        assertThrows(IllegalStateException.class, () -> context.rideService.cancelRide(completedRide.getId()));

        TestContext noDriverContext = testContext((requestRider, drivers) -> null, new DefaultFareStrategy());
        Rider noDriverRider = noDriverContext.riderService.registerRider("Aadi", new Location(0, 0));
        NoDriverAvailableException exception = assertThrows(NoDriverAvailableException.class,
                () -> noDriverContext.rideService.requestRide(noDriverRider.getId(), 2));

        assertThrows(IllegalStateException.class, () -> noDriverContext.rideService.cancelRide(exception.getRideId()));
        assertThrows(IllegalArgumentException.class, () -> context.rideService.cancelRide("RIDE-404"));
    }

    @Test
    void validatesRequestInputsAndListIsUnmodifiable() {
        TestContext context = testContext(new NearestDriverStrategy(), new DefaultFareStrategy());

        assertThrows(IllegalArgumentException.class, () -> context.rideService.requestRide("", 5));
        assertThrows(IllegalArgumentException.class, () -> context.rideService.requestRide("RIDER-404", 5));

        Rider rider = context.riderService.registerRider("Aadi", new Location(0, 0));

        assertThrows(IllegalArgumentException.class, () -> context.rideService.requestRide(rider.getId(), 0));
        assertThrows(IllegalArgumentException.class, () -> context.rideService.requestRide(rider.getId(), Double.NaN));
        assertThrows(UnsupportedOperationException.class, () -> context.rideService.listRides().clear());
    }

    @Test
    void constructorRequiresAllDependencies() {
        IdGenerator idGenerator = new IdGenerator();
        RiderService riderService = new RiderService(idGenerator);
        DriverService driverService = new DriverService(idGenerator);
        RideMatchingStrategy matchingStrategy = new NearestDriverStrategy();
        FareStrategy fareStrategy = new DefaultFareStrategy();

        assertThrows(NullPointerException.class,
                () -> new RideService(null, riderService, driverService, driverService, matchingStrategy, fareStrategy));
        assertThrows(NullPointerException.class,
                () -> new RideService(idGenerator, null, driverService, driverService, matchingStrategy, fareStrategy));
        assertThrows(NullPointerException.class,
                () -> new RideService(idGenerator, riderService, null, driverService, matchingStrategy, fareStrategy));
        assertThrows(NullPointerException.class,
                () -> new RideService(idGenerator, riderService, driverService, null, matchingStrategy, fareStrategy));
        assertThrows(NullPointerException.class,
                () -> new RideService(idGenerator, riderService, driverService, driverService, null, fareStrategy));
        assertThrows(NullPointerException.class,
                () -> new RideService(idGenerator, riderService, driverService, driverService, matchingStrategy, null));
    }

    private static TestContext testContext(RideMatchingStrategy matchingStrategy, FareStrategy fareStrategy) {
        IdGenerator idGenerator = new IdGenerator();
        RiderService riderService = new RiderService(idGenerator);
        DriverService driverService = new DriverService(idGenerator);
        RideService rideService = new RideService(
                idGenerator,
                riderService,
                driverService,
                driverService,
                matchingStrategy,
                fareStrategy);
        return new TestContext(riderService, driverService, rideService);
    }

    private static final class TestContext {
        private final RiderService riderService;
        private final DriverService driverService;
        private final RideService rideService;

        private TestContext(RiderService riderService, DriverService driverService, RideService rideService) {
            this.riderService = riderService;
            this.driverService = driverService;
            this.rideService = rideService;
        }
    }
}
