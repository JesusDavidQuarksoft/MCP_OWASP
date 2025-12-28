package com.quarksoft.mcp.owasp.controller;

import com.quarksoft.mcp.owasp.model.McpResponse;
import com.quarksoft.mcp.owasp.model.McpTool;
import com.quarksoft.mcp.owasp.service.McpToolService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/mcp")
public class McpController {

    private static final Logger log = LoggerFactory.getLogger(McpController.class);
    
    private final McpToolService mcpToolService;

    public McpController(McpToolService mcpToolService) {
        this.mcpToolService = mcpToolService;
    }

    /**
     * Lista todas las herramientas MCP disponibles
     */
    @GetMapping("/tools")
    public ResponseEntity<List<McpTool>> listTools() {
        log.info("Listando herramientas MCP disponibles");
        return ResponseEntity.ok(mcpToolService.listTools());
    }

    /**
     * Ejecuta una herramienta MCP específica
     */
    @PostMapping("/tools/{toolName}")
    public ResponseEntity<McpResponse> executeTool(
            @PathVariable String toolName,
            @RequestBody Map<String, Object> params) {
        try {
            log.info("Ejecutando herramienta: {} con parámetros: {}", toolName, params);
            Object result = mcpToolService.executeTool(toolName, params);
            return ResponseEntity.ok(McpResponse.success(result));
        } catch (Exception e) {
            log.error("Error ejecutando herramienta: {}", toolName, e);
            return ResponseEntity.badRequest().body(McpResponse.error(e.getMessage()));
        }
    }

    /**
     * Endpoint de estado del servidor MCP
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, String>> getStatus() {
        return ResponseEntity.ok(Map.of(
                "status", "running",
                "version", "1.0.0",
                "service", "MCP OWASP ZAP Server"
        ));
    }
}
