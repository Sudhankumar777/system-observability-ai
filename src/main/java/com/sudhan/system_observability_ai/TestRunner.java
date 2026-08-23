package com.sudhan.system_observability_ai;


import com.sudhan.system_observability_ai.dto.SystemHealthPayload;
import com.sudhan.system_observability_ai.hardware.OshiMetricCollector;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class TestRunner implements CommandLineRunner {

    private final OshiMetricCollector metricCollector;

    public TestRunner(OshiMetricCollector metricCollector) {
        this.metricCollector = metricCollector;
    }

    @Override
    public void run(String[] args) throws Exception {
        System.out.println("=== INITIALIZING HARDWARE TELEMETRY ===");

        for (int i = 0; i < 5; i++) {
            SystemHealthPayload payload = metricCollector.getSystemHealthSnapshot();

            System.out.println("\n--- SNAPSHOT " + (i + 1) + " ---");
            System.out.println("OS: " + payload.getOsName());
            System.out.println("CPU: " + payload.getProcessorName());
            System.out.println("CPU Usage: " + payload.getCurrentCpuUsagePercent() + "%");
            System.out.println("RAM Usage: " + payload.getCurrentRamUsagePercent() + "% ("
                    + payload.getAvailableRamGb() + " GB Free / " + payload.getTotalRamGb() + " GB Total)");

            System.out.println("Top Heavy Processes:");
            payload.getTopProcesses().stream().limit(3).forEach(p ->
                    System.out.println("  - " + p.getName() + " (PID: " + p.getPid() + ") | CPU: "
                            + String.format("%.1f", p.getCpuPercent()) + "% | RAM: " + p.getRamMb() + " MB")
            );

            Thread.sleep(3000);
        }

        System.out.println("=== TELEMETRY TEST COMPLETE ===");
    }
}