package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Ride;
import java.util.Objects;

public final class PeakHourFareStrategy implements FareStrategy {
    private static final double DEFAULT_MULTIPLIER = 1.5;

    private final FareStrategy baseStrategy;
    private final double multiplier;

    public PeakHourFareStrategy(FareStrategy baseStrategy) {
        this(baseStrategy, DEFAULT_MULTIPLIER);
    }

    public PeakHourFareStrategy(FareStrategy baseStrategy, double multiplier) {
        this.baseStrategy = Objects.requireNonNull(baseStrategy, "base strategy must not be null");
        if (!Double.isFinite(multiplier) || multiplier <= 0) {
            throw new IllegalArgumentException("Peak multiplier must be greater than zero.");
        }
        this.multiplier = multiplier;
    }

    @Override
    public double calculateFare(Ride ride) {
        return roundToTwoDecimals(baseStrategy.calculateFare(ride) * multiplier);
    }

    private static double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
