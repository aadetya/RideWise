package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Ride;

/**
 * Calculates a fare for a ride.
 *
 * Contract:
 * - ride must not be null.
 * - ride distance must be positive.
 * - implementations must not mutate Ride.
 * - implementations must be interchangeable.
 * - returned fare must be non-negative.
 */
public interface FareStrategy {
    double calculateFare(Ride ride);
}
