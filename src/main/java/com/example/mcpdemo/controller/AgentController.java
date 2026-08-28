package com.example.mcpdemo.controller;

import com.example.mcpdemo.dto.AnalysisRequest;
import com.example.mcpdemo.dto.AnalysisResponse;
import com.example.mcpdemo.service.DataAnalystAgentService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/agent")
@RequiredArgsConstructor
public class AgentController {

    private final DataAnalystAgentService agentService;

    @Value("${app.environment-name:UNKNOWN}")
    private String environmentName;

    @GetMapping("/info")
    public ResponseEntity<Map<String, String>> getEnvironmentInfo() {
        return ResponseEntity.ok(Map.of(
                "activeEnvironment", environmentName,
                "mcpProtocolVersion", "2024-11-05 (Draft Specification)",
                "status", "MCP Client & Server đang hoạt động"
        ));
    }

    @PostMapping("/analyze-and-report") 
    public ResponseEntity<AnalysisResponse> analyzeAndReport(
            @RequestBody(required = false) AnalysisRequest request) {
        
        AnalysisRequest finalRequest = (request != null) ? request : new AnalysisRequest();
        AnalysisResponse response = agentService.executeAnalysisWorkflow(finalRequest);
        return ResponseEntity.ok(response);
    }
}
