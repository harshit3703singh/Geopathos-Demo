
package com.geopathos.dto;

import java.time.Instant;

public class PainPredictionResponse {

    private Long id;
    private Long patientId;
    private Integer painScale;
    private String modelVersion;
    private Instant predictedAt;

    public PainPredictionResponse() {
    }

    public PainPredictionResponse(
            Long id,
            Long patientId,
            Integer painScale,
            String modelVersion,
            Instant predictedAt
    ) {
        this.id = id;
        this.patientId = patientId;
        this.painScale = painScale;
        this.modelVersion = modelVersion;
        this.predictedAt = predictedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getPatientId() {
        return patientId;
    }

    public Integer getPainScale() {
        return painScale;
    }

    public String getModelVersion() {
        return modelVersion;
    }

    public Instant getPredictedAt() {
        return predictedAt;
    }
}
