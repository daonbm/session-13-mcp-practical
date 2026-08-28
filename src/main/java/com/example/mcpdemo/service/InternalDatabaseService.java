package com.example.mcpdemo.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class InternalDatabaseService {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String getDailySalesData() {
        try {
            // Lấy thông tin tóm tắt mới nhất từ daily_sales_summary
            Map<String, Object> summary = jdbcTemplate.queryForMap(
                "SELECT report_date, currency, total_revenue, total_orders, system_status " +
                "FROM daily_sales_summary ORDER BY report_date DESC LIMIT 1"
            );
 
            java.sql.Date reportDate = (java.sql.Date) summary.get("report_date");
 
            // Lấy breakdown phân khúc hàng hóa
            List<Map<String, Object>> categoryBreakdown = jdbcTemplate.queryForList(
                "SELECT category, revenue, units_sold FROM category_sales WHERE report_date = ?",
                reportDate
            );
 
            // Lấy sản phẩm bán chạy nhất
            List<Map<String, Object>> topSellingProducts = jdbcTemplate.queryForList(
                "SELECT name, revenue, quantity FROM top_selling_products WHERE report_date = ?",
                reportDate
            );
 
            Map<String, Object> result = new HashMap<>();
            result.put("reportDate", reportDate.toString());
            result.put("currency", summary.get("currency"));
            result.put("totalRevenue", summary.get("total_revenue"));
            result.put("totalOrders", summary.get("total_orders"));
            result.put("categoryBreakdown", categoryBreakdown);
            result.put("topSellingProducts", topSellingProducts);
            result.put("systemStatus", summary.get("system_status"));
 
            return objectMapper.writeValueAsString(result);
        } catch (Exception e) {
            log.error("Lỗi truy vấn daily sales từ H2 database", e);
            return "{\"error\": \"Lỗi truy vấn CSDL: " + e.getMessage() + "\"}";
        }
    }
 
    public String getCustomerSummaryData() {
        try {
            // Lấy thông tin tóm tắt khách hàng
            Map<String, Object> summary = jdbcTemplate.queryForMap(
                "SELECT total_customers, active_members, churn_rate_percentage FROM customers_summary LIMIT 1"
            );
 
            // Lấy phân khúc
            List<Map<String, Object>> segments = jdbcTemplate.queryForList(
                "SELECT segment_name, customer_count, average_spend FROM customers_segmentation"
            );
 
            Map<String, Object> segmentation = new HashMap<>();
            for (Map<String, Object> row : segments) {
                Map<String, Object> segmentDetail = new HashMap<>();
                segmentDetail.put("count", row.get("customer_count"));
                segmentDetail.put("averageSpend", row.get("average_spend"));
                segmentation.put((String) row.get("segment_name"), segmentDetail);
            }
 
            Map<String, Object> result = new HashMap<>();
            result.put("totalCustomers", summary.get("total_customers"));
            result.put("activeMembers", summary.get("active_members"));
            result.put("segmentation", segmentation);
            result.put("churnRatePercentage", summary.get("churn_rate_percentage"));
 
            return objectMapper.writeValueAsString(result);
        } catch (Exception e) {
            log.error("Lỗi truy vấn customer summary từ H2 database", e);
            return "{\"error\": \"Lỗi truy vấn CSDL: " + e.getMessage() + "\"}";
        }
    }

    public String getInternalSystemConfig() {
        try {
            String value = jdbcTemplate.queryForObject(
                "SELECT config_value FROM system_config WHERE config_key = 'guideline_text'",
                String.class
            );
            return value != null ? value : "Chưa cấu hình guideline nội bộ.";
        } catch (Exception e) {
            log.error("Lỗi truy vấn system config từ H2 database", e);
            return "CHỈ THỊ ĐỊNH DẠNG BÁO CÁO NỘI BỘ (BUSINESS GUIDELINES):\nLỗi đọc cấu hình CSDL: " + e.getMessage();
        }
    }
}
