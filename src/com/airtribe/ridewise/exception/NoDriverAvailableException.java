package com.airtribe.ridewise.exception;

public class NoDriverAvailableException extends RuntimeException {
    private final String rideId;

    public NoDriverAvailableException(String message) {
        super(message);
        this.rideId = null;
    }

    public NoDriverAvailableException(String rideId, String message) {
        super(message);
        this.rideId = rideId;
    }

    public String getRideId() {
        return rideId;
    }
}
