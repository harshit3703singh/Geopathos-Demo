package com.geopathos.controller;

import com.geopathos.entity.Patient;
import com.geopathos.entity.SensorReading;
import com.geopathos.entity.Station;
import com.geopathos.repository.PatientRepository;
import com.geopathos.repository.SensorReadingRepository;
import com.geopathos.repository.StationRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

@RestController
@RequestMapping("/api/v1/dataset-import")
@CrossOrigin(origins = "*")
public class DatasetImportController {

    private final PatientRepository patientRepository;
    private final StationRepository stationRepository;
    private final SensorReadingRepository sensorReadingRepository;

    public DatasetImportController(PatientRepository patientRepository,
                                   StationRepository stationRepository,
                                   SensorReadingRepository sensorReadingRepository) {
        this.patientRepository = patientRepository;
        this.stationRepository = stationRepository;
        this.sensorReadingRepository = sensorReadingRepository;
    }

    @PostMapping("/csv")
    public ResponseEntity<?> importCsv(@RequestParam("files") List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            return ResponseEntity.badRequest().body("Please upload one or more CSV files.");
        }

        Station station = stationRepository.findByStationCode("GP-ST-001")
                .orElseGet(() -> {
                    Station demoStation = new Station();
                    demoStation.setStationCode("GP-ST-001");
                    demoStation.setStationName("GeoPathos CSV Demo Station");
                    demoStation.setLocation("DEMO DATASET");
                    demoStation.setStatus("DEMO");
                    return stationRepository.save(demoStation);
                });

        int totalImported = 0;
        int skippedFiles = 0;
        List<String> results = new ArrayList<>();
        List<SensorReading> batch = new ArrayList<>();

        try {
            for (MultipartFile file : files) {
                String filename = file.getOriginalFilename();
                if (filename == null || !filename.matches("S\\d{3}_4Hz\\.csv")) {
                    throw new IllegalArgumentException("Invalid CSV filename: " + filename);
                }

                String participantCode = filename.substring(0, 4);
                Patient patient = patientRepository.findByPatientCode(participantCode)
                        .orElseGet(() -> {
                            Patient demoPatient = new Patient(
                                    participantCode,
                                    "Demo Participant " + participantCode,
                                    null,
                                    "Not provided"
                            );
                            return patientRepository.save(demoPatient);
                        });

                // Avoid duplicating the same participant file on repeated uploads.
                if (sensorReadingRepository.existsByPatient_IdAndSource(patient.getId(), "DATASET_IMPORT")) {
                    skippedFiles++;
                    results.add(participantCode + ": skipped (dataset already imported)");
                    continue;
                }

                int fileCount = 0;
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
                    String headerLine = reader.readLine();
                    if (headerLine == null) {
                        throw new IllegalArgumentException("CSV is empty: " + filename);
                    }
                    String[] headers = headerLine.replace("\uFEFF", "").replace("\"", "").split(",", -1);
                    List<String> expected = List.of("bvp", "eda", "x", "y", "z", "temperature",
                            "pain_scale", "pain_type", "person_id");
                    if (!Arrays.asList(headers).containsAll(expected)) {
                        throw new IllegalArgumentException("Unexpected CSV columns in " + filename);
                    }

                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (line.isBlank()) continue;
                        String[] values = line.replace("\"", "").split(",", -1);
                        if (values.length < 9) {
                            throw new IllegalArgumentException("Invalid CSV row in " + filename);
                        }
                        if (!participantCode.equals(values[8].trim())) {
                            throw new IllegalArgumentException("Participant mismatch in " + filename);
                        }

                        SensorReading reading = new SensorReading();
                        reading.setPatient(patient);
                        reading.setStation(station);
                        reading.setBvp(Double.parseDouble(values[0].trim()));
                        reading.setEda(Double.parseDouble(values[1].trim()));
                        reading.setX(Double.parseDouble(values[2].trim()));
                        reading.setY(Double.parseDouble(values[3].trim()));
                        reading.setZ(Double.parseDouble(values[4].trim()));
                        reading.setTemperature(Double.parseDouble(values[5].trim()));
                        // Dataset pain_scale is the recorded training label, not an AI prediction.
                        reading.setPainScale((int) Double.parseDouble(values[6].trim()));
                        reading.setPainType(values[7].trim());
                        // The supplied CSV has no timestamp column.
                        reading.setObservedAt(null);
                        reading.setSource("DATASET_IMPORT");
                        reading.setValidationStatus("DEMO_IMPORTED");

                        batch.add(reading);
                        fileCount++;
                        if (batch.size() >= 500) {
                            sensorReadingRepository.saveAll(batch);
                            sensorReadingRepository.flush();
                            batch.clear();
                        }
                    }
                }
                totalImported += fileCount;
                results.add(participantCode + ": " + fileCount + " rows imported");
            }

            if (!batch.isEmpty()) {
                sensorReadingRepository.saveAll(batch);
                sensorReadingRepository.flush();
            }

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("message", "CSV demo dataset import completed");
            response.put("totalImported", totalImported);
            response.put("skippedFiles", skippedFiles);
            response.put("files", results);
            response.put("source", "DATASET_IMPORT");
            response.put("stationCode", station.getStationCode());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Import failed: " + e.getMessage());
        }
    }
}
