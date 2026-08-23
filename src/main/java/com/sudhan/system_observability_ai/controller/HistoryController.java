package com.sudhan.system_observability_ai.controller;

import com.sudhan.system_observability_ai.entity.TelemetrySnapshot;
import com.sudhan.system_observability_ai.repository.TelemetryRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/history")
public class HistoryController {

    private final TelemetryRepository repository;

    // Spring automatically injects the database repository here
    public HistoryController(TelemetryRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<TelemetrySnapshot> getRecentHistory() {
        // Fetch all telemetry data saved in the last 24 hours
        return repository.findByTimestampAfter(LocalDateTime.now().minusHours(24));
    }

    @GetMapping("/latest")
    public TelemetrySnapshot getLatestSnapshot() {
        // Fetch only the most recent database entry to append to the live chart
        return repository.findAll().stream()
                .reduce((first, second) -> second)
                .orElse(null);
    }
}