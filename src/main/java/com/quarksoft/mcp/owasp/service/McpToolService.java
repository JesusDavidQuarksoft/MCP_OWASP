package com.quarksoft.mcp.owasp.service;

import com.quarksoft.mcp.owasp.model.McpTool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class McpToolService {

    private static final Logger log = LoggerFactory.getLogger(McpToolService.class);
    
    private final ZapService zapService;

    public McpToolService(ZapService zapService) {
        this.zapService = zapService;
    }

    /**
     * Lista todas las herramientas MCP disponibles
     */
    public List<McpTool> listTools() {
        List<McpTool> tools = new ArrayList<>();

        // zap_spider_scan
        tools.add(new McpTool(
                "zap_spider_scan",
                "Inicia un escaneo spider para descubrir URLs en un sitio web",
                Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "targetUrl", Map.of(
                                        "type", "string",
                                        "description", "URL objetivo a escanear"
                                )
                        ),
                        "required", List.of("targetUrl")
                )
        ));

        // zap_active_scan
        tools.add(new McpTool(
                "zap_active_scan",
                "Inicia un escaneo activo de vulnerabilidades. NOTA: Ejecuta automáticamente un spider scan breve primero. Para mayor control, usa zap_full_scan.",
                Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "targetUrl", Map.of(
                                        "type", "string",
                                        "description", "URL objetivo a escanear"
                                )
                        ),
                        "required", List.of("targetUrl")
                )
        ));

        // zap_get_alerts
        tools.add(new McpTool(
                "zap_get_alerts",
                "Obtiene todas las alertas de seguridad encontradas",
                Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "baseUrl", Map.of(
                                        "type", "string",
                                        "description", "URL base para filtrar alertas (opcional)"
                                )
                        ),
                        "required", List.of()
                )
        ));

        // zap_get_alerts_summary
        tools.add(new McpTool(
                "zap_get_alerts_summary",
                "Obtiene un resumen de las alertas por nivel de riesgo",
                Map.of(
                        "type", "object",
                        "properties", Map.of(),
                        "required", List.of()
                )
        ));

        // zap_generate_report
        tools.add(new McpTool(
                "zap_generate_report",
                "Genera un reporte de los hallazgos de seguridad",
                Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "format", Map.of(
                                        "type", "string",
                                        "description", "Formato del reporte: html, json, xml",
                                        "enum", List.of("html", "json", "xml")
                                ),
                                "outputPath", Map.of(
                                        "type", "string",
                                        "description", "Ruta donde guardar el reporte"
                                )
                        ),
                        "required", List.of("format", "outputPath")
                )
        ));

        // zap_get_scan_status
        tools.add(new McpTool(
                "zap_get_scan_status",
                "Obtiene el estado de progreso de un escaneo",
                Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "scanId", Map.of(
                                        "type", "string",
                                        "description", "ID del escaneo"
                                ),
                                "scanType", Map.of(
                                        "type", "string",
                                        "description", "Tipo de escaneo: spider o active",
                                        "enum", List.of("spider", "active")
                                )
                        ),
                        "required", List.of("scanId", "scanType")
                )
        ));

        // zap_stop_scan
        tools.add(new McpTool(
                "zap_stop_scan",
                "Detiene un escaneo activo en progreso",
                Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "scanId", Map.of(
                                        "type", "string",
                                        "description", "ID del escaneo a detener"
                                )
                        ),
                        "required", List.of("scanId")
                )
        ));

        // zap_get_spider_results
        tools.add(new McpTool(
                "zap_get_spider_results",
                "Obtiene las URLs descubiertas por el spider",
                Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "scanId", Map.of(
                                        "type", "string",
                                        "description", "ID del spider scan"
                                )
                        ),
                        "required", List.of("scanId")
                )
        ));

        // zap_clear_session
        tools.add(new McpTool(
                "zap_clear_session",
                "Limpia la sesión actual de ZAP y todos los datos escaneados",
                Map.of(
                        "type", "object",
                        "properties", Map.of(),
                        "required", List.of()
                )
        ));

        // zap_full_scan (nuevo)
        tools.add(new McpTool(
                "zap_full_scan",
                "Ejecuta un escaneo completo: spider + active scan + reporte",
                Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "targetUrl", Map.of(
                                        "type", "string",
                                        "description", "URL objetivo a escanear"
                                ),
                                "waitForCompletion", Map.of(
                                        "type", "boolean",
                                        "description", "Esperar a que complete el escaneo (opcional, default: false)"
                                )
                        ),
                        "required", List.of("targetUrl")
                )
        ));

        return tools;
    }

    /**
     * Ejecuta una herramienta MCP específica
     */
    public Object executeTool(String toolName, Map<String, Object> params) {
        log.info("Ejecutando herramienta MCP: {}", toolName);

        switch (toolName) {
            case "zap_spider_scan":
                return executeSpiderScan(params);
            
            case "zap_active_scan":
                return executeActiveScan(params);
            
            case "zap_get_alerts":
                return executeGetAlerts(params);
            
            case "zap_get_alerts_summary":
                return zapService.getAlertsSummary();
            
            case "zap_generate_report":
                return executeGenerateReport(params);
            
            case "zap_get_scan_status":
                return executeGetScanStatus(params);
            
            case "zap_stop_scan":
                return executeStopScan(params);
            
            case "zap_get_spider_results":
                return executeGetSpiderResults(params);
            
            case "zap_clear_session":
                zapService.clearSession();
                return Map.of("message", "Sesión limpiada exitosamente");
            
            case "zap_full_scan":
                return executeFullScan(params);
            
            default:
                throw new IllegalArgumentException("Herramienta no encontrada: " + toolName);
        }
    }

    private Map<String, Object> executeSpiderScan(Map<String, Object> params) {
        String targetUrl = (String) params.get("targetUrl");
        if (targetUrl == null || targetUrl.isEmpty()) {
            throw new IllegalArgumentException("targetUrl es requerido");
        }
        String scanId = zapService.startSpiderScan(targetUrl);
        return Map.of(
                "scanId", scanId,
                "targetUrl", targetUrl,
                "status", "iniciado"
        );
    }

    private Map<String, Object> executeActiveScan(Map<String, Object> params) {
        String targetUrl = (String) params.get("targetUrl");
        if (targetUrl == null || targetUrl.isEmpty()) {
            throw new IllegalArgumentException("targetUrl es requerido");
        }
        String scanId = zapService.startActiveScan(targetUrl);
        return Map.of(
                "scanId", scanId,
                "targetUrl", targetUrl,
                "status", "iniciado"
        );
    }

    private List<Map<String, String>> executeGetAlerts(Map<String, Object> params) {
        String baseUrl = (String) params.get("baseUrl");
        return zapService.getAlerts(baseUrl);
    }

    private Map<String, String> executeGenerateReport(Map<String, Object> params) {
        String format = (String) params.get("format");
        String outputPath = (String) params.get("outputPath");
        
        if (format == null || outputPath == null) {
            throw new IllegalArgumentException("format y outputPath son requeridos");
        }
        
        String path = zapService.generateReport(format, outputPath);
        return Map.of(
                "format", format,
                "outputPath", path,
                "status", "generado"
        );
    }

    private Map<String, Object> executeGetScanStatus(Map<String, Object> params) {
        String scanId = (String) params.get("scanId");
        String scanType = (String) params.get("scanType");
        
        if (scanId == null || scanType == null) {
            throw new IllegalArgumentException("scanId y scanType son requeridos");
        }
        
        int progress;
        if ("spider".equalsIgnoreCase(scanType)) {
            progress = zapService.getSpiderScanStatus(scanId);
        } else if ("active".equalsIgnoreCase(scanType)) {
            progress = zapService.getActiveScanStatus(scanId);
        } else {
            throw new IllegalArgumentException("scanType debe ser 'spider' o 'active'");
        }
        
        return Map.of(
                "scanId", scanId,
                "scanType", scanType,
                "progress", progress,
                "status", progress == 100 ? "completado" : "en progreso"
        );
    }

    private Map<String, String> executeStopScan(Map<String, Object> params) {
        String scanId = (String) params.get("scanId");
        if (scanId == null) {
            throw new IllegalArgumentException("scanId es requerido");
        }
        zapService.stopScan(scanId);
        return Map.of(
                "scanId", scanId,
                "status", "detenido"
        );
    }

    private Map<String, Object> executeGetSpiderResults(Map<String, Object> params) {
        String scanId = (String) params.get("scanId");
        if (scanId == null) {
            throw new IllegalArgumentException("scanId es requerido");
        }
        List<String> urls = zapService.getSpiderResults(scanId);
        return Map.of(
                "scanId", scanId,
                "urlCount", urls.size(),
                "urls", urls
        );
    }

    private Map<String, Object> executeFullScan(Map<String, Object> params) {
        String targetUrl = (String) params.get("targetUrl");
        Boolean waitForCompletion = params.containsKey("waitForCompletion") ? 
                (Boolean) params.get("waitForCompletion") : false;
        
        if (targetUrl == null || targetUrl.isEmpty()) {
            throw new IllegalArgumentException("targetUrl es requerido");
        }

        try {
            Map<String, Object> result = new HashMap<>();
            result.put("targetUrl", targetUrl);
            result.put("status", "en progreso");
            
            // 1. Iniciar spider scan
            log.info("Paso 1/3: Iniciando spider scan...");
            String spiderScanId = zapService.startSpiderScan(targetUrl);
            result.put("spiderScanId", spiderScanId);
            
            if (waitForCompletion) {
                // Esperar a que el spider complete
                log.info("Esperando a que el spider scan complete...");
                int progress = 0;
                while (progress < 100) {
                    Thread.sleep(2000);
                    progress = zapService.getSpiderScanStatus(spiderScanId);
                    log.info("Spider scan progress: {}%", progress);
                }
                result.put("spiderStatus", "completado");
                
                // 2. Iniciar active scan
                log.info("Paso 2/3: Iniciando active scan...");
                String activeScanId = zapService.startActiveScan(targetUrl);
                result.put("activeScanId", activeScanId);
                
                // Esperar a que el active scan complete
                log.info("Esperando a que el active scan complete...");
                progress = 0;
                while (progress < 100) {
                    Thread.sleep(5000);
                    progress = zapService.getActiveScanStatus(activeScanId);
                    log.info("Active scan progress: {}%", progress);
                }
                result.put("activeStatus", "completado");
                
                // 3. Obtener alertas
                log.info("Paso 3/3: Obteniendo alertas...");
                List<Map<String, String>> alerts = zapService.getAlerts(targetUrl);
                result.put("alertCount", alerts.size());
                result.put("alerts", alerts);
                result.put("status", "completado");
            } else {
                result.put("message", "Spider scan iniciado. Usa zap_get_scan_status para monitorear el progreso, luego ejecuta zap_active_scan.");
            }
            
            return result;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Full scan interrupted: " + e.getMessage(), e);
        }
    }
}
