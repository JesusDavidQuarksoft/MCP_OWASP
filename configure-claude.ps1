# Script para configurar Claude Desktop con el servidor MCP

Write-Host "Configurando Claude Desktop..." -ForegroundColor Cyan

$claudeConfigPath = "$env:APPDATA\Claude\claude_desktop_config.json"
$sourceConfig = "claude_desktop_config.json"

# Verificar que el archivo de configuración existe
if (-not (Test-Path $sourceConfig)) {
    Write-Host "Error: No se encontro el archivo de configuracion $sourceConfig" -ForegroundColor Red
    exit 1
}

# Crear el directorio si no existe
$claudeDir = Split-Path -Parent $claudeConfigPath
if (-not (Test-Path $claudeDir)) {
    Write-Host "Creando directorio: $claudeDir" -ForegroundColor Yellow
    New-Item -ItemType Directory -Path $claudeDir -Force | Out-Null
}

# Copiar la configuración
Write-Host "Copiando configuracion a: $claudeConfigPath" -ForegroundColor Green
Copy-Item -Path $sourceConfig -Destination $claudeConfigPath -Force

Write-Host "`nConfiguracion completada!" -ForegroundColor Green
Write-Host "`nPasos siguientes:" -ForegroundColor Yellow
Write-Host "1. Asegurate de que OWASP ZAP este corriendo (docker-compose up -d)" -ForegroundColor White
Write-Host "2. Cierra completamente Claude Desktop si esta abierto" -ForegroundColor White
Write-Host "3. Abre Claude Desktop nuevamente" -ForegroundColor White
Write-Host "4. Verifica que el servidor 'owasp-zap' aparezca en la lista de servidores MCP" -ForegroundColor White
Write-Host "`nUbicacion de la configuracion: $claudeConfigPath" -ForegroundColor Cyan
