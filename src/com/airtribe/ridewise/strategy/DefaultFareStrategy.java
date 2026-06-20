package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Ride;
import com.airtribe.ridewise.model.VehicleType;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public final class DefaultFareStrategy implements FareStrategy {
    private static final Map<VehicleType, Price> PRICES = createPrices();

    @Override
    public double calculateFare(Ride ride) {
        Objects.requireNonNull(ride, "ride must not be null");
        if (!Double.isFinite(ride.getDistance()) || ride.getDistance() <= 0) {
            throw new IllegalArgumentException("Ride distance must be greater than zero.");
        }
        Price price = PRICES.get(ride.getVehicleType());
        if (price == null) {
            throw new IllegalArgumentException("No fare configured for " + ride.getVehicleType());
        }
        return roundToTwoDecimals(price.baseFare + ride.getDistance() * price.perKmRate);
    }

    private static Map<VehicleType, Price> createPrices() {
        Map<VehicleType, Price> prices = new EnumMap<>(VehicleType.class);
        prices.put(VehicleType.BIKE, new Price(15, 8));
        prices.put(VehicleType.AUTO, new Price(25, 12));
        prices.put(VehicleType.CAR, new Price(40, 18));
        return prices;
    }

    private static double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private static final class Price {
        private final double baseFare;
        private final double perKmRate;

        private Price(double baseFare, double perKmRate) {
            this.baseFare = baseFare;
            this.perKmRate = perKmRate;
        }
    }
}
