package com.airtribe.ridewise.model;

import java.util.Objects;

public final class Rider {
    private final String id;
    private final String name;
    private final Location location;

    public Rider(String id, String name, Location location) {
        this.id = requireNonBlank(id, "Rider id");
        this.name = requireNonBlank(name, "Rider name");
        this.location = Objects.requireNonNull(location, "rider location must not be null");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Location getLocation() {
        return location;
    }

    public double distanceTo(Location otherLocation) {
        return location.distanceTo(otherLocation);
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }

    @Override
    public String toString() {
        return "Rider{id='" + id + "', name='" + name + "', location=" + location + "}";
    }
}
