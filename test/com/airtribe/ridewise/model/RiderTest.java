package com.airtribe.ridewise.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RiderTest {
    @Test
    void createsRiderWithTrimmedIdAndName() {
        Rider rider = new Rider(" RIDER-1 ", " Aadi ", new Location(0, 0));

        assertEquals("RIDER-1", rider.getId());
        assertEquals("Aadi", rider.getName());
    }

    @Test
    void rejectsInvalidConstructionInputs() {
        Location location = new Location(0, 0);

        assertThrows(IllegalArgumentException.class, () -> new Rider("", "Aadi", location));
        assertThrows(IllegalArgumentException.class, () -> new Rider("RIDER-1", " ", location));
        assertThrows(NullPointerException.class, () -> new Rider("RIDER-1", "Aadi", null));
    }

    @Test
    void distanceHelperDelegatesToLocation() {
        Rider rider = new Rider("RIDER-1", "Aadi", new Location(0, 0));

        assertEquals(10.0, rider.distanceTo(new Location(6, 8)));
    }

    @Test
    void toStringIncludesUsefulFields() {
        Rider rider = new Rider("RIDER-1", "Aadi", new Location(0, 0));

        assertTrue(rider.toString().contains("RIDER-1"));
        assertTrue(rider.toString().contains("Aadi"));
    }
}
