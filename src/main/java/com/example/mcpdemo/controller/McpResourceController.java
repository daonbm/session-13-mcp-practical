package com.example.mcpdemo.controller;

import com.example.mcpdemo.mcp.resource.InternalDataResourceProvider;
import com.example.mcpdemo.mcp.resource.InternalDataResourceProvider.McpResourceRegistration;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/mcp/resources")
@RequiredArgsConstructor
public class McpResourceController {

    private final InternalDataResourceProvider resourceProvider;

    @GetMapping
    public ResponseEntity<Map<String, McpResourceRegistration>> listAvailableResources() {
        return ResponseEntity.ok(resourceProvider.getAvailableResources());
    }
 
    @GetMapping("/read")
    public ResponseEntity<String> readResource(@RequestParam("uri") String uri) {
        return resourceProvider.readResourceContent(uri)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
