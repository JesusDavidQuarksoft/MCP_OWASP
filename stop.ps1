# Script para detener el proyecto MCP OWASP ZAP

Write-Host "Deteniendo MCP OWASP ZAP Server..." -ForegroundColor Yellow

# Detener contenedor de ZAP
Write-Host "`nDeteniendo contenedor OWASP ZAP..." -ForegroundColor Cyan
docker-compose down

if ($LASTEXITCODE -eq 0) {
    Write-Host "Contenedor ZAP detenido" -ForegroundColor Green
} else {
    Write-Host "Error al detener el contenedor ZAP" -ForegroundColor Red
}

Write-Host "`nLimpieza completada" -ForegroundColor Green
