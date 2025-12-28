package com.quarksoft.mcp.owasp.controller;

import com.quarksoft.mcp.owasp.service.McpToolService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/mcp")
public class McpProtocolController {

    private static final Logger log = LoggerFactory.getLogger(McpProtocolController.class);
    
    private final McpToolService mcpToolService;

    public McpProtocolController(McpToolService mcpToolService) {
        this.mcpToolService = mcpToolService;
    }

    /**
     * Endpoint principal del protocolo MCP
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> handleMcpRequest(@RequestBody Map<String, Object> request) {
        try {
            String method = (String) request.get("method");
            Map<String, Object> params = (Map<String, Object>) request.getOrDefault("params", new HashMap<>());
            Object id = request.get("id");

            log.info("MCP Request - method: {}, id: {}", method, id);

            Map<String, Object> response = new HashMap<>();
            response.put("jsonrpc", "2.0");
            response.put("id", id);

            switch (method) {
                case "initialize":
                    response.put("result", handleInitialize(params));
                    break;
                    
                case "tools/list":
                    response.put("result", handleToolsList());
                    break;
                    
                case "tools/call":
                    response.put("result", handleToolsCall(params));
                    break;
                    
                default:
                    Map<String, Object> error = new HashMap<>();
                    error.put("code", -32601);
                    error.put("message", "Method not found: " + method);
                    response.put("error", error);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error procesando request MCP", e);
            Map<String, Object> response = new HashMap<>();
            response.put("jsonrpc", "2.0");
            response.put("id", request.get("id"));
            
            Map<String, Object> error = new HashMap<>();
            error.put("code", -32603);
            error.put("message", "Internal error: " + e.getMessage());
            response.put("error", error);
            
            return ResponseEntity.ok(response);
        }
    }

    private Map<String, Object> handleInitialize(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        result.put("protocolVersion", "2024-11-05");
        result.put("serverInfo", Map.of(
            "name", "OWASP ZAP MCP Server",
            "version", "1.0.0"
        ));
        result.put("capabilities", Map.of(
            "tools", Map.of()
        ));
        return result;
    }

    private Map<String, Object> handleToolsList() {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> tools = new ArrayList<>();
        
        mcpToolService.listTools().forEach(tool -> {
            Map<String, Object> toolMap = new HashMap<>();
            toolMap.put("name", tool.getName());
            toolMap.put("description", tool.getDescription());
            toolMap.put("inputSchema", tool.getInputSchema());
            tools.add(toolMap);
        });
        
        result.put("tools", tools);
        return result;
    }

    private Map<String, Object> handleToolsCall(Map<String, Object> params) {
        String toolName = (String) params.get("name");
        Map<String, Object> arguments = (Map<String, Object>) params.getOrDefault("arguments", new HashMap<>());
        
        Object toolResult = mcpToolService.executeTool(toolName, arguments);
        
        Map<String, Object> result = new HashMap<>();
        result.put("content", List.of(Map.of(
            "type", "text",
            "text", convertToJson(toolResult)
        )));
        
        return result;
    }

    private String convertToJson(Object obj) {
        try {
            if (obj instanceof String) {
                return (String) obj;
            }
            return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(obj);
        } catch (Exception e) {
            return obj.toString();
        }
    }
}
