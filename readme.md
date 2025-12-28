# MCP OWASP ZAP Server

Servidor MCP (Model Context Protocol) para integrar OWASP ZAP con Claude Desktop, permitiendo realizar análisis de seguridad de aplicaciones web directamente desde conversaciones con Claude.

## 📋 Requisitos Previos

- **Java 17 o superior**
- **Maven 3.6+**
- **Docker Desktop** (para ejecutar OWASP ZAP)
- **Claude Desktop** (para usar las herramientas MCP)
- **PowerShell** (para ejecutar los scripts de automatización)

## 🚀 Instalación

### 1. Clonar el Repositorio

```bash
git clone https://github.com/JesusDavidQuarksoft/MCP_OWASP.git
cd MCP_OWASP
```

### 2. Iniciar OWASP ZAP

El proyecto usa Docker para ejecutar OWASP ZAP:

```powershell
# Verificar que Docker está corriendo
docker info

# Iniciar ZAP
docker-compose up -d
```

Verificar que ZAP está listo:

```powershell
.\check-zap.ps1
```

Deberías ver:
```
✅ ZAP está listo!
ZAP API: http://localhost:8090
```

### 3. Compilar el Proyecto

```powershell
mvn clean install
```

Esto generará el archivo `target/mcp-owasp-zap-1.0.0.jar`

### 4. Configurar Claude Desktop

Ejecuta el script de configuración:

```powershell
.\configure-claude.ps1
```

Este script copiará la configuración a `claude_desktop_config.json`

**Importante:** Debes **reiniciar Claude Desktop completamente** (incluyendo desde la bandeja del sistema) para que detecte el nuevo servidor MCP.

## 🧪 Probar la Instalación

### Probar el Servidor MCP

```powershell
.\test-mcp.ps1
```

Deberías ver una respuesta JSON con información del servidor.

### Verificar en Claude Desktop

1. Abre Claude Desktop
2. En la parte inferior izquierda, deberías ver un ícono de herramientas 🔨
3. Haz clic y verifica que aparezca el servidor `owasp-zap` con sus herramientas

## 📖 Uso

### Opción 1: Análisis Completo Automático (Recomendado)

En Claude Desktop, simplemente escribe:

```
Ejecuta un análisis completo de seguridad en http://example.com
```

O:

```
Analiza la seguridad de http://example.com
```

Claude ejecutará automáticamente:
1. Spider scan (descubrimiento de URLs)
2. Active scan (búsqueda de vulnerabilidades)
3. Reporte de alertas encontradas

### Opción 2: Análisis Paso a Paso

**Paso 1:** Descubrir URLs
```
Ejecuta un spider scan en http://example.com
```

**Paso 2:** Verificar progreso
```
Muéstrame el progreso del spider scan con ID 0
```

**Paso 3:** Escanear vulnerabilidades
```
Ejecuta un active scan en http://example.com
```

**Paso 4:** Obtener resultados
```
Muéstrame las alertas de seguridad
```

## 🛠️ Herramientas Disponibles

### `zap_spider_scan`
Descubre URLs en un sitio web mediante rastreo.

**Parámetros:**
- `targetUrl`: URL objetivo a escanear

### `zap_active_scan`
Busca vulnerabilidades activamente. Ejecuta un spider scan previo automáticamente.

**Parámetros:**
- `targetUrl`: URL objetivo a escanear

### `zap_full_scan`
Ejecuta un escaneo completo: spider + active scan + reporte.

**Parámetros:**
- `targetUrl`: URL objetivo a escanear
- `waitForCompletion`: (opcional) Esperar a que complete

### `zap_get_alerts`
Obtiene las alertas de seguridad encontradas.

**Parámetros:**
- `baseUrl`: (opcional) Filtrar por URL base

### `zap_get_scan_status`
Obtiene el progreso de un escaneo.

**Parámetros:**
- `scanId`: ID del escaneo
- `scanType`: Tipo de escaneo (`spider` o `active`)

### `zap_generate_report`
Genera un reporte de los hallazgos.

**Parámetros:**
- `format`: Formato del reporte (`html`, `json`, `xml`)
- `outputPath`: Ruta donde guardar el reporte

### `zap_get_alerts_summary`
Obtiene un resumen de alertas por nivel de riesgo.

### `zap_stop_scan`
Detiene un escaneo en progreso.

**Parámetros:**
- `scanId`: ID del escaneo a detener

### `zap_get_spider_results`
Obtiene las URLs descubiertas por el spider.

**Parámetros:**
- `scanId`: ID del spider scan

