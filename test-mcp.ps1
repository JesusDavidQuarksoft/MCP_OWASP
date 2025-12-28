# Script para probar el servidor MCP manualmente

Write-Host "Probando servidor MCP..." -ForegroundColor Cyan

# Mensaje de inicialización
$initMessage = '{"jsonrpc":"2.0","id":1,"method":"initialize","params":{}}'

Write-Host "`nEnviando mensaje de inicializacion..." -ForegroundColor Yellow
Write-Host $initMessage -ForegroundColor Gray

# Ejecutar y enviar el mensaje
echo $initMessage | java -jar target/mcp-owasp-zap-1.0.0.jar

Write-Host "`n`nSi ves una respuesta JSON arriba, el servidor funciona correctamente!" -ForegroundColor Green
Write-Host "Ahora puedes configurar Claude Desktop con el archivo claude_desktop_config.json" -ForegroundColor Green
