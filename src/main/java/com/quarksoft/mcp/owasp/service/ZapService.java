package com.quarksoft.mcp.owasp.service;

import com.quarksoft.mcp.owasp.config.ZapConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.zaproxy.clientapi.core.ApiResponse;
import org.zaproxy.clientapi.core.ApiResponseElement;
import org.zaproxy.clientapi.core.ApiResponseList;
import org.zaproxy.clientapi.core.ApiResponseSet;
import org.zaproxy.clientapi.core.ClientApi;
import org.zaproxy.clientapi.core.ClientApiException;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ZapService {

    private static final Logger log = LoggerFactory.getLogger(ZapService.class);
    
    private final ClientApi zapApi;

    public ZapService(ZapConfig zapConfig) {
        String host = extractHost(zapConfig.getUrl());
        int port = extractPort(zapConfig.getUrl());
        this.zapApi = new ClientApi(host, port, zapConfig.getKey());
        log.info("ZAP API Client inicializado en {}:{}", host, port);
    }

    private String extractHost(String url) {
        return url.replaceAll("https?://", "").split(":")[0];
    }

    private int extractPort(String url) {
        String[] parts = url.replaceAll("https?://", "").split(":");
        return parts.length > 1 ? Integer.parseInt(parts[1]) : 8090;
    }

    /**
     * Inicia un escaneo spider en la URL objetivo
     */
    public String startSpiderScan(String targetUrl) {
        try {
            log.info("Iniciando spider scan en: {}", targetUrl);
            ApiResponse response = zapApi.spider.scan(targetUrl, null, null, null, null);
            String scanId = ((ApiResponseElement) response).getValue();
            log.info("Spider scan iniciado con ID: {}", scanId);
            return scanId;
        } catch (ClientApiException e) {
            log.error("Error al iniciar spider scan", e);
            throw new RuntimeException("Error al iniciar spider scan: " + e.getMessage(), e);
        }
    }

    /**
     * Obtiene el estado de un spider scan
     */
    public int getSpiderScanStatus(String scanId) {
        try {
            ApiResponse response = zapApi.spider.status(scanId);
            return Integer.parseInt(((ApiResponseElement) response).getValue());
        } catch (ClientApiException e) {
            log.error("Error al obtener estado del spider scan", e);
            throw new RuntimeException("Error al obtener estado del spider scan: " + e.getMessage(), e);
        }
    }

    /**
     * Inicia un escaneo activo en la URL objetivo
     * Ejecuta un spider scan completo primero para asegurar que la URL esté en el árbol
     */
    public String startActiveScan(String targetUrl) {
        try {
            log.info("Iniciando active scan en: {}", targetUrl);
            
            // Estrategia 1: Acceder a la URL directamente
            log.info("Paso 1: Accediendo a la URL para agregarla al site tree...");
            try {
                zapApi.core.accessUrl(targetUrl, "true");
                Thread.sleep(2000); // Esperar más tiempo
            } catch (Exception e) {
                log.warn("Error en accessUrl: {}", e.getMessage());
            }
            
            // Estrategia 2: Ejecutar spider scan y ESPERAR a que complete
            log.info("Paso 2: Ejecutando spider scan completo...");
            ApiResponse spiderResponse = zapApi.spider.scan(targetUrl, null, null, null, null);
            String spiderScanId = ((ApiResponseElement) spiderResponse).getValue();
            
            // Esperar a que el spider scan complete al 100%
            int progress = 0;
            int maxAttempts = 60; // 60 segundos máximo
            int attempts = 0;
            
            log.info("Esperando a que spider scan complete...");
            while (progress < 100 && attempts < maxAttempts) {
                Thread.sleep(1000);
                attempts++;
                try {
                    progress = Integer.parseInt(((ApiResponseElement) zapApi.spider.status(spiderScanId)).getValue());
                    if (attempts % 5 == 0) {
                        log.info("Spider scan progreso: {}%", progress);
                    }
                } catch (Exception e) {
                    log.warn("Error verificando progreso: {}", e.getMessage());
                    break;
                }
            }
            
            log.info("Spider scan completado al {}%", progress);
            
            // Estrategia 3: Verificar que hay URLs en el árbol
            try {
                ApiResponseList urls = (ApiResponseList) zapApi.core.urls(targetUrl);
                log.info("URLs en el site tree: {}", urls.getItems().size());
                
                if (urls.getItems().isEmpty()) {
                    throw new RuntimeException("No se encontraron URLs en el site tree después del spider scan. " +
                            "Verifica que la URL sea accesible: " + targetUrl);
                }
            } catch (Exception e) {
                log.warn("No se pudo verificar URLs en el site tree: {}", e.getMessage());
            }
            
            // Ahora sí, iniciar el active scan
            log.info("Paso 3: Iniciando active scan...");
            ApiResponse response = zapApi.ascan.scan(targetUrl, "True", "False", null, null, null);
            String scanId = ((ApiResponseElement) response).getValue();
            log.info("Active scan iniciado con ID: {}", scanId);
            return scanId;
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Active scan interrupted: " + e.getMessage(), e);
        } catch (ClientApiException e) {
            log.error("Error al iniciar active scan", e);
            String errorMsg = "Failed to execute 'active' scan: " + e.getMessage();
            if (e.getMessage().contains("URL Not Found")) {
                errorMsg += "\n\nTip: La URL no pudo agregarse al site tree. " +
                           "Verifica que:\n" +
                           "1. La URL sea accesible desde donde corre ZAP\n" +
                           "2. El servidor web esté corriendo\n" +
                           "3. No haya problemas de red o firewall\n\n" +
                           "Alternativamente, usa 'zap_spider_scan' primero y espera a que complete, " +
                           "luego ejecuta 'zap_active_scan'.";
            }
            throw new RuntimeException(errorMsg, e);
        }
    }

    /**
     * Obtiene el estado de un escaneo activo
     */
    public int getActiveScanStatus(String scanId) {
        try {
            ApiResponse response = zapApi.ascan.status(scanId);
            return Integer.parseInt(((ApiResponseElement) response).getValue());
        } catch (ClientApiException e) {
            log.error("Error al obtener estado del active scan", e);
            throw new RuntimeException("Error al obtener estado del active scan: " + e.getMessage(), e);
        }
    }

    /**
     * Detiene un escaneo
     */
    public void stopScan(String scanId) {
        try {
            log.info("Deteniendo scan con ID: {}", scanId);
            zapApi.ascan.stop(scanId);
            log.info("Scan detenido exitosamente");
        } catch (ClientApiException e) {
            log.error("Error al detener scan", e);
            throw new RuntimeException("Error al detener scan: " + e.getMessage(), e);
        }
    }

    /**
     * Obtiene todas las alertas de seguridad
     */
    public List<Map<String, String>> getAlerts(String baseUrl) {
        try {
            log.info("Obteniendo alertas para: {}", baseUrl != null ? baseUrl : "todos los sitios");
            ApiResponseList response = (ApiResponseList) zapApi.core.alerts(baseUrl, null, null);
            
            List<Map<String, String>> alerts = new ArrayList<>();
            for (ApiResponse item : response.getItems()) {
                Map<String, String> alert = new HashMap<>();
                alert.put("alert", getElementValue(item, "alert"));
                alert.put("risk", getElementValue(item, "risk"));
                alert.put("confidence", getElementValue(item, "confidence"));
                alert.put("url", getElementValue(item, "url"));
                alert.put("description", getElementValue(item, "description"));
                alert.put("solution", getElementValue(item, "solution"));
                alerts.add(alert);
            }
            
            log.info("Se encontraron {} alertas", alerts.size());
            return alerts;
        } catch (ClientApiException e) {
            log.error("Error al obtener alertas", e);
            throw new RuntimeException("Error al obtener alertas: " + e.getMessage(), e);
        }
    }

    /**
     * Genera un reporte en el formato especificado
     */
    @SuppressWarnings("deprecation")
    public String generateReport(String format, String outputPath) {
        try {
            log.info("Generando reporte en formato: {}", format);
            byte[] reportData;
            
            switch (format.toLowerCase()) {
                case "html" -> reportData = zapApi.core.htmlreport();
                case "json" -> reportData = zapApi.core.jsonreport();
                case "xml" -> reportData = zapApi.core.xmlreport();
                default -> throw new IllegalArgumentException("Formato no soportado: " + format);
            }
            
            Files.write(Paths.get(outputPath), reportData);
            log.info("Reporte generado en: {}", outputPath);
            return outputPath;
        } catch (ClientApiException e) {
            log.error("Error al generar reporte", e);
            throw new RuntimeException("Error al generar reporte: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Error al escribir archivo de reporte", e);
            throw new RuntimeException("Error al escribir archivo de reporte: " + e.getMessage(), e);
        }
    }

    /**
     * Obtiene el resumen de alertas por nivel de riesgo
     */
    public Map<String, Integer> getAlertsSummary() {
        try {
            Map<String, Integer> summary = new HashMap<>();
            summary.put("high", Integer.valueOf(((ApiResponseElement) zapApi.core.numberOfAlerts("3")).getValue()));
            summary.put("medium", Integer.valueOf(((ApiResponseElement) zapApi.core.numberOfAlerts("2")).getValue()));
            summary.put("low", Integer.valueOf(((ApiResponseElement) zapApi.core.numberOfAlerts("1")).getValue()));
            summary.put("informational", Integer.valueOf(((ApiResponseElement) zapApi.core.numberOfAlerts("0")).getValue()));
            return summary;
        } catch (ClientApiException e) {
            log.error("Error al obtener resumen de alertas", e);
            throw new RuntimeException("Error al obtener resumen de alertas: " + e.getMessage(), e);
        }
    }

    /**
     * Limpia la sesión de ZAP
     */
    public void clearSession() {
        try {
            log.info("Limpiando sesión de ZAP");
            zapApi.core.newSession("", "true");
            log.info("Sesión limpiada exitosamente");
        } catch (ClientApiException e) {
            log.error("Error al limpiar sesión", e);
            throw new RuntimeException("Error al limpiar sesión: " + e.getMessage(), e);
        }
    }

    /**
     * Obtiene URLs descubiertas por el spider
     */
    public List<String> getSpiderResults(String scanId) {
        try {
            ApiResponseList response = (ApiResponseList) zapApi.spider.results(scanId);
            List<String> urls = new ArrayList<>();
            for (ApiResponse item : response.getItems()) {
                urls.add(((ApiResponseElement) item).getValue());
            }
            return urls;
        } catch (ClientApiException e) {
            log.error("Error al obtener resultados del spider", e);
            throw new RuntimeException("Error al obtener resultados del spider: " + e.getMessage(), e);
        }
    }

    private String getElementValue(ApiResponse response, String key) {
        try {
            if (response instanceof ApiResponseSet) {
                ApiResponseSet set = (ApiResponseSet) response;
                return set.getStringValue(key);
            }
            return "";
        } catch (Exception e) {
            return "";
        }
    }
}
