package com.sudhan.system_observability_ai.controller;

import com.sudhan.system_observability_ai.ai.GeminiClientService;
import com.sudhan.system_observability_ai.hardware.OshiMetricCollector;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiDiagnosticController {

    private final GeminiClientService aiService;
    private final OshiMetricCollector metricCollector;

    public AiDiagnosticController(GeminiClientService aiService, OshiMetricCollector metricCollector) {
        this.aiService = aiService;
        this.metricCollector = metricCollector;
    }

    @GetMapping("/diagnose")
    public ResponseEntity<String> getAiDiagnosis() {
        // 1. Take a fresh snapshot of the PC's current state
        var currentTelemetry = metricCollector.getSystemHealthSnapshot();

        // 2. Send it to Gemini
        String aiAdvice = aiService.analyzeSystemHealth(currentTelemetry);

        // 3. Return the AI's advice to the frontend
        return ResponseEntity.ok(aiAdvice);
    }
}