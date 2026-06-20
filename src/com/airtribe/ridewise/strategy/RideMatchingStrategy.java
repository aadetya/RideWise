package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.Rider;
import java.util.List;

/**
 * Finds a driver for the given rider.
 *
 * Contract:
 * - rider must not be null.
 * - drivers may be empty.
 * - implementations must not mutate the driver list.
 * - implementations must return an available Driver from the list, or null when no driver is suitable.
 * - all implementations must be interchangeable from RideService's perspective.
 */
public interface RideMatchingStrategy {
    Driver findDriver(Rider rider, List<Driver> drivers);
}
