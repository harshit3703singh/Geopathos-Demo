
package com.geopathos.service;

import com.geopathos.dto.MlPredictionRequest;
import com.geopathos.dto.MlPredictionResponse;
import com.geopathos.dto.PainPredictionResponse;
import com.geopathos.entity.Patient;
import com.geopathos.entity.PainPrediction;
import com.geopathos.entity.SensorReading;
import com.geopathos.exception.PatientNotFoundException;
import com.geopathos.exception.ResourceNotFoundException;
import com.geopathos.repository.PatientRepository;
import com.geopathos.repository.PainPredictionRepository;
import com.geopathos.repository.SensorReadingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PainPredictionService {

    private final PatientRepository patientRepository;
    private final SensorReadingRepository sensorReadingRepository;
    private final PainPredictionRepository painPredictionRepository;
    private final MlPredictionService mlPredictionService;

    public PainPredictionService(
            PatientRepository patientRepository,
            SensorReadingRepository sensorReadingRepository,
            PainPredictionRepository painPredictionRepository,
            MlPredictionService mlPredictionService
    ) {
        this.patientRepository = patientRepository;
        this.sensorReadingRepository = sensorReadingRepository;
        this.painPredictionRepository = painPredictionRepository;
        this.mlPredictionService = mlPredictionService;
    }

    @Transactional
    public PainPredictionResponse predictForPatient(Long patientId) {

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() ->
                        new PatientNotFoundException(
                                "Patient not found with ID: " + patientId
                        )
                );

        SensorReading reading = sensorReadingRepository
                .findFirstByPatient_IdOrderByReceivedAtDesc(patientId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No sensor reading found for patient ID: " + patientId
                        )
                );

        MlPredictionRequest request = new MlPredictionRequest(
                reading.getBvp(),
                reading.getEda(),
                reading.getX(),
                reading.getY(),
                reading.getZ(),
                reading.getTemperature()
        );

        MlPredictionResponse mlResponse =
                mlPredictionService.predictPainScale(request);

        if (mlResponse == null || mlResponse.getPain_scale() == null) {
            throw new RuntimeException(
                    "ML service returned an empty prediction"
            );
        }

        PainPrediction prediction = new PainPrediction();
        prediction.setPatient(patient);
        prediction.setPainScale(mlResponse.getPain_scale());
        prediction.setModelVersion("random-forest");

        PainPrediction savedPrediction =
                painPredictionRepository.save(prediction);

        return new PainPredictionResponse(
                savedPrediction.getId(),
                patient.getId(),
                savedPrediction.getPainScale(),
                savedPrediction.getModelVersion(),
                savedPrediction.getPredictedAt()
        );
    }

    public List<PainPredictionResponse> getPatientPredictionHistory(
            Long patientId
    ) {

        if (!patientRepository.existsById(patientId)) {
            throw new PatientNotFoundException(
                    "Patient not found with ID: " + patientId
            );
        }

        return painPredictionRepository
                .findByPatient_IdOrderByPredictedAtDesc(patientId)
                .stream()
                .map(prediction -> new PainPredictionResponse(
                        prediction.getId(),
                        prediction.getPatient().getId(),
                        prediction.getPainScale(),
                        prediction.getModelVersion(),
                        prediction.getPredictedAt()
                ))
                .toList();
    }

    public PainPredictionResponse getLatestPrediction(Long patientId) {

        if (!patientRepository.existsById(patientId)) {
            throw new PatientNotFoundException(
                    "Patient not found with ID: " + patientId
            );
        }

        PainPrediction prediction = painPredictionRepository
                .findFirstByPatient_IdOrderByPredictedAtDesc(patientId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No prediction found for patient ID: " + patientId
                        )
                );

        return new PainPredictionResponse(
                prediction.getId(),
                prediction.getPatient().getId(),
                prediction.getPainScale(),
                prediction.getModelVersion(),
                prediction.getPredictedAt()
        );
    }
}
