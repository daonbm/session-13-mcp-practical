package com.example.mcpdemo.mcp.tool;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataAnalysisToolProvider {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @McpTool(
        name = "calculateSalesMetrics",
        description = "Tính toán chuyên sâu các chỉ số kinh doanh: Tỉ lệ đóng góp của ngành hàng Điện tử, doanh thu trung bình trên mỗi đơn hàng (AOV), và so sánh với mục tiêu KPI."
    )
    public String calculateSalesMetrics(
            @McpToolParam(description = "Tổng doanh thu trong ngày (VND)") Double totalRevenue,
            @McpToolParam(description = "Tổng số lượng đơn hàng trong ngày") Integer totalOrders,
            @McpToolParam(description = "Doanh thu riêng của ngành hàng Điện tử (VND)") Double electronicsRevenue) {
        double rev = totalRevenue != null ? totalRevenue : 0.0;
        int orders = totalOrders != null ? totalOrders : 0;
        double elec = electronicsRevenue != null ? electronicsRevenue : 0.0;
 
        log.info("[MCP TOOL EXECUTION] Thực thi Tool 'calculateSalesMetrics' với totalRevenue={}, totalOrders={}, electronicsRevenue={}",
                rev, orders, elec);
 
        double aov = orders > 0 ? rev / orders : 0;
        double electronicsSharePercentage = rev > 0 ? (elec / rev) * 100 : 0;
        boolean isElectronicsTargetMet = electronicsSharePercentage >= 40.0;
 
        Map<String, Object> result = new HashMap<>();
        result.put("averageOrderValueVND", Math.round(aov));
        result.put("electronicsSharePercentage", Math.round(electronicsSharePercentage * 100.0) / 100.0);
        result.put("targetElectronicsShareMet", isElectronicsTargetMet);
        result.put("kpiStatus", isElectronicsTargetMet ? "ĐẠT CHỈ TIÊU KPI (>40%)" : "CHƯA ĐẠT CHỈ TIÊU KPI (<40%)");
        result.put("calculatedAt", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
 
        try {
            return objectMapper.writeValueAsString(result);
        } catch (Exception e) {
            log.error("Lỗi parse kết quả tính toán Tool", e);
            return "{\"error\": \"Không thể tính toán chỉ số\"}";
        }
    }

    @McpTool(
        name = "exportMarkdownReport",
        description = "Tạo và xuất file báo cáo định dạng Markdown (.md) lưu trữ trực tiếp vào hệ thống file của server."
    )
    public String exportMarkdownReport(
            @McpToolParam(description = "Tiêu đề của báo cáo phân tích") String reportTitle,
            @McpToolParam(description = "Nội dung chi tiết của báo cáo định dạng Markdown") String markdownContent,
            @McpToolParam(description = "Tên tệp tin Markdown đầu ra") String filename) {
        log.info("[MCP TOOL EXECUTION] Thực thi Tool 'exportMarkdownReport' - Title: {}, File: {}", reportTitle, filename);
 
        try {
            Path reportsDir = Paths.get("reports");
            if (!Files.exists(reportsDir)) {
                Files.createDirectories(reportsDir);
            }
 
            String safeTitle = (reportTitle == null || reportTitle.isBlank()) ? "Báo Cáo Phân Tích Dữ Liệu" : reportTitle;
            String safeContent = (markdownContent == null) ? "" : markdownContent;
            String finalFilename = (filename == null || filename.isBlank()) ? "sales_analysis_report.md" : filename;
 
            if (!finalFilename.endsWith(".md")) {
                finalFilename += ".md";
            }
 
            Path targetFile = reportsDir.resolve(finalFilename);
 
            StringBuilder fullMarkdown = new StringBuilder();
            fullMarkdown.append("# ").append(safeTitle).append("\n\n");
            fullMarkdown.append("> **Báo cáo được khởi tạo tự động bởi AI Data Analyst Agent qua giao thức MCP (Model Context Protocol)**\n");
            fullMarkdown.append("> **Thời gian xuất báo cáo:** ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))).append("\n\n");
            fullMarkdown.append("---\n\n");
            fullMarkdown.append(safeContent).append("\n\n");
            fullMarkdown.append("---\n");
            fullMarkdown.append("*Hệ thống Spring Boot MCP Server Engine v1.0*\n");
 
            try (FileWriter writer = new FileWriter(targetFile.toFile())) {
                writer.write(fullMarkdown.toString());
            }
 
            String absolutePath = targetFile.toAbsolutePath().toString();
            log.info("[MCP TOOL SUCCESS] Đã xuất thành công file báo cáo Markdown tại: {}", absolutePath);
 
            Map<String, String> response = new HashMap<>();
            response.put("status", "SUCCESS");
            response.put("message", "File báo cáo đã được lưu trữ thành công");
            response.put("filePath", absolutePath);
            response.put("fileName", finalFilename);
 
            return objectMapper.writeValueAsString(response);
 
        } catch (Exception e) {
            log.error("Lỗi khi xuất file Markdown báo cáo", e);
            return "{\"status\": \"ERROR\", \"message\": \"" + e.getMessage() + "\"}";
        }
     }
 
    @McpTool(
        name = "execute_data_mutation",
        description = "Thực thi câu lệnh SQL chỉnh sửa dữ liệu (INSERT, UPDATE, DELETE) an toàn trên CSDL H2."
    )
    public String executeDataMutation(
            @McpToolParam(description = "Câu lệnh truy vấn SQL thay đổi dữ liệu") String sqlQuery) {
        log.info("[MCP TOOL EXECUTION] Thực thi SQL Mutation: {}", sqlQuery);
        try {
            int rows = jdbcTemplate.update(sqlQuery);
            Map<String, Object> response = new HashMap<>();
            response.put("status", "SUCCESS");
            response.put("message", "Thực thi thành công");
            response.put("affectedRows", rows);
            return objectMapper.writeValueAsString(response);
        } catch (Exception e) {
            log.error("Lỗi thực thi SQL Mutation", e);
            return "{\"status\": \"ERROR\", \"message\": \"" + e.getMessage() + "\"}";
        }
    }
}
