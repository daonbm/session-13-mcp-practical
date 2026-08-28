package com.example.mcpdemo.mcp.resource;

import com.example.mcpdemo.service.InternalDatabaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class InternalDataResourceProvider {

    private final InternalDatabaseService databaseService;

    public record McpResourceRegistration(
            String uri,
            String name,
            String description,
            String mimeType
    ) {}

    public Map<String, McpResourceRegistration> getAvailableResources() {
        Map<String, McpResourceRegistration> map = new HashMap<>();
        
        map.put("sales://reports/daily-sales", new McpResourceRegistration(
                "sales://reports/daily-sales",
                "Daily Sales Report",
                "Dữ liệu chi tiết doanh số bán hàng trong ngày dưới dạng JSON",
                "application/json"
        ));
        
        map.put("db://customers/summary", new McpResourceRegistration(
                "db://customers/summary",
                "Customer Analytics Summary",
                "Thống kê tổng quan phân khúc và số lượng khách hàng",
                "application/json"
        ));
 
        map.put("system://config/internal", new McpResourceRegistration(
                "system://config/internal",
                "Internal Business Guidelines",
                "Quy tắc và chỉ thị định dạng báo cáo kinh doanh nội bộ",
                "text/plain"
        ));
 
        return map;
    }
 
    public Optional<String> readResourceContent(String uri) {
        log.info("[MCP SERVER] Nhận yêu cầu đọc MCP Resource qua URI: {}", uri);
 
        return switch (uri) {
            case "sales://reports/daily-sales" -> Optional.of(databaseService.getDailySalesData());
            case "db://customers/summary" -> Optional.of(databaseService.getCustomerSummaryData());
            case "system://config/internal" -> Optional.of(databaseService.getInternalSystemConfig());
            default -> {
                log.warn("[MCP SERVER] Không tìm thấy MCP Resource cho URI: {}", uri);
                yield Optional.empty();
            }
        };
    }
}
