package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.Rider;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class LeastActiveDriverStrategy implements RideMatchingStrategy {
    @Override
    public Driver findDriver(Rider rider, List<Driver> drivers) {
        Objects.requireNonNull(rider, "rider must not be null");
        Objects.requireNonNull(drivers, "drivers must not be null");

        return drivers.stream()
                .filter(Driver::isAvailable)
                .min(Comparator
                        .comparingInt(Driver::getAssignedRideCount)
                        .thenComparingInt(Driver::getCompletedRideCount)
                        .thenComparingDouble(driver -> driver.distanceFrom(rider.getLocation()))
                        .thenComparing(Driver::getId))
                .orElse(null);
    }
}
