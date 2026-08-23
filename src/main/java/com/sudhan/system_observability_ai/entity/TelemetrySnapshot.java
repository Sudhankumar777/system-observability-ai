package com.sudhan.system_observability_ai.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "telemetry_snapshots")
public class TelemetrySnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    private double cpuUsagePercent;
    private double ramUsagePercent;
    private long availableRamGb;
    private int totalProcessCount;

    @Column(length = 500)
    private String topProcessesSummary;

    // Default constructor required by JPA (Hibernate)
    public TelemetrySnapshot() {}

    // --- Getters and Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public double getCpuUsagePercent() {
        return cpuUsagePercent;
    }

    public void setCpuUsagePercent(double cpuUsagePercent) {
        this.cpuUsagePercent = cpuUsagePercent;
    }

    public double getRamUsagePercent() {
        return ramUsagePercent;
    }

    public void setRamUsagePercent(double ramUsagePercent) {
        this.ramUsagePercent = ramUsagePercent;
    }

    public long getAvailableRamGb() {
        return availableRamGb;
    }

    public void setAvailableRamGb(long availableRamGb) {
        this.availableRamGb = availableRamGb;
    }

    public int getTotalProcessCount() {
        return totalProcessCount;
    }

    public void setTotalProcessCount(int totalProcessCount) {
        this.totalProcessCount = totalProcessCount;
    }

    public String getTopProcessesSummary() {
        return topProcessesSummary;
    }

    public void setTopProcessesSummary(String topProcessesSummary) {
        this.topProcessesSummary = topProcessesSummary;
    }
}