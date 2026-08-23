package com.sudhan.system_observability_ai.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class SystemHealthPayload {
    // --- Device Manager: System & Motherboard ---
    private String osName;
    private String osVersion;
    private String osArch;
    private String systemManufacturer;
    private String systemModel;
    private String motherboard;
    private String biosVersion;
    private String systemUptime;

    // --- Device Manager: Processor & GPU ---
    private String processorName;
    private int physicalCores;
    private int logicalCores;
    private double maxFrequencyGhz;
    private List<String> graphicsCards;

    // --- Device Manager: Storage & Network ---
    private List<String> diskDrives;
    private List<String> networkAdapters;

    // --- Live Telemetry (Task Manager) ---
    private double currentCpuUsagePercent;
    private double currentRamUsagePercent;
    private long usedRamGb;
    private long totalRamGb;
    private long availableRamGb;

    private double swapUsagePercent;
    private long usedSwapGb;
    private long totalSwapGb;

    // --- Active Processes ---
    private int totalProcessCount;
    private int totalThreadCount;
    private List<ProcessInfo> topProcesses;
}