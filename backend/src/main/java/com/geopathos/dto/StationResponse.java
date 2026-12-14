
package com.geopathos.dto;

import java.time.Instant;

public class StationResponse {

    private Long id;
    private String stationCode;
    private String stationName;
    private String location;
    private String status;
    private Instant createdAt;

    public StationResponse() {
    }

    public StationResponse(
            Long id,
            String stationCode,
            String stationName,
            String location,
            String status,
            Instant createdAt) {

        this.id = id;
        this.stationCode = stationCode;
        this.stationName = stationName;
        this.location = location;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getStationCode() {
        return stationCode;
    }

    public String getStationName() {
        return stationName;
    }

    public String getLocation() {
        return location;
    }

    public String getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
