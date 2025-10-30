# API de Reportes - ManitasApp

## Descripción General

Los endpoints de reportes permiten obtener estadísticas y métricas del sistema, así como exportar datos en diferentes formatos (CSV, Excel, PDF).

**Base URL:** `/api/v1/reportes`

---

## Endpoints GET

### 1. Obtener KPIs del Sistema
```
GET /reportes/kpis
```

Retorna los indicadores clave de rendimiento del sistema.

**Response:**
```json
{
  "totalUsuarios": 150,
  "totalPrestadores": 45,
  "totalServicios": 120,
  "totalSolicitudesPendientes": 8,
  "totalUsuariosReportados": 2,
  "ingresosTotales": 450000.00,
  "promedioCalificacion": 4.5
}
```

---

### 2. Obtener Pagos Recientes
```
GET /reportes/pagos/recientes?limit=50
```

Retorna los pagos más recientes del sistema.

**Query Parameters:**
- `limit` (opcional): Número de registros a retornar (default: 50, max: 500)

**Response:**
```json
[
  {
    "id": 123,
    "usuario": "juan_perez",
    "prestador": "maria_gomez",
    "servicio": "Plomería - Reparación de fuga",
    "monto": 15000.00,
    "estado": "APROBADO",
    "fecha": "2025-10-29T14:30:00"
  }
]
```

---

### 3. Obtener Usuarios Reportados
```
GET /reportes/usuarios/reportados
```

Retorna la lista de usuarios que han recibido reportes.

**Response:**
```json
[
  {
    "id": 45,
    "username": "usuario_reportado",
    "email": "usuario@example.com",
    "cantidadReportes": 3,
    "motivoPrincipal": "Comportamiento inapropiado",
    "ultimoReporte": "2025-10-28T10:15:00",
    "estadoCuenta": "ACTIVO"
  }
]
```

---

### 4. Obtener Prestadores Top
```
GET /reportes/prestadores/top?limit=10
```

Retorna los prestadores con mejor desempeño.

**Query Parameters:**
- `limit` (opcional): Número de prestadores (default: 10, max: 100)

**Response:**
```json
[
  {
    "id": 12,
    "username": "maria_gomez",
    "nombreCompleto": "María Gómez",
    "totalServicios": 8,
    "promedioCalificacion": 4.8,
    "totalTrabajos": 45,
    "ingresosGenerados": 680000.00
  }
]
```

---

### 5. Obtener Registro de Auditoría
```
GET /reportes/auditoria?limit=100
```

Retorna el log de acciones realizadas en el sistema.

**Query Parameters:**
- `limit` (opcional): Número de registros (default: 100, max: 1000)

**Response:**
```json
[
  {
    "id": 1234,
    "usuario": "admin",
    "accion": "CREAR_USUARIO",
    "entidad": "User",
    "detalles": "Usuario juan_perez creado",
    "fecha": "2025-10-29T09:00:00",
    "ipOrigen": "192.168.1.100"
  }
]
```

---

## Endpoints POST (Exportación)

### 6. Exportar a CSV
```
POST /reportes/export/csv
```

Genera y descarga un reporte en formato CSV.

**Request Body:**
```json
{
  "tipoReporte": "kpis",
  "fechaInicio": "2025-10-01T00:00:00",
  "fechaFin": "2025-10-31T23:59:59",
  "limit": 50
}
```

**Tipos de Reporte:**
- `kpis` - KPIs del sistema
- `pagos` - Pagos recientes
- `usuarios_reportados` - Usuarios reportados
- `prestadores_top` - Prestadores top
- `auditoria` - Registro de auditoría

**Response:**
- Content-Type: `text/csv`
- Content-Disposition: `attachment; filename="reporte_kpis_20251029_143000.csv"`
- Body: Archivo CSV binario

---

### 7. Exportar a Excel
```
POST /reportes/export/xlsx
```

Genera y descarga un reporte en formato Excel (.xlsx).

**Request Body:** (mismo formato que CSV)
```json
{
  "tipoReporte": "prestadores_top",
  "limit": 20
}
```

**Response:**
- Content-Type: `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet`
- Content-Disposition: `attachment; filename="reporte_prestadores_top_20251029_143000.xlsx"`
- Body: Archivo Excel binario

---

### 8. Exportar a PDF
```
POST /reportes/export/pdf
```

Genera y descarga un reporte en formato PDF.

**Request Body:** (mismo formato que CSV y Excel)
```json
{
  "tipoReporte": "usuarios_reportados",
  "fechaInicio": "2025-10-01T00:00:00",
  "fechaFin": "2025-10-31T23:59:59"
}
```

**Response:**
- Content-Type: `application/pdf`
- Content-Disposition: `attachment; filename="reporte_usuarios_reportados_20251029_143000.pdf"`
- Body: Archivo PDF binario

---

## Ejemplos de Uso

### cURL - Obtener KPIs
```bash
curl -X GET http://localhost:8080/api/v1/reportes/kpis
```

### cURL - Exportar a Excel
```bash
curl -X POST http://localhost:8080/api/v1/reportes/export/xlsx \
  -H "Content-Type: application/json" \
  -d '{
    "tipoReporte": "pagos",
    "limit": 100
  }' \
  --output reporte_pagos.xlsx
```

### JavaScript/Fetch - Descargar PDF
```javascript
fetch('http://localhost:4200/api/v1/reportes/export/pdf', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
  },
  body: JSON.stringify({
    tipoReporte: 'prestadores_top',
    limit: 10
  })
})
.then(response => response.blob())
.then(blob => {
  const url = window.URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = 'reporte_prestadores.pdf';
  a.click();
});
```

---

## Notas de Implementación

### TODOs Pendientes

Algunos métodos retornan datos simulados o vacíos porque dependen de tablas que aún no existen en el modelo:

1. **Pagos/Transacciones**: Se requiere crear la entidad `Payment` o `Transaction`
2. **Reportes de Usuarios**: Se requiere crear la entidad `UserReport` 
3. **Calificaciones**: Se requiere crear la entidad `Rating` o similar
4. **Auditoría**: Se requiere crear la entidad `AuditLog`

Cuando estas entidades estén disponibles, deberás:
- Crear los repositorios correspondientes
- Actualizar los métodos en `ReportesService` que tienen comentarios `TODO`
- Implementar las consultas reales a la base de datos

### Seguridad

**IMPORTANTE:** Estos endpoints deberían estar protegidos con autenticación y autorización. Se recomienda:

1. Agregar `@PreAuthorize("hasRole('ADMIN')")` en el controlador
2. Verificar permisos del usuario antes de permitir exportaciones
3. Implementar rate limiting para prevenir abuso
4. Registrar todas las exportaciones en el log de auditoría

Ejemplo:
```java
@PreAuthorize("hasRole('ADMIN')")
@GetMapping("/kpis")
public ResponseEntity<KPIsDTO> getKPIs() {
    // ...
}
```

---

## Dependencias Agregadas

Las siguientes dependencias fueron agregadas al `pom.xml`:

- **Apache POI** (5.2.5) - Para exportación a Excel
- **OpenCSV** (5.9) - Para exportación a CSV  
- **iText 7** (8.0.2) - Para exportación a PDF

Ejecuta `mvn clean install` para descargar las dependencias.

---

## Swagger/OpenAPI

Los endpoints están documentados con anotaciones Swagger y estarán disponibles en:

```
http://localhost:8080/swagger-ui.html
```

Busca la sección "Reportes" para probar los endpoints interactivamente.
