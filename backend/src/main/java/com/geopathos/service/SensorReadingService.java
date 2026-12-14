
package com.geopathos.service;

import com.geopathos.entity.SensorReading;
import com.geopathos.repository.SensorReadingRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SensorReadingService {

    private final SensorReadingRepository sensorReadingRepository;

    public SensorReadingService(
            SensorReadingRepository sensorReadingRepository) {
        this.sensorReadingRepository = sensorReadingRepository;
    }

    public SensorReading saveReading(SensorReading reading) {
        return sensorReadingRepository.save(reading);
    }

    public List<SensorReading> getAllReadings() {
        return sensorReadingRepository.findAll();
    }

    public Optional<SensorReading> getReadingById(Long id) {
        return sensorReadingRepository.findById(id);
    }

    public void deleteReading(Long id) {
        if (!sensorReadingRepository.existsById(id)) {
            throw new IllegalArgumentException(
                    "Sensor reading not found with ID: " + id
            );
        }

        sensorReadingRepository.deleteById(id);
    }

    // Patient-wise sensor history
    public List<SensorReading> getReadingsByPatientId(Long patientId) {
        return sensorReadingRepository
                .findByPatient_IdOrderByReceivedAtDesc(patientId);
    }

    // Patient-wise latest reading
    public Optional<SensorReading> getLatestReadingByPatientId(
            Long patientId) {
        return sensorReadingRepository
                .findFirstByPatient_IdOrderByReceivedAtDesc(patientId);
    }

    // Station-wise sensor history
    public List<SensorReading> getReadingsByStationId(Long stationId) {
        return sensorReadingRepository
                .findByStation_IdOrderByReceivedAtDesc(stationId);
    }

    // Station-wise latest reading
    public Optional<SensorReading> getLatestReadingByStationId(
            Long stationId) {
        return sensorReadingRepository
                .findFirstByStation_IdOrderByReceivedAtDesc(stationId);
    }
}