### `zap_clear_session`
Limpia la sesión actual de ZAP y todos los datos.

## 🔧 Configuración

### Variables de Entorno

El servidor MCP se configura mediante el archivo `claude_desktop_config.json`:

```json
{
  "mcpServers": {
    "owasp-zap": {
      "command": "java",
      "args": ["-jar", "ruta/al/mcp-owasp-zap-1.0.0.jar"],
      "env": {
        "ZAP_API_URL": "http://localhost:8090",
        "ZAP_API_KEY": "tu-api-key"
      }
    }
  }
}
```

### Configuración de ZAP

La configuración de ZAP se encuentra en `src/main/resources/application.properties`:

```properties
zap.api.url=http://localhost:8090
zap.api.key=qmfoa3c2ku6bgqsbr6j8qs6r00
```

## 📝 Scripts Útiles

### `start.ps1`
Inicia todo el stack: ZAP + compilación + servidor MCP

```powershell
.\start.ps1
```

### `stop.ps1`
Detiene el contenedor de ZAP

```powershell
.\stop.ps1
```

### `check-zap.ps1`
Verifica el estado de OWASP ZAP

```powershell
.\check-zap.ps1
```

### `guia-rapida.ps1`
Muestra una guía rápida de uso

```powershell
.\guia-rapida.ps1
```

## 🐛 Solución de Problemas

### ZAP no responde

```powershell
# Ver logs de ZAP
docker logs owasp-zap

# Reiniciar ZAP
docker-compose restart
```

### Claude Desktop no detecta el servidor

1. Verifica que el archivo JAR existe en `target/mcp-owasp-zap-1.0.0.jar`
2. Verifica la configuración en `claude_desktop_config.json`
3. **Cierra Claude Desktop completamente** (también desde la bandeja del sistema)
4. Abre Claude Desktop nuevamente

### Error "URL Not Found" en Active Scan

Este error ocurre cuando la URL no está en el árbol de ZAP. Soluciones:

1. Usa `zap_full_scan` que maneja esto automáticamente
2. O ejecuta `zap_spider_scan` primero y espera a que complete (100%)
3. Luego ejecuta `zap_active_scan`

### Modificaste el código pero no se reflejan los cambios

1. Recompila el proyecto: `mvn clean install`
2. **Reinicia Claude Desktop completamente**
3. Verifica que está usando el nuevo JAR

## 📚 Estructura del Proyecto

```
MCP_OWASP/
├── src/main/java/com/quarksoft/mcp/owasp/
│   ├── McpOwaspApplication.java          # Aplicación principal
│   ├── config/
│   │   ├── ZapConfig.java                # Configuración de ZAP
│   │   └── WebConfig.java                # Configuración CORS
│   ├── controller/
│   │   ├── McpController.java            # REST API (opcional)
│   │   └── McpProtocolController.java    # Protocolo MCP HTTP
│   ├── handler/
│   │   └── McpStdioHandler.java          # Handler STDIO principal
│   ├── model/
│   │   ├── McpRequest.java
│   │   ├── McpResponse.java
│   │   └── McpTool.java
│   └── service/
│       ├── McpToolService.java           # Lógica de herramientas
│       └── ZapService.java               # Integración con ZAP
├── docker-compose.yml                     # Configuración de ZAP
├── pom.xml                                # Dependencias Maven
└── *.ps1                                  # Scripts de automatización
```

## 🤝 Contribuir

Las contribuciones son bienvenidas. Por favor:

1. Haz fork del repositorio
2. Crea una rama para tu feature (`git checkout -b feature/nueva-funcionalidad`)
3. Commit tus cambios (`git commit -am 'Agrega nueva funcionalidad'`)
4. Push a la rama (`git push origin feature/nueva-funcionalidad`)
5. Abre un Pull Request

## 📄 Licencia

Este proyecto está bajo la licencia MIT.

## 🔗 Enlaces

- [OWASP ZAP](https://www.zaproxy.org/)
- [Claude Desktop](https://claude.ai/desktop)
- [Model Context Protocol](https://modelcontextprotocol.io/)
- [ZAP Client API](https://github.com/zaproxy/zap-api-java)

## ⚠️ Advertencias

- **Solo para pruebas:** Este servidor está diseñado para análisis de seguridad en entornos de prueba
- **Permisos necesarios:** Asegúrate de tener autorización antes de escanear cualquier sitio web
- **Rendimiento:** Los escaneos completos pueden tomar varios minutos dependiendo del tamaño del sitio
