
package com.geopathos.controller;

import com.geopathos.dto.PatientRequest;
import com.geopathos.dto.PatientResponse;
import com.geopathos.entity.Patient;
import com.geopathos.repository.PatientRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/patients")
@CrossOrigin(origins = "*")
public class PatientController {

    private final PatientRepository patientRepository;

    public PatientController(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    // CREATE patient
    @PostMapping
    public ResponseEntity<PatientResponse> createPatient(
            @Valid @RequestBody PatientRequest request) {

        if (patientRepository.existsByPatientCode(request.getPatientCode())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Patient code already exists"
            );
        }

        Patient patient = new Patient(
                request.getPatientCode(),
                request.getFullName(),
                request.getAge(),
                request.getSex()
        );

        Patient savedPatient = patientRepository.save(patient);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(savedPatient));
    }

    // GET all patients
    @GetMapping
    public ResponseEntity<List<PatientResponse>> getAllPatients() {

        List<PatientResponse> patients = patientRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(patients);
    }

    // GET patient by ID
    @GetMapping("/{id}")
    public ResponseEntity<PatientResponse> getPatientById(
            @PathVariable Long id) {

        return patientRepository.findById(id)
                .map(patient -> ResponseEntity.ok(toResponse(patient)))
                .orElse(ResponseEntity.notFound().build());
    }

    // UPDATE patient
    @PutMapping("/{id}")
    public ResponseEntity<PatientResponse> updatePatient(
            @PathVariable Long id,
            @Valid @RequestBody PatientRequest request) {

        return patientRepository.findById(id)
                .map(patient -> {

                    patient.setPatientCode(request.getPatientCode());
                    patient.setFullName(request.getFullName());
                    patient.setAge(request.getAge());
                    patient.setSex(request.getSex());

                    Patient updatedPatient = patientRepository.save(patient);

                    return ResponseEntity.ok(toResponse(updatedPatient));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE patient
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePatient(@PathVariable Long id) {

        if (!patientRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        patientRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    // Convert Entity to Response DTO
    private PatientResponse toResponse(Patient patient) {

        return new PatientResponse(
                patient.getId(),
                patient.getPatientCode(),
                patient.getFullName(),
                patient.getAge(),
                patient.getSex(),
                patient.getCreatedAt()
        );

    }
    @GetMapping("/dataset")
    public ResponseEntity<List<PatientResponse>> getDatasetPatients() {

        List<PatientResponse> patients =
                patientRepository
                        .findByPatientCodeStartingWithOrderByPatientCodeAsc("S")
                        .stream()
                        .map(this::toResponse)
                        .toList();

        return ResponseEntity.ok(patients);
    }

}
