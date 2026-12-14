
package com.geopathos.service;

import com.geopathos.dto.PatientRequest;
import com.geopathos.dto.PatientResponse;
import com.geopathos.entity.Patient;
import com.geopathos.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    // Create a new patient
    public PatientResponse createPatient(PatientRequest request) {

        if (patientRepository.existsByPatientCode(
                request.getPatientCode())) {
            throw new IllegalArgumentException(
                    "Patient code already exists");
        }

        Patient patient = new Patient(
                request.getPatientCode(),
                request.getFullName(),
                request.getAge(),
                request.getSex()
        );

        Patient savedPatient = patientRepository.save(patient);

        return mapToResponse(savedPatient);
    }

    // Get all patients
    @Transactional(readOnly = true)
    public List<PatientResponse> getAllPatients() {

        return patientRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get patient by ID
    @Transactional(readOnly = true)
    public PatientResponse getPatientById(Long id) {

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Patient not found with ID: " + id));

        return mapToResponse(patient);
    }

    // Convert Entity into Response DTO
    private PatientResponse mapToResponse(Patient patient) {

        return new PatientResponse(
                patient.getId(),
                patient.getPatientCode(),
                patient.getFullName(),
                patient.getAge(),
                patient.getSex(),
                patient.getCreatedAt()
        );
    }
}
