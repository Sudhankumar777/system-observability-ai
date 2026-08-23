package com.sudhan.system_observability_ai.hardware;

import com.sudhan.system_observability_ai.dto.ProcessInfo;
import com.sudhan.system_observability_ai.dto.SystemHealthPayload;
import org.springframework.stereotype.Service;
import oshi.SystemInfo;
import oshi.hardware.*;
import oshi.software.os.OSProcess;
import oshi.software.os.OperatingSystem;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OshiMetricCollector {

    private final SystemInfo systemInfo;
    private final HardwareAbstractionLayer hardware;
    private final OperatingSystem os;
    private long[] previousCpuTicks;

    public OshiMetricCollector() {
        this.systemInfo = new SystemInfo();
        this.hardware = systemInfo.getHardware();
        this.os = systemInfo.getOperatingSystem();
        this.previousCpuTicks = hardware.getProcessor().getSystemCpuLoadTicks();
    }

    public SystemHealthPayload getSystemHealthSnapshot() {
        CentralProcessor processor = hardware.getProcessor();
        GlobalMemory memory = hardware.getMemory();
        VirtualMemory virtualMemory = memory.getVirtualMemory();
        ComputerSystem computerSystem = hardware.getComputerSystem();

        // 1. CPU Telemetry
        double cpuUsage = processor.getSystemCpuLoadBetweenTicks(previousCpuTicks) * 100;
        this.previousCpuTicks = processor.getSystemCpuLoadTicks();

        // 2. RAM & Swap Calculations
        long totalRam = memory.getTotal();
        long availableRam = memory.getAvailable();
        long usedRam = totalRam - availableRam;
        double ramUsagePercent = ((double) usedRam / totalRam) * 100;

        long totalSwap = virtualMemory.getSwapTotal();
        long usedSwap = virtualMemory.getSwapUsed();
        double swapUsagePercent = totalSwap > 0 ? ((double) usedSwap / totalSwap) * 100 : 0.0;

        // 3. GPU List
        List<String> gpus = new ArrayList<>();
        for (GraphicsCard gpu : hardware.getGraphicsCards()) {
            long vramMb = gpu.getVRam() / (1024 * 1024);
            gpus.add(gpu.getName() + " (" + (vramMb > 0 ? vramMb + " MB VRAM" : "Integrated") + ")");
        }

        // 4. Physical Storage Disks
        List<String> disks = new ArrayList<>();
        for (HWDiskStore disk : hardware.getDiskStores()) {
            long sizeGb = disk.getSize() / (1024L * 1024L * 1024L);
            disks.add(disk.getModel() + " - " + sizeGb + " GB");
        }

        // 5. Network Adapters
        List<String> netAdapters = new ArrayList<>();
        for (NetworkIF net : hardware.getNetworkIFs()) {
            if (net.getIPv4addr().length > 0) {
                netAdapters.add(net.getDisplayName() + " [" + String.join(", ", net.getIPv4addr()) + "]");
            }
        }

        // 6. Active Processes (Top 12)
        List<OSProcess> processes = os.getProcesses();
        List<ProcessInfo> topProcesses = processes.stream()
                .filter(p -> p.getProcessID() != 0 && !p.getName().equalsIgnoreCase("Idle"))
                .sorted((p1, p2) -> Double.compare(p2.getProcessCpuLoadCumulative(), p1.getProcessCpuLoadCumulative()))
                .limit(12)
                .map(p -> ProcessInfo.builder()
                        .pid(p.getProcessID())
                        .name(p.getName())
                        .cpuPercent(Math.round(100d * p.getProcessCpuLoadCumulative() * 10.0) / 10.0)
                        .ramMb(p.getResidentSetSize() / (1024 * 1024))
                        .threadCount(p.getThreadCount())
                        .build())
                .collect(Collectors.toList());

        // 7. Format Uptime (Days, Hours, Minutes)
        long uptimeSeconds = os.getSystemUptime();
        long days = uptimeSeconds / 86400;
        long hours = (uptimeSeconds % 86400) / 3600;
        long minutes = (uptimeSeconds % 3600) / 60;
        String uptimeFormatted = String.format("%dd %dh %dm", days, hours, minutes);

        return SystemHealthPayload.builder()
                // Device Manager Specs
                .osName(os.getFamily())
                .osVersion(os.getVersionInfo().getVersion() + " (Build " + os.getVersionInfo().getBuildNumber() + ")")
                .osArch(System.getProperty("os.arch"))
                .systemManufacturer(computerSystem.getManufacturer())
                .systemModel(computerSystem.getModel())
                .motherboard(computerSystem.getBaseboard().getManufacturer() + " " + computerSystem.getBaseboard().getModel())
                .biosVersion(computerSystem.getFirmware().getVersion())
                .systemUptime(uptimeFormatted)
                .processorName(processor.getProcessorIdentifier().getName())
                .physicalCores(processor.getPhysicalProcessorCount())
                .logicalCores(processor.getLogicalProcessorCount())
                .maxFrequencyGhz(Math.round((processor.getMaxFreq() / 1e9) * 10.0) / 10.0)
                .graphicsCards(gpus)
                .diskDrives(disks)
                .networkAdapters(netAdapters)
                // Live Telemetry
                .currentCpuUsagePercent(Math.round(cpuUsage * 10.0) / 10.0)
                .currentRamUsagePercent(Math.round(ramUsagePercent * 10.0) / 10.0)
                .usedRamGb(usedRam / (1024 * 1024 * 1024))
                .totalRamGb(totalRam / (1024 * 1024 * 1024))
                .availableRamGb(availableRam / (1024 * 1024 * 1024))
                .swapUsagePercent(Math.round(swapUsagePercent * 10.0) / 10.0)
                .usedSwapGb(usedSwap / (1024 * 1024 * 1024))
                .totalSwapGb(totalSwap / (1024 * 1024 * 1024))
                .totalProcessCount(os.getProcessCount())
                .totalThreadCount(os.getThreadCount())
                .topProcesses(topProcesses)
                .build();
    }
}