
package com.geopathos.repository;

import com.geopathos.entity.PainPrediction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PainPredictionRepository extends JpaRepository<PainPrediction, Long> {

    List<PainPrediction> findByPatient_IdOrderByPredictedAtDesc(Long patientId);

    Optional<PainPrediction> findFirstByPatient_IdOrderByPredictedAtDesc(Long patientId);
}
