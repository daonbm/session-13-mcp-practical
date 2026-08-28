package com.example.mcpdemo.config;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientSseClientTransport;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class McpClientConfig {

    private McpSyncClient mcpSyncClient;

    public synchronized McpSyncClient getMcpClient() {
        if (this.mcpSyncClient == null) {
            log.info("=======================================================================");
            log.info("   ĐANG KHỞI TẠO MCP CLIENT (MODEL CONTEXT PROTOCOL CLIENT ENGINE)    ");
            log.info("=======================================================================");
            log.info("[MCP CLIENT] Kết nối tới HTTP SSE Endpoint của Server: http://localhost:8080");
            try {
                // Tạo transport kết nối SSE của Server
                var transport = HttpClientSseClientTransport.builder("http://localhost:8080").build();
                
                // Khởi tạo client đồng bộ
                this.mcpSyncClient = McpClient.sync(transport)
                        .requestTimeout(Duration.ofSeconds(60))
                        .build();
 
                log.info("[MCP CLIENT] Đang thực hiện handshake với MCP Server...");
                this.mcpSyncClient.initialize();
                log.info("[MCP CLIENT] Kết nối bắt tay và đồng bộ hóa thành công!");
                log.info("=======================================================================");
            } catch (Exception e) {
                log.error("[MCP CLIENT ERROR] Bắt tay thất bại!", e);
                throw new IllegalStateException("Không thể kết nối và bắt tay tới MCP Server: " + e.getMessage(), e);
            }
        }
        return this.mcpSyncClient;
    }

    public String fetchResourceContent(String uri) {
        log.info("[MCP CLIENT REQUEST] Đang gửi yêu cầu đọc Resource tới MCP Server: {}", uri);
        try {
            var client = getMcpClient();
            var request = new io.modelcontextprotocol.spec.McpSchema.ReadResourceRequest(uri);
            var response = client.readResource(request);
 
            if (response.contents() != null && !response.contents().isEmpty()) {
                var content = response.contents().get(0);
                if (content instanceof io.modelcontextprotocol.spec.McpSchema.TextResourceContents textContent) {
                    log.info("[MCP CLIENT RESPONSE] Đọc tài nguyên thành công!");
                    return textContent.text();
                }
            }
            throw new IllegalArgumentException("Nội dung Resource rỗng hoặc không phải định dạng text");
        } catch (Exception e) {
            log.error("[MCP CLIENT ERROR] Lỗi đọc tài nguyên: {}", uri, e);
            throw new IllegalArgumentException("Lỗi khi đọc Resource cho URI: " + uri, e);
        }
    }
}
