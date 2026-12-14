package com.geopathos.controller;

import com.geopathos.dto.PainPredictionResponse;
import com.geopathos.service.PainPredictionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.GetMapping;
@RestController
@RequestMapping("/api/v1/pain-predictions")
public class PainPredictionController {

    private final PainPredictionService painPredictionService;

    public PainPredictionController(
            PainPredictionService painPredictionService
    ) {
        this.painPredictionService = painPredictionService;
    }

    @PostMapping("/patient/{patientId}")
    public ResponseEntity<PainPredictionResponse> predictForPatient(
            @PathVariable Long patientId
    ) {
        PainPredictionResponse response =
                painPredictionService.predictForPatient(patientId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<java.util.List<PainPredictionResponse>>
    getPatientPredictionHistory(
            @PathVariable Long patientId
    ) {
        return ResponseEntity.ok(
                painPredictionService.getPatientPredictionHistory(patientId)
        );

    }

    @GetMapping("/patient/{patientId}/latest")
    public ResponseEntity<PainPredictionResponse> getLatestPrediction(
            @PathVariable Long patientId
    ) {
        return ResponseEntity.ok(
                painPredictionService.getLatestPrediction(patientId)
        );
    }
}
