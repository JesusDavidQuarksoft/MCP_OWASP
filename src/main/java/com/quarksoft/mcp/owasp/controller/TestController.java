package com.quarksoft.mcp.owasp.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/test")
public class TestController {

    @Value("${zap.api.url}")
    private String zapApiUrl;

    @Value("${zap.api.key}")
    private String zapApiKey;

    @GetMapping("/zap-connection")
    public ResponseEntity<Map<String, Object>> testZapConnection() {
        Map<String, Object> result = new HashMap<>();
        
        // Probar diferentes endpoints
        String[] testUrls = {
            zapApiUrl + "/JSON/core/view/version/",
            zapApiUrl + "/JSON/core/view/version/?apikey=" + zapApiKey,
            zapApiUrl + "/OTHER/core/other/jsonreport/",
            zapApiUrl + "/html/"
        };
        
        for (String testUrl : testUrls) {
            try {
                URL url = new URL(testUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(3000);
                conn.setReadTimeout(3000);
                
                int responseCode = conn.getResponseCode();
                
                if (responseCode == 200) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();
                    
                    result.put("success", true);
                    result.put("responseCode", responseCode);
                    result.put("zapUrl", zapApiUrl);
                    result.put("workingUrl", testUrl);
                    result.put("response", response.substring(0, Math.min(response.length(), 200)));
                    result.put("message", "✅ ZAP API está accesible en: " + testUrl);
                    return ResponseEntity.ok(result);
                }
                
            } catch (Exception e) {
                // Continuar probando otras URLs
            }
        }
        
        result.put("success", false);
        result.put("zapUrl", zapApiUrl);
        result.put("message", "❌ No se pudo conectar a ZAP en ningún endpoint");
        result.put("testedUrls", testUrls);
        
        return ResponseEntity.ok(result);
    }
}
