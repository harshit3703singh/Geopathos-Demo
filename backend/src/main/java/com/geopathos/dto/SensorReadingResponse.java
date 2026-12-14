
package com.geopathos.dto;

import java.time.Instant;

public class SensorReadingResponse {

    private Long id;
    private Long patientId;
    private Long stationId;

    private Double bvp;
    private Double eda;
    private Double x;
    private Double y;
    private Double z;
    private Double temperature;

    private Instant observedAt;
    private Instant receivedAt;
    private String source;
    private String validationStatus;

    public SensorReadingResponse() {
    }

    public SensorReadingResponse(
            Long id,
            Long patientId,
            Long stationId,
            Double bvp,
            Double eda,
            Double x,
            Double y,
            Double z,
            Double temperature,
            Instant observedAt,
            Instant receivedAt,
            String source,
            String validationStatus) {

        this.id = id;
        this.patientId = patientId;
        this.stationId = stationId;
        this.bvp = bvp;
        this.eda = eda;
        this.x = x;
        this.y = y;
        this.z = z;
        this.temperature = temperature;
        this.observedAt = observedAt;
        this.receivedAt = receivedAt;
        this.source = source;
        this.validationStatus = validationStatus;
    }

    public Long getId() {
        return id;
    }

    public Long getPatientId() {
        return patientId;
    }

    public Long getStationId() {
        return stationId;
    }

    public Double getBvp() {
        return bvp;
    }

    public Double getEda() {
        return eda;
    }

    public Double getX() {
        return x;
    }

    public Double getY() {
        return y;
    }

    public Double getZ() {
        return z;
    }

    public Double getTemperature() {
        return temperature;
    }

    public Instant getObservedAt() {
        return observedAt;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }

    public String getSource() {
        return source;
    }

    public String getValidationStatus() {
        return validationStatus;
    }
}
