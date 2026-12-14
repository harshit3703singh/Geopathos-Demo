
package com.geopathos.controller;

import com.geopathos.dto.SensorReadingRequest;
import com.geopathos.dto.SensorReadingResponse;
import com.geopathos.entity.Patient;
import com.geopathos.entity.SensorReading;
import com.geopathos.entity.Station;
import com.geopathos.repository.PatientRepository;
import com.geopathos.repository.StationRepository;
import com.geopathos.service.SensorReadingService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/sensor-readings")
@CrossOrigin(origins = "*")
public class SensorReadingController {

    private final SensorReadingService sensorReadingService;
    private final PatientRepository patientRepository;
    private final StationRepository stationRepository;

    public SensorReadingController(
            SensorReadingService sensorReadingService,
            PatientRepository patientRepository,
            StationRepository stationRepository) {

        this.sensorReadingService = sensorReadingService;
        this.patientRepository = patientRepository;
        this.stationRepository = stationRepository;
    }

    // Save sensor reading
    @PostMapping
    public ResponseEntity<?> saveReading(
            @RequestBody SensorReadingRequest request) {

        Patient patient = null;
        Station station = null;

        if (request.getPatientId() != null) {
            patient = patientRepository.findById(request.getPatientId())
                    .orElse(null);

            if (patient == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Patient not found");
            }
        }

        if (request.getStationId() != null) {
            station = stationRepository.findById(request.getStationId())
                    .orElse(null);

            if (station == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Station not found");
            }
        }

        SensorReading reading = new SensorReading();

        reading.setPatient(patient);
        reading.setStation(station);
        reading.setBvp(request.getBvp());
        reading.setEda(request.getEda());
        reading.setX(request.getX());
        reading.setY(request.getY());
        reading.setZ(request.getZ());
        reading.setTemperature(request.getTemperature());
        reading.setObservedAt(request.getObservedAt());
        reading.setSource(request.getSource());

        SensorReading savedReading =
                sensorReadingService.saveReading(reading);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(convertToResponse(savedReading));
    }

    // Get all sensor readings
    @GetMapping
    public ResponseEntity<List<SensorReadingResponse>> getAllReadings() {

        List<SensorReadingResponse> responses =
                sensorReadingService.getAllReadings()
                        .stream()
                        .map(this::convertToResponse)
                        .toList();

        return ResponseEntity.ok(responses);
    }

    // Get sensor reading by ID
    @GetMapping("/{id}")
    public ResponseEntity<SensorReadingResponse> getReadingById(
            @PathVariable Long id) {

        return sensorReadingService.getReadingById(id)
                .map(this::convertToResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Delete sensor reading
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReading(
            @PathVariable Long id) {

        if (sensorReadingService.getReadingById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        sensorReadingService.deleteReading(id);

        return ResponseEntity.noContent().build();
    }

    // Convert Entity to Response DTO
    private SensorReadingResponse convertToResponse(
            SensorReading reading) {

        Long patientId = reading.getPatient() != null
                ? reading.getPatient().getId()
                : null;

        Long stationId = reading.getStation() != null
                ? reading.getStation().getId()
                : null;

        return new SensorReadingResponse(
                reading.getId(),
                patientId,
                stationId,
                reading.getBvp(),
                reading.getEda(),
                reading.getX(),
                reading.getY(),
                reading.getZ(),
                reading.getTemperature(),
                reading.getObservedAt(),
                reading.getReceivedAt(),
                reading.getSource(),
                reading.getValidationStatus()
        );
    }

    // Get all sensor readings for a patient
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<SensorReadingResponse>> getReadingsByPatientId(
            @PathVariable Long patientId) {

        List<SensorReadingResponse> responses =
                sensorReadingService.getReadingsByPatientId(patientId)
                        .stream()
                        .map(this::convertToResponse)
                        .toList();

        return ResponseEntity.ok(responses);
    }

    // Get latest sensor reading for a patient
    @GetMapping("/patient/{patientId}/latest")
    public ResponseEntity<SensorReadingResponse> getLatestReadingByPatientId(
            @PathVariable Long patientId) {

        return sensorReadingService
                .getLatestReadingByPatientId(patientId)
                .map(this::convertToResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Get all sensor readings for a station
    @GetMapping("/station/{stationId}")
    public ResponseEntity<List<SensorReadingResponse>> getReadingsByStationId(
            @PathVariable Long stationId) {

        List<SensorReadingResponse> responses =
                sensorReadingService.getReadingsByStationId(stationId)
                        .stream()
                        .map(this::convertToResponse)
                        .toList();

        return ResponseEntity.ok(responses);
    }

    // Get latest sensor reading for a station
    @GetMapping("/station/{stationId}/latest")
    public ResponseEntity<SensorReadingResponse> getLatestReadingByStationId(
            @PathVariable Long stationId) {

        return sensorReadingService
                .getLatestReadingByStationId(stationId)
                .map(this::convertToResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

}
