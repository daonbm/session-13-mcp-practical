package com.example.mcpdemo.config;

import com.example.mcpdemo.service.InternalDatabaseService;
import io.modelcontextprotocol.server.McpServerFeatures;
import io.modelcontextprotocol.spec.McpSchema;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class McpServerConfig {

    private final InternalDatabaseService databaseService;

    @Bean
    public List<McpServerFeatures.SyncResourceSpecification> mcpResources() {
        log.info("[MCP SERVER CONFIG] Khởi tạo đăng ký các MCP Resources thực tế...");
 
        // 1. Resource: sales://reports/daily-sales
        var salesResource = McpSchema.Resource.builder()
                .uri("sales://reports/daily-sales")
                .name("Daily Sales Report")
                .description("Dữ liệu chi tiết doanh số bán hàng trong ngày dưới dạng JSON từ CSDL")
                .mimeType("application/json")
                .build();
        
        var salesRegistration = new McpServerFeatures.SyncResourceSpecification(
                salesResource,
                (exchange, request) -> {
                    log.info("[MCP SERVER RESOURCE READ] Đọc tài nguyên doanh số: {}", request.uri());
                    return new McpSchema.ReadResourceResult(
                            List.of(new McpSchema.TextResourceContents(
                                     request.uri(),
                                     "application/json",
                                     databaseService.getDailySalesData()
                             ))
                    );
                }
        ); 
 
        // 2. Resource: db://customers/summary
        var customerResource = McpSchema.Resource.builder()
                .uri("db://customers/summary")
                .name("Customer Analytics Summary")
                .description("Thống kê tổng quan phân khúc và số lượng khách hàng từ CSDL")
                .mimeType("application/json")
                .build();
        var customerRegistration = new McpServerFeatures.SyncResourceSpecification(
                customerResource,
                (exchange, request) -> {
                    log.info("[MCP SERVER RESOURCE READ] Đọc tài nguyên khách hàng: {}", request.uri());
                    return new McpSchema.ReadResourceResult(
                            List.of(new McpSchema.TextResourceContents(
                                     request.uri(),
                                     "application/json",
                                     databaseService.getCustomerSummaryData()
                             ))
                    );
                }
        );
 
        // 3. Resource: system://config/internal
        var systemConfigResource = McpSchema.Resource.builder()
                .uri("system://config/internal")
                .name("Internal Business Guidelines")
                .description("Quy tắc và chỉ thị định dạng báo cáo kinh doanh nội bộ từ CSDL")
                .mimeType("text/plain")
                .build();
        var systemConfigRegistration = new McpServerFeatures.SyncResourceSpecification(
                systemConfigResource,
                (exchange, request) -> {
                    log.info("[MCP SERVER RESOURCE READ] Đọc tài nguyên guideline: {}", request.uri());
                    return new McpSchema.ReadResourceResult(
                            List.of(new McpSchema.TextResourceContents(
                                     request.uri(),
                                     "text/plain",
                                     databaseService.getInternalSystemConfig()
                             ))
                    );
                }
        );
 
        return List.of(salesRegistration, customerRegistration, systemConfigRegistration);
    }

}
