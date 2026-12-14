
package com.geopathos.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "sensor_readings")
public class SensorReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id")
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "station_id")
    private Station station;

    // Original sensor features
    private Double bvp;
    private Double eda;
    private Double x;
    private Double y;
    private Double z;
    private Double temperature;

    // Original dataset labels
    private Integer painScale;
    private String painType;

    // Observation and backend timestamps
    private Instant observedAt;

    @Column(nullable = false)
    private Instant receivedAt = Instant.now();

    // POSTMAN_TEST, DATASET_IMPORT or ESP32
    private String source;

    // RECEIVED, VALIDATED or REJECTED
    @Column(nullable = false)
    private String validationStatus = "RECEIVED";

    public SensorReading() {
    }

    public Long getId() {
        return id;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public Station getStation() {
        return station;
    }

    public void setStation(Station station) {
        this.station = station;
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

    public Integer getPainScale() {
        return painScale;
    }

    public void setPainScale(Integer painScale) {
        this.painScale = painScale;
    }

    public String getPainType() {
        return painType;
    }

    public void setPainType(String painType) {
        this.painType = painType;
    }

    public Instant getObservedAt() {
        return observedAt;
    }

    public void setObservedAt(Instant observedAt) {
        this.observedAt = observedAt;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getValidationStatus() {
        return validationStatus;
    }

    public void setValidationStatus(String validationStatus) {
        this.validationStatus = validationStatus;
    }
}
