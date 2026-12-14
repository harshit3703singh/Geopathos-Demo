
package com.geopathos.controller;

import com.geopathos.dto.StationRequest;
import com.geopathos.dto.StationResponse;
import com.geopathos.entity.Station;
import com.geopathos.repository.StationRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/stations")
@CrossOrigin(origins = "*")
public class StationController {

    private final StationRepository stationRepository;

    public StationController(StationRepository stationRepository) {
        this.stationRepository = stationRepository;
    }

    // CREATE STATION
    @PostMapping
    public ResponseEntity<StationResponse> createStation(
            @RequestBody StationRequest request) {

        if (stationRepository.existsByStationCode(
                request.getStationCode())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        Station station = new Station();

        station.setStationCode(request.getStationCode());
        station.setStationName(request.getStationName());
        station.setLocation(request.getLocation());

        Station savedStation = stationRepository.save(station);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(savedStation));
    }

    // GET ALL STATIONS
    @GetMapping
    public ResponseEntity<List<StationResponse>> getAllStations() {

        List<StationResponse> stations =
                stationRepository.findAll()
                        .stream()
                        .map(this::toResponse)
                        .toList();

        return ResponseEntity.ok(stations);
    }

    // GET STATION BY ID
    @GetMapping("/{id}")
    public ResponseEntity<StationResponse> getStationById(
            @PathVariable Long id) {

        return stationRepository.findById(id)
                .map(station ->
                        ResponseEntity.ok(toResponse(station)))
                .orElse(ResponseEntity.notFound().build());
    }

    private StationResponse toResponse(Station station) {

        return new StationResponse(
                station.getId(),
                station.getStationCode(),
                station.getStationName(),
                station.getLocation(),
                station.getStatus(),
                station.getCreatedAt()
        );
    }
}
