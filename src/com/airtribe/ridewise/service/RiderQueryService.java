package com.airtribe.ridewise.service;

import com.airtribe.ridewise.model.Rider;

public interface RiderQueryService {
    Rider getRiderById(String riderId);
}
