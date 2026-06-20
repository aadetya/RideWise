package com.airtribe.ridewise.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.util.IdGenerator;
import java.util.List;
import org.junit.jupiter.api.Test;

class RiderServiceTest {
    @Test
    void registersAndLooksUpRiders() {
        RiderService riderService = new RiderService(new IdGenerator());

        Rider rider = riderService.registerRider("Aadi", new Location(0, 0));

        assertEquals("RIDER-1", rider.getId());
        assertEquals(rider, riderService.getRiderById("RIDER-1"));
        assertEquals(List.of(rider), riderService.listRiders());
    }

    @Test
    void listRidersIsUnmodifiable() {
        RiderService riderService = new RiderService(new IdGenerator());
        riderService.registerRider("Aadi", new Location(0, 0));

        assertThrows(UnsupportedOperationException.class, () -> riderService.listRiders().clear());
    }

    @Test
    void validatesLookupIds() {
        RiderService riderService = new RiderService(new IdGenerator());

        assertThrows(IllegalArgumentException.class, () -> riderService.getRiderById(""));
        assertThrows(IllegalArgumentException.class, () -> riderService.getRiderById("RIDER-404"));
    }
}
