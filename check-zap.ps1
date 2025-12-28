# Script para verificar si ZAP está listo

Write-Host "Verificando estado de OWASP ZAP..." -ForegroundColor Cyan

$zapUrl = "http://localhost:8090/JSON/core/view/version/?apikey=qmfoa3c2ku6bgqsbr6j8qs6r00"
$maxAttempts = 30
$attempt = 0
$zapReady = $false

# Verificar si el contenedor está corriendo
$container = docker ps --filter "name=owasp-zap" --format "{{.Status}}"
if (-not $container) {
    Write-Host "`nEl contenedor de ZAP no esta corriendo." -ForegroundColor Red
    Write-Host "Iniciando ZAP con docker-compose..." -ForegroundColor Yellow
    docker-compose up -d
    Start-Sleep -Seconds 5
}

Write-Host "`nEsperando a que ZAP esté listo..." -ForegroundColor Yellow
Write-Host "Esto puede tomar hasta 60 segundos..." -ForegroundColor Gray

while ($attempt -lt $maxAttempts -and -not $zapReady) {
    try {
        $response = Invoke-WebRequest -Uri $zapUrl -TimeoutSec 3 -UseBasicParsing -ErrorAction Stop
        if ($response.StatusCode -eq 200) {
            $zapReady = $true
            Write-Host "`n`nZAP está listo!" -ForegroundColor Green
            Write-Host "Version: $($response.Content)" -ForegroundColor Cyan
        }
    } catch {
        Write-Host "." -NoNewline -ForegroundColor Gray
        Start-Sleep -Seconds 2
        $attempt++
    }
}

if (-not $zapReady) {
    Write-Host "`n`nError: ZAP no respondió después de $($maxAttempts * 2) segundos" -ForegroundColor Red
    Write-Host "`nVerifica los logs con: docker logs owasp-zap" -ForegroundColor Yellow
    exit 1
}

Write-Host "`nZAP API: http://localhost:8090" -ForegroundColor Green
Write-Host "ZAP Web UI: http://localhost:8090" -ForegroundColor Green
Write-Host "`nAhora puedes usar las herramientas MCP desde Claude Desktop!" -ForegroundColor Cyan
