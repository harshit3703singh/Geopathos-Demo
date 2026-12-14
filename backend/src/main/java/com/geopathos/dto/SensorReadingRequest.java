
package com.geopathos.dto;

import java.time.Instant;

public class SensorReadingRequest {

    private Long patientId;
    private Long stationId;

    // AI/ML model input features
    private Double bvp;
    private Double eda;
    private Double x;
    private Double y;
    private Double z;
    private Double temperature;

    private Instant observedAt;
    private String source;

    public SensorReadingRequest() {
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Long getStationId() {
        return stationId;
    }

    public void setStationId(Long stationId) {
        this.stationId = stationId;
    }

    public Double getBvp() {
        return bvp;
    }

    public void setBvp(Double bvp) {
        this.bvp = bvp;
    }

    public Double getEda() {
        return eda;
    }

    public void setEda(Double eda) {
        this.eda = eda;
    }

    public Double getX() {
        return x;
    }

    public void setX(Double x) {
        this.x = x;
    }

    public Double getY() {
        return y;
    }

    public void setY(Double y) {
        this.y = y;
    }

    public Double getZ() {
        return z;
    }

    public void setZ(Double z) {
        this.z = z;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Instant getObservedAt() {
        return observedAt;
    }

    public void setObservedAt(Instant observedAt) {
        this.observedAt = observedAt;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }
}
