
package com.geopathos.repository;

import com.geopathos.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    Optional<Patient> findByPatientCode(String patientCode);

    boolean existsByPatientCode(String patientCode);

    List<Patient> findByPatientCodeStartingWithOrderByPatientCodeAsc(String prefix);
}
