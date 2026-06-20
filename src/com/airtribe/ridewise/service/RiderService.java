package com.airtribe.ridewise.service;

import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.util.IdGenerator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class RiderService implements RiderQueryService {
    private static final String RIDER_PREFIX = "RIDER";

    private final Map<String, Rider> riders = new LinkedHashMap<>();
    private final IdGenerator idGenerator;

    public RiderService(IdGenerator idGenerator) {
        this.idGenerator = Objects.requireNonNull(idGenerator, "id generator must not be null");
    }

    /**
     * Registers a rider with a generated id and stores it in memory.
     */
    public Rider registerRider(String name, Location location) {
        String id = idGenerator.generateId(RIDER_PREFIX);
        Rider rider = new Rider(id, name, location);
        riders.put(id, rider);
        return rider;
    }

    @Override
    public Rider getRiderById(String riderId) {
        String id = requireNonBlank(riderId, "Rider id");
        Rider rider = riders.get(id);
        if (rider == null) {
            throw new IllegalArgumentException("No rider found for id " + id + ".");
        }
        return rider;
    }

    public List<Rider> listRiders() {
        return Collections.unmodifiableList(new ArrayList<>(riders.values()));
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }
}
