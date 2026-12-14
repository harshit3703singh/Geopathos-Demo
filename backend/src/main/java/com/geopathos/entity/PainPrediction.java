
package com.geopathos.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "pain_predictions")
public class PainPrediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Column(name = "pain_scale", nullable = false)
    private Integer painScale;

    @Column(name = "model_version")
    private String modelVersion;

    @Column(name = "predicted_at", nullable = false)
    private Instant predictedAt = Instant.now();

    public PainPrediction() {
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

    public Integer getPainScale() {
        return painScale;
    }

    public void setPainScale(Integer painScale) {
        this.painScale = painScale;
    }

    public String getModelVersion() {
        return modelVersion;
    }

    public void setModelVersion(String modelVersion) {
        this.modelVersion = modelVersion;
    }

    public Instant getPredictedAt() {
        return predictedAt;
    }

    public void setPredictedAt(Instant predictedAt) {
        this.predictedAt = predictedAt;
    }
}
