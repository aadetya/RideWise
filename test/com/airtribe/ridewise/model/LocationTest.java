package com.airtribe.ridewise.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LocationTest {
    @Test
    void distanceToUsesEuclideanDistance() {
        Location start = new Location(0, 0);
        Location end = new Location(3, 4);

        assertEquals(5.0, start.distanceTo(end));
    }

    @Test
    void rejectsInvalidCoordinates() {
        assertThrows(IllegalArgumentException.class, () -> new Location(Double.NaN, 0));
        assertThrows(IllegalArgumentException.class, () -> new Location(0, Double.POSITIVE_INFINITY));
    }

    @Test
    void rejectsNullLocationForDistance() {
        Location location = new Location(1, 1);

        assertThrows(NullPointerException.class, () -> location.distanceTo(null));
    }

    @Test
    void toStringShowsReadableCoordinates() {
        Location location = new Location(1.234, 5.678);

        assertTrue(location.toString().contains("1.23"));
        assertTrue(location.toString().contains("5.68"));
    }
}
