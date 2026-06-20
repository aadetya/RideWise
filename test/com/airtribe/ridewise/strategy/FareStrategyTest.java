package com.airtribe.ridewise.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.Ride;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.model.VehicleType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FareStrategyTest {
    @ParameterizedTest
    @CsvSource({
            "BIKE, 5, 55.00",
            "AUTO, 5, 85.00",
            "CAR, 5, 130.00"
    })
    void defaultFareUsesVehiclePricingTable(VehicleType vehicleType, double distance, double expectedFare) {
        FareStrategy fareStrategy = new DefaultFareStrategy();

        assertEquals(expectedFare, fareStrategy.calculateFare(assignedRide(vehicleType, distance)));
    }

    @Test
    void defaultFareRoundsToTwoDecimals() {
        FareStrategy fareStrategy = new DefaultFareStrategy();

        assertEquals(93.89, fareStrategy.calculateFare(assignedRide(VehicleType.BIKE, 9.861)));
    }

    @Test
    void defaultFareRejectsInvalidRide() {
        FareStrategy fareStrategy = new DefaultFareStrategy();

        assertThrows(NullPointerException.class, () -> fareStrategy.calculateFare(null));
    }

    @Test
    void peakFareWrapsBaseFareWithDefaultMultiplier() {
        FareStrategy fareStrategy = new PeakHourFareStrategy(new DefaultFareStrategy());

        assertEquals(127.50, fareStrategy.calculateFare(assignedRide(VehicleType.AUTO, 5)));
    }

    @Test
    void peakFareSupportsCustomMultiplier() {
        FareStrategy fareStrategy = new PeakHourFareStrategy(new DefaultFareStrategy(), 2.0);

        assertEquals(260.00, fareStrategy.calculateFare(assignedRide(VehicleType.CAR, 5)));
    }

    @Test
    void peakFareValidatesConstructorInputs() {
        assertThrows(NullPointerException.class, () -> new PeakHourFareStrategy(null));
        assertThrows(IllegalArgumentException.class, () -> new PeakHourFareStrategy(new DefaultFareStrategy(), 0));
        assertThrows(IllegalArgumentException.class,
                () -> new PeakHourFareStrategy(new DefaultFareStrategy(), Double.NaN));
    }

    private static Ride assignedRide(VehicleType vehicleType, double distance) {
        Rider rider = new Rider("RIDER-1", "Aadi", new Location(0, 0));
        Driver driver = new Driver("DRIVER-1", "Driver", new Location(1, 1), vehicleType);
        Ride ride = new Ride("RIDE-1", rider, distance);
        ride.assignDriver(driver);
        return ride;
    }
}
