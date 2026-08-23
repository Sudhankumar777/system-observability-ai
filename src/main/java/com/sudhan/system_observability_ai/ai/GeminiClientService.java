package com.sudhan.system_observability_ai.ai;

import com.sudhan.system_observability_ai.dto.SystemHealthPayload;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class GeminiClientService {

    private final RestClient restClient;

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    public GeminiClientService() {
        this.restClient = RestClient.create();
    }

    public String analyzeSystemHealth(SystemHealthPayload payload) {
        String fullUrl = apiUrl + apiKey;

        // 1. Construct the rich hardware prompt
        String promptText = String.format(
                "You are a Principal System Reliability Engineer. Analyze this system report:\n" +
                        "- OS: %s %s, Uptime: %s\n" +
                        "- Hardware: %s, Cores: %d, Baseboard: %s\n" +
                        "- Memory: %d GB Total (RAM Load: %.1f%%, Swap Load: %.1f%%)\n" +
                        "- GPU(s): %s\n" +
                        "- Storage: %s\n" +
                        "- CPU Load: %.1f%% across %d total processes and %d threads\n" +
                        "- Top Heavy Processes:\n%s\n\n" +
                        "Provide a concise, professional assessment containing:\n" +
                        "### 1. Root Cause & Load Analysis\n" +
                        "### 2. Immediate Operational Fixes\n" +
                        "### 3. Long-term Hardware & OS Tuning",
                payload.getOsName(), payload.getOsVersion(), payload.getSystemUptime(),
                payload.getProcessorName(), payload.getPhysicalCores(), payload.getMotherboard(),
                payload.getTotalRamGb(), payload.getCurrentRamUsagePercent(), payload.getSwapUsagePercent(),
                String.join(", ", payload.getGraphicsCards() != null ? payload.getGraphicsCards() : List.of("None")),
                String.join(", ", payload.getDiskDrives() != null ? payload.getDiskDrives() : List.of("None")),
                payload.getCurrentCpuUsagePercent(), payload.getTotalProcessCount(), payload.getTotalThreadCount(),
                formatProcesses(payload)
        );

        // 2. Build the JSON string manually (zero dependencies required)
        String requestJson = """
            {
              "contents": [{
                "parts": [{"text": "%s"}]
              }]
            }
            """.formatted(promptText.replace("\"", "\\\"").replace("\n", "\\n"));

        // 3. Make the API Call
        try {
            String response = restClient.post()
                    .uri(fullUrl)
                    .header("Content-Type", "application/json")
                    .body(requestJson)
                    .retrieve()
                    .body(String.class);

            return extractMarkdown(response);

        } catch (Exception e) {
            return "### Error contacting AI Engine\n" + e.getMessage();
        }
    }

    private String formatProcesses(SystemHealthPayload payload) {
        StringBuilder sb = new StringBuilder();
        if (payload.getTopProcesses() != null) {
            payload.getTopProcesses().forEach(p ->
                    sb.append(String.format(" - %s (PID %d): CPU %.1f%%, RAM %d MB, Threads: %d\n",
                            p.getName(), p.getPid(), p.getCpuPercent(), p.getRamMb(), p.getThreadCount()))
            );
        }
        return sb.toString();
    }

    // 4. Manually extract the text (the exact method that worked for you in Milestone 3)
    private String extractMarkdown(String jsonResponse) {
        try {
            String searchKey = "\"text\": \"";
            int startIndex = jsonResponse.indexOf(searchKey);
            if (startIndex == -1) return "Could not find text block in AI response.";

            // Move the index to the first actual character of the markdown
            startIndex += searchKey.length();

            StringBuilder extracted = new StringBuilder();
            boolean isEscaped = false;

            // Read character by character until we hit the true closing quote
            for (int i = startIndex; i < jsonResponse.length(); i++) {
                char c = jsonResponse.charAt(i);

                if (isEscaped) {
                    if (c == 'n') extracted.append('\n');
                    else if (c == 't') extracted.append('\t');
                    else if (c == '"') extracted.append('"');
                    else if (c == '\\') extracted.append('\\');
                    else extracted.append(c);
                    isEscaped = false;
                } else {
                    if (c == '\\') {
                        isEscaped = true; // Next character is escaped
                    } else if (c == '"') {
                        break; // We found the unescaped closing quote! Stop reading.
                    } else {
                        extracted.append(c);
                    }
                }
            }
            return extracted.toString();
        } catch (Exception e) {
            return "### AI Engine Response\nFailed to parse JSON structure. " + e.getMessage();
        }
    }
}