# Script para simular la comunicación MCP de Claude Desktop

Write-Host "Simulando comunicacion MCP de Claude Desktop..." -ForegroundColor Cyan
Write-Host ""

# Iniciar el servidor en segundo plano
$process = Start-Process -FilePath "java" -ArgumentList "-jar", "target/mcp-owasp-zap-1.0.0.jar" -NoNewWindow -PassThru -RedirectStandardInput "stdin.txt" -RedirectStandardOutput "stdout.txt"

Write-Host "Esperando 3 segundos a que el servidor inicie..." -ForegroundColor Yellow
Start-Sleep -Seconds 3

# Crear archivo de entrada con mensajes MCP
@'
{"jsonrpc":"2.0","id":1,"method":"initialize","params":{}}
{"jsonrpc":"2.0","method":"notifications/initialized"}
{"jsonrpc":"2.0","id":2,"method":"tools/list","params":{}}
'@ | Out-File -FilePath "stdin.txt" -Encoding UTF8

Write-Host "Enviando mensajes al servidor..." -ForegroundColor Green
Start-Sleep -Seconds 2

# Leer la respuesta
if (Test-Path "stdout.txt") {
    Write-Host "`nRespuestas del servidor:" -ForegroundColor Green
    Get-Content "stdout.txt"
} else {
    Write-Host "`nNo se recibieron respuestas" -ForegroundColor Red
}

# Detener el proceso
Stop-Process -Id $process.Id -Force -ErrorAction SilentlyContinue

# Limpiar archivos temporales
Remove-Item "stdin.txt" -ErrorAction SilentlyContinue
Remove-Item "stdout.txt" -ErrorAction SilentlyContinue

Write-Host "`n`nPrueba completada!" -ForegroundColor Green
