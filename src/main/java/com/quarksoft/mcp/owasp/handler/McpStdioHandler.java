package com.quarksoft.mcp.owasp.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quarksoft.mcp.owasp.service.McpToolService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.*;

@Component
public class McpStdioHandler implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(McpStdioHandler.class);
    private final ObjectMapper objectMapper;
    private final McpToolService mcpToolService;

    public McpStdioHandler(McpToolService mcpToolService) {
        this.mcpToolService = mcpToolService;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public void run(String... args) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String line;

        while ((line = reader.readLine()) != null) {
            try {
                processMessage(line);
            } catch (Exception e) {
                // No enviar error si no hay id (notificaciones)
                // Los errores se manejan dentro de processMessage
            }
        }
    }

    private void processMessage(String message) throws Exception {
        @SuppressWarnings("unchecked")
        Map<String, Object> request = objectMapper.readValue(message, Map.class);
        
        String jsonrpc = (String) request.get("jsonrpc");
        String method = (String) request.get("method");
        Object id = request.get("id");
        
        @SuppressWarnings("unchecked")
        Map<String, Object> params = (Map<String, Object>) request.getOrDefault("params", new HashMap<>());

        // Las notificaciones no tienen 'id' y no requieren respuesta
        if (method != null && method.startsWith("notifications/")) {
            return; // Ignorar notificaciones
        }

        if (!"2.0".equals(jsonrpc)) {
            sendError(id, -32600, "Invalid Request: jsonrpc must be '2.0'");
            return;
        }

        Map<String, Object> response = new HashMap<>();
        response.put("jsonrpc", "2.0");
        response.put("id", id);

        try {
            switch (method) {
                case "initialize" -> response.put("result", handleInitialize(params));
                case "initialized" -> response.put("result", new HashMap<>());
                case "tools/list" -> response.put("result", handleToolsList());
                case "tools/call" -> response.put("result", handleToolsCall(params));
                case "resources/list" -> response.put("result", Map.of("resources", List.of()));
                case "prompts/list" -> response.put("result", Map.of("prompts", List.of()));
                default -> {
                    sendError(id, -32601, "Method not found: " + method);
                    return;
                }
            }
            sendResponse(response);
        } catch (Exception e) {
            if (id != null) {
                sendError(id, -32603, "Error interno: " + e.getMessage());
            }
        }
    }

    private Map<String, Object> handleInitialize(Map<String, Object> params) {
        return Map.of(
            "protocolVersion", "2024-11-05",
            "serverInfo", Map.of(
                "name", "owasp-zap",
                "version", "1.0.0"
            ),
            "capabilities", Map.of(
                "tools", Map.of(),
                "resources", Map.of(),
                "prompts", Map.of()
            )
        );
    }

    private Map<String, Object> handleToolsList() {
        List<Map<String, Object>> tools = new ArrayList<>();
        
        mcpToolService.listTools().forEach(tool -> {
            tools.add(Map.of(
                "name", tool.getName(),
                "description", tool.getDescription(),
                "inputSchema", tool.getInputSchema()
            ));
        });
        
        return Map.of("tools", tools);
    }

    private Map<String, Object> handleToolsCall(Map<String, Object> params) throws Exception {
        String toolName = (String) params.get("name");
        
        @SuppressWarnings("unchecked")
        Map<String, Object> arguments = (Map<String, Object>) params.getOrDefault("arguments", new HashMap<>());
        
        Object result = mcpToolService.executeTool(toolName, arguments);
        String resultText = result instanceof String ? (String) result : 
                          objectMapper.writeValueAsString(result);
        
        return Map.of(
            "content", List.of(Map.of(
                "type", "text",
                "text", resultText
            ))
        );
    }

    private void sendResponse(Map<String, Object> response) throws Exception {
        String json = objectMapper.writeValueAsString(response);
        System.out.println(json);
        System.out.flush();
    }

    private void sendError(Object id, int code, String message) throws Exception {
        Map<String, Object> error = new HashMap<>();
        error.put("jsonrpc", "2.0");
        error.put("id", id);
        
        Map<String, Object> errorDetail = new HashMap<>();
        errorDetail.put("code", code);
        errorDetail.put("message", message);
        error.put("error", errorDetail);
        
        sendResponse(error);
    }
}
