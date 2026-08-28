package com.example.mcpdemo.controller;

import com.example.mcpdemo.mcp.tool.DataAnalysisToolProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/mcp/tools")
@RequiredArgsConstructor
public class McpToolController {

    private final DataAnalysisToolProvider toolProvider;

    @PostMapping("/calculate")
    public ResponseEntity<String> calculateMetrics(
            @RequestParam(defaultValue = "450000000") double totalRevenue,
            @RequestParam(defaultValue = "1250") int totalOrders,
            @RequestParam(defaultValue = "210000000") double electronicsRevenue) {
        
        String result = toolProvider.calculateSalesMetrics(totalRevenue, totalOrders, electronicsRevenue);
        return ResponseEntity.ok(result);
    }
 
    @PostMapping("/export-report") 
    public ResponseEntity<String> exportReport(
            @RequestBody Map<String, String> body) {
        
        String title = body.getOrDefault("title", "Báo Cáo Kiểm Thử MCP Tool");
        String content = body.getOrDefault("content", "### Nội dung kiểm thực thi MCP Tool trực tiếp từ REST Controller.");
        String filename = body.getOrDefault("filename", "manual_test_report.md");
 
        String result = toolProvider.exportMarkdownReport(title, content, filename);
        return ResponseEntity.ok(result);
    }
}
