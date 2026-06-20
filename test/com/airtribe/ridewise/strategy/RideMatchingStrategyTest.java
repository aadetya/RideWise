package com.airtribe.ridewise.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.model.VehicleType;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class RideMatchingStrategyTest {
    @Test
    void nearestStrategySelectsClosestAvailableDriver() {
        Rider rider = riderAt(0, 0);
        Driver nearDriver = driver("DRIVER-1", 1, 1);
        Driver farDriver = driver("DRIVER-2", 10, 10);

        Driver selected = new NearestDriverStrategy().findDriver(rider, List.of(farDriver, nearDriver));

        assertEquals(nearDriver, selected);
    }

    @Test
    void nearestStrategyIgnoresUnavailableDrivers() {
        Rider rider = riderAt(0, 0);
        Driver unavailableNearDriver = driver("DRIVER-1", 1, 1);
        unavailableNearDriver.assignRide();
        Driver availableFarDriver = driver("DRIVER-2", 10, 10);

        Driver selected = new NearestDriverStrategy()
                .findDriver(rider, List.of(unavailableNearDriver, availableFarDriver));

        assertEquals(availableFarDriver, selected);
    }

    @Test
    void nearestStrategyTieBreaksByAssignedCountThenId() {
        Rider rider = riderAt(0, 0);
        Driver lowerCount = driver("DRIVER-2", 2, 2);
        Driver higherCount = driver("DRIVER-1", 2, 2);
        incrementAssignedCount(higherCount, 1);

        Driver selectedByCount = new NearestDriverStrategy().findDriver(rider, List.of(higherCount, lowerCount));

        assertEquals(lowerCount, selectedByCount);

        Driver largerId = driver("DRIVER-2", 2, 2);
        Driver smallerId = driver("DRIVER-1", 2, 2);

        Driver selectedById = new NearestDriverStrategy().findDriver(rider, List.of(largerId, smallerId));

        assertEquals(smallerId, selectedById);
    }

    @Test
    void leastActiveStrategySelectsLowestAssignedCount() {
        Rider rider = riderAt(0, 0);
        Driver moreActive = driver("DRIVER-1", 1, 1);
        Driver lessActive = driver("DRIVER-2", 2, 2);
        incrementAssignedCount(moreActive, 2);
        incrementAssignedCount(lessActive, 1);

        Driver selected = new LeastActiveDriverStrategy().findDriver(rider, List.of(moreActive, lessActive));

        assertEquals(lessActive, selected);
    }

    @Test
    void leastActiveStrategyTieBreaksByCompletedCountDistanceThenId() {
        Rider rider = riderAt(0, 0);
        Driver completedOneRide = driver("DRIVER-1", 1, 1);
        completeOneRide(completedOneRide);
        Driver completedNoRide = driver("DRIVER-2", 5, 5);
        incrementAssignedCount(completedNoRide, 1);

        Driver selectedByCompletedCount = new LeastActiveDriverStrategy()
                .findDriver(rider, List.of(completedOneRide, completedNoRide));

        assertEquals(completedNoRide, selectedByCompletedCount);

        Driver farther = driver("DRIVER-1", 10, 10);
        Driver nearer = driver("DRIVER-2", 1, 1);

        Driver selectedByDistance = new LeastActiveDriverStrategy().findDriver(rider, List.of(farther, nearer));

        assertEquals(nearer, selectedByDistance);

        Driver largerId = driver("DRIVER-2", 1, 1);
        Driver smallerId = driver("DRIVER-1", 1, 1);

        Driver selectedById = new LeastActiveDriverStrategy().findDriver(rider, List.of(largerId, smallerId));

        assertEquals(smallerId, selectedById);
    }

    @Test
    void strategiesReturnNullWhenNoDriverIsAvailable() {
        Rider rider = riderAt(0, 0);
        Driver unavailableDriver = driver("DRIVER-1", 1, 1);
        unavailableDriver.assignRide();

        assertNull(new NearestDriverStrategy().findDriver(rider, List.of(unavailableDriver)));
        assertNull(new LeastActiveDriverStrategy().findDriver(rider, List.of(unavailableDriver)));
        assertNull(new NearestDriverStrategy().findDriver(rider, List.of()));
    }

    @Test
    void strategiesDoNotMutateDriverList() {
        Rider rider = riderAt(0, 0);
        Driver first = driver("DRIVER-1", 1, 1);
        Driver second = driver("DRIVER-2", 2, 2);
        List<Driver> drivers = new ArrayList<>(List.of(second, first));
        List<Driver> originalOrder = new ArrayList<>(drivers);

        new NearestDriverStrategy().findDriver(rider, drivers);
        new LeastActiveDriverStrategy().findDriver(rider, drivers);

        assertIterableEquals(originalOrder, drivers);
    }

    @Test
    void strategiesValidateNullInputs() {
        Rider rider = riderAt(0, 0);

        assertThrows(NullPointerException.class, () -> new NearestDriverStrategy().findDriver(null, List.of()));
        assertThrows(NullPointerException.class, () -> new NearestDriverStrategy().findDriver(rider, null));
        assertThrows(NullPointerException.class, () -> new LeastActiveDriverStrategy().findDriver(null, List.of()));
        assertThrows(NullPointerException.class, () -> new LeastActiveDriverStrategy().findDriver(rider, null));
    }

    private static Rider riderAt(double x, double y) {
        return new Rider("RIDER-1", "Aadi", new Location(x, y));
    }

    private static Driver driver(String id, double x, double y) {
        return new Driver(id, "Driver " + id, new Location(x, y), VehicleType.CAR);
    }

    private static void incrementAssignedCount(Driver driver, int times) {
        for (int count = 0; count < times; count++) {
            driver.assignRide();
            driver.cancelAssignedRide();
        }
    }

    private static void completeOneRide(Driver driver) {
        driver.assignRide();
        driver.completeRide();
    }
}
