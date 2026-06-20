package com.airtribe.ridewise.service;

public interface DriverAssignmentManager {
    void markDriverAssigned(String driverId);

    void markDriverCompleted(String driverId);

    void markDriverAvailableAfterCancellation(String driverId);
}
