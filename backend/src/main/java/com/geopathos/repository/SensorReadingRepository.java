
package com.geopathos.repository;

import com.geopathos.entity.SensorReading;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SensorReadingRepository
        extends JpaRepository<SensorReading, Long> {

    boolean existsByPatient_IdAndSource(Long patientId, String source);

    // Patient-wise sensor history
    List<SensorReading> findByPatient_IdOrderByReceivedAtDesc(Long patientId);

    // Patient-wise latest reading
    Optional<SensorReading> findFirstByPatient_IdOrderByReceivedAtDesc(Long patientId);

    // Station-wise sensor history
    List<SensorReading> findByStation_IdOrderByReceivedAtDesc(Long stationId);

    // Station-wise latest reading
    Optional<SensorReading> findFirstByStation_IdOrderByReceivedAtDesc(Long stationId);
}
