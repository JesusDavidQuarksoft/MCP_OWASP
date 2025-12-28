# Script para iniciar el proyecto MCP OWASP ZAP

Write-Host "🚀 Iniciando MCP OWASP ZAP Server..." -ForegroundColor Green

# Verificar si Docker está corriendo
Write-Host "`n📋 Verificando Docker..." -ForegroundColor Cyan
$dockerRunning = docker info 2>$null
if (-not $dockerRunning) {
    Write-Host "❌ Docker no está corriendo. Por favor inicia Docker Desktop." -ForegroundColor Red
    exit 1
}
Write-Host "✅ Docker está corriendo" -ForegroundColor Green

# Cambia la línea 15 por esta:
Write-Host "Limpieza completada" -ForegroundColor Green

if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ Contenedor ZAP iniciado en puerto 8090" -ForegroundColor Green
} else {
    Write-Host "❌ Error al iniciar el contenedor ZAP" -ForegroundColor Red
    exit 1
}

# Esperar a que ZAP esté listo
Write-Host "`n⏳ Esperando a que ZAP esté listo (puede tomar 30-60 segundos)..." -ForegroundColor Cyan
$maxAttempts = 30
$attempt = 0
$zapReady = $false

while ($attempt -lt $maxAttempts -and -not $zapReady) {
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:8090" -TimeoutSec 2 -ErrorAction SilentlyContinue
        if ($response.StatusCode -eq 200) {
            $zapReady = $true
        }
    } catch {
        # Ignorar errores mientras ZAP se inicia
    }
    
    if (-not $zapReady) {
        Write-Host "." -NoNewline
        Start-Sleep -Seconds 2
        $attempt++
    }
}

if ($zapReady) {
    Write-Host "`n✅ ZAP está listo y respondiendo" -ForegroundColor Green
} else {
    Write-Host "`n⚠️  ZAP puede no estar completamente listo, pero continuaremos..." -ForegroundColor Yellow
}

# Compilar el proyecto
Write-Host "`n🔨 Compilando el proyecto..." -ForegroundColor Cyan
mvn clean install -DskipTests

if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ Proyecto compilado exitosamente" -ForegroundColor Green
} else {
    Write-Host "❌ Error al compilar el proyecto" -ForegroundColor Red
    exit 1
}

# Iniciar la aplicación Spring Boot
Write-Host "`n🚀 Iniciando servidor MCP..." -ForegroundColor Cyan
Write-Host "OWASP ZAP: http://localhost:8090" -ForegroundColor Yellow
Write-Host "`nPresiona Ctrl+C para detener el servidor`n" -ForegroundColor Cyan

# Ejecutar el JAR directamente (MCP usa STDIO)
java -jar target/mcp-owasp-zap-1.0.0.jar
