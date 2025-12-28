# Guía Rápida: Cómo Usar las Herramientas de ZAP MCP

Write-Host "`n=== GUÍA RÁPIDA: ANÁLISIS DE SEGURIDAD CON ZAP ===" -ForegroundColor Cyan
Write-Host ""

Write-Host "📋 OPCIÓN 1: ANÁLISIS COMPLETO AUTOMÁTICO (Recomendado)" -ForegroundColor Green
Write-Host "   En Claude Desktop:" -ForegroundColor White
Write-Host '   "Ejecuta un análisis completo de seguridad en http://192.168.1.18:5173"' -ForegroundColor Yellow
Write-Host "   O:" -ForegroundColor White
Write-Host '   "Analiza la seguridad de http://192.168.1.18:5173"' -ForegroundColor Yellow
Write-Host ""
Write-Host "   ✅ Esta opción:" -ForegroundColor Gray
Write-Host "      - Ejecuta spider scan automáticamente" -ForegroundColor Gray
Write-Host "      - Luego ejecuta active scan" -ForegroundColor Gray
Write-Host "      - Retorna las alertas de seguridad" -ForegroundColor Gray
Write-Host ""

Write-Host "📋 OPCIÓN 2: ACTIVE SCAN DIRECTO" -ForegroundColor Green
Write-Host "   En Claude Desktop:" -ForegroundColor White
Write-Host '   "Ejecuta un active scan en http://192.168.1.18:5173"' -ForegroundColor Yellow
Write-Host ""
Write-Host "   ✅ Esta opción ahora:" -ForegroundColor Gray
Write-Host "      - Ejecuta un spider scan COMPLETO primero (espera a que termine)" -ForegroundColor Gray
Write-Host "      - Verifica que hay URLs en el árbol de ZAP" -ForegroundColor Gray
Write-Host "      - Luego ejecuta active scan" -ForegroundColor Gray
Write-Host "      - ⏱️  Puede tomar 1-2 minutos en completar el spider" -ForegroundColor Yellow
Write-Host ""

Write-Host "📋 OPCIÓN 3: CONTROL MANUAL COMPLETO" -ForegroundColor Green
Write-Host "   Paso 1:" -ForegroundColor White
Write-Host '   "Ejecuta un spider scan en http://192.168.1.18:5173"' -ForegroundColor Yellow
Write-Host ""
Write-Host "   Paso 2 (espera a que complete):" -ForegroundColor White
Write-Host '   "Muéstrame el progreso del spider scan con ID X"' -ForegroundColor Yellow
Write-Host ""
Write-Host "   Paso 3 (cuando spider complete):" -ForegroundColor White
Write-Host '   "Ahora ejecuta un active scan en http://192.168.1.18:5173"' -ForegroundColor Yellow
Write-Host ""
Write-Host "   Paso 4:" -ForegroundColor White
Write-Host '   "Muéstrame las alertas de seguridad"' -ForegroundColor Yellow
Write-Host ""

Write-Host "⚠️  IMPORTANTE:" -ForegroundColor Red
Write-Host "   1. Asegúrate de que ZAP esté corriendo:" -ForegroundColor Yellow
Write-Host "      ./check-zap.ps1" -ForegroundColor White
Write-Host ""
Write-Host "   2. Si cambias el código, reinicia Claude Desktop COMPLETAMENTE" -ForegroundColor Yellow
Write-Host "      (incluyendo desde la bandeja del sistema)" -ForegroundColor Gray
Write-Host ""

Write-Host "🔍 VERIFICAR ESTADO:" -ForegroundColor Cyan
Write-Host "   ZAP:" -ForegroundColor White
Write-Host "      ./check-zap.ps1" -ForegroundColor White
Write-Host ""
Write-Host "   Servidor MCP:" -ForegroundColor White
Write-Host "      ./test-mcp.ps1" -ForegroundColor White
Write-Host ""

Write-Host "📝 HERRAMIENTAS DISPONIBLES:" -ForegroundColor Cyan
Write-Host "   - zap_full_scan          : Análisis completo automático" -ForegroundColor White
Write-Host "   - zap_spider_scan        : Solo descubrir URLs" -ForegroundColor White
Write-Host "   - zap_active_scan        : Solo buscar vulnerabilidades (con spider previo)" -ForegroundColor White
Write-Host "   - zap_get_alerts         : Obtener alertas" -ForegroundColor White
Write-Host "   - zap_get_scan_status    : Ver progreso" -ForegroundColor White
Write-Host "   - zap_generate_report    : Generar reporte" -ForegroundColor White
Write-Host "   - zap_clear_session      : Limpiar sesión" -ForegroundColor White
Write-Host ""

Write-Host "✅ El servidor está listo. Reinicia Claude Desktop para usar los cambios." -ForegroundColor Green
Write-Host ""
