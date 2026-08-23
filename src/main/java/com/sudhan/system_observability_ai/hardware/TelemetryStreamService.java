package com.sudhan.system_observability_ai.hardware;

import com.sudhan.system_observability_ai.dto.SystemHealthPayload;
import com.sudhan.system_observability_ai.entity.TelemetrySnapshot;
import com.sudhan.system_observability_ai.repository.TelemetryRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Service
public class TelemetryStreamService {

    private final OshiMetricCollector metricCollector;
    private final SimpMessagingTemplate messagingTemplate;
    private final TelemetryRepository telemetryRepository; // Inject the DB repo

    public TelemetryStreamService(OshiMetricCollector metricCollector,
                                  SimpMessagingTemplate messagingTemplate,
                                  TelemetryRepository telemetryRepository) {
        this.metricCollector = metricCollector;
        this.messagingTemplate = messagingTemplate;
        this.telemetryRepository = telemetryRepository;
    }

    // 1. Live Stream: Runs every 2 seconds for the UI Dashboard
    @Scheduled(fixedRate = 2000)
    public void broadcastTelemetry() {
        SystemHealthPayload payload = metricCollector.getSystemHealthSnapshot();
        messagingTemplate.convertAndSend("/topic/telemetry", payload);
    }

    // 2. Database Persist: Runs every 5 minutes (300,000 ms) to build historical data
    @Scheduled(fixedRate = 10000)
    public void saveHistoricalSnapshot() {
        SystemHealthPayload payload = metricCollector.getSystemHealthSnapshot();

        // Create a summary of the heavy processes to store in the DB
        String processSummary = payload.getTopProcesses().stream()
                .limit(3)
                .map(p -> p.getName() + "(" + p.getCpuPercent() + "%)")
                .collect(Collectors.joining(", "));

        TelemetrySnapshot snapshot = new TelemetrySnapshot();
        snapshot.setTimestamp(LocalDateTime.now());
        snapshot.setCpuUsagePercent(payload.getCurrentCpuUsagePercent());
        snapshot.setRamUsagePercent(payload.getCurrentRamUsagePercent());
        snapshot.setAvailableRamGb(payload.getAvailableRamGb());
        snapshot.setTotalProcessCount(payload.getTotalProcessCount());
        snapshot.setTopProcessesSummary(processSummary);

        // Save to PostgreSQL
        telemetryRepository.save(snapshot);
        System.out.println("Saved historical telemetry snapshot to PostgreSQL.");
    }
}