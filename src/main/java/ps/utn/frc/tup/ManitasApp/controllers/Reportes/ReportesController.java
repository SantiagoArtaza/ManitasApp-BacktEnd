package ps.utn.frc.tup.ManitasApp.controllers.Reportes;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ps.utn.frc.tup.ManitasApp.dtos.Reportes.*;
import ps.utn.frc.tup.ManitasApp.services.Reportes.ExportService;
import ps.utn.frc.tup.ManitasApp.services.Reportes.ReportesService;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reportes")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
@Tag(name = "Reportes", description = "Endpoints para reportes y estadísticas del sistema")
public class ReportesController {

    private final ReportesService reportesService;
    private final ExportService exportService;

    /**
     * GET /reportes/kpis
     * Obtiene los indicadores clave de rendimiento (KPIs) del sistema
     */
    @GetMapping("/kpis")
    @Operation(summary = "Obtener KPIs del sistema", 
               description = "Retorna métricas principales como total de usuarios, prestadores, servicios, etc.")
    public ResponseEntity<KPIsDTO> getKPIs(
            @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME)
            @RequestParam(value = "fechaInicio", required = false) java.time.LocalDateTime fechaInicio,
            @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME)
            @RequestParam(value = "fechaFin", required = false) java.time.LocalDateTime fechaFin    ) {
        KPIsDTO kpis = reportesService.getKPIs(fechaInicio, fechaFin);
        return ResponseEntity.ok(kpis);
    }

    /**
     * GET /reportes/pagos/recientes?limit=50
     * Obtiene los pagos más recientes del sistema
     */
    @GetMapping("/pagos/recientes")
    @Operation(summary = "Obtener pagos recientes",
               description = "Retorna lista de los pagos más recientes ordenados por fecha")
    public ResponseEntity<List<PagoRecienteDTO>> getPagosRecientes(
            @Parameter(description = "N�mero m�ximo de registros a retornar")
            @RequestParam(defaultValue = "50") int limit,
            @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME)
            @RequestParam(value = "fechaInicio", required = false) java.time.LocalDateTime fechaInicio,
            @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME)
            @RequestParam(value = "fechaFin", required = false)  java.time.LocalDateTime fechaFin) {
        
        if (limit <= 0 || limit > 500) {
            limit = 50;
        }
        
        List<PagoRecienteDTO> pagos = reportesService.getPagosRecientes(limit, fechaInicio, fechaFin);
        return ResponseEntity.ok(pagos);
    }

    /**
     * GET /reportes/usuarios/reportados
     * Obtiene usuarios que han sido reportados
     */
    @GetMapping("/usuarios/reportados")
    @Operation(summary = "Obtener usuarios reportados",
               description = "Retorna lista de usuarios con reportes activos y su información relevante")
    public ResponseEntity<List<UsuarioReportadoDTO>> getUsuariosReportados() {
        List<UsuarioReportadoDTO> usuarios = reportesService.getUsuariosReportados();
        return ResponseEntity.ok(usuarios);
    }

    /**
     * GET /reportes/prestadores/top?limit=10
     * Obtiene los prestadores con mejor desempeño
     */
    @GetMapping("/prestadores/top")
    @Operation(summary = "Obtener prestadores top",
               description = "Retorna lista de prestadores mejor calificados y con más actividad")
    public ResponseEntity<List<PrestadorTopDTO>> getPrestadoresTop(
            @Parameter(description = "Número de prestadores a retornar")
            @RequestParam(defaultValue = "10") int limit) {
        
        if (limit <= 0 || limit > 100) {
            limit = 10;
        }
        
        List<PrestadorTopDTO> prestadores = reportesService.getPrestadoresTop(limit);
        return ResponseEntity.ok(prestadores);
    }

    /**
     * GET /reportes/auditoria?limit=100
     * Obtiene el registro de auditoría del sistema
     */
    @GetMapping("/auditoria")
    @Operation(summary = "Obtener registro de auditoría",
               description = "Retorna el log de acciones realizadas en el sistema")
    public ResponseEntity<List<AuditoriaDTO>> getAuditoria(
            @Parameter(description = "Número máximo de registros de auditoría")
            @RequestParam(defaultValue = "100") int limit) {
        
        if (limit <= 0 || limit > 1000) {
            limit = 100;
        }
        
        List<AuditoriaDTO> auditoria = reportesService.getAuditoria(limit);
        return ResponseEntity.ok(auditoria);
    }

    /**
     * POST /reportes/export/csv
     * Exporta un reporte en formato CSV
     */
    @PostMapping("/export/csv")
    @Operation(summary = "Exportar reporte a CSV",
               description = "Genera y descarga un reporte en formato CSV según los parámetros especificados")
    public ResponseEntity<byte[]> exportToCSV(@RequestBody ExportRequestDTO request) {
        try {
            byte[] csvData = exportService.exportToCSV(request);
            
            String filename = generateFilename(request.getTipoReporte(), "csv");
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("text/csv"));
            headers.setContentDispositionFormData("attachment", filename);
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");
            
            return new ResponseEntity<>(csvData, headers, HttpStatus.OK);
            
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * POST /reportes/export/xlsx
     * Exporta un reporte en formato Excel
     */
    @PostMapping("/export/xlsx")
    @Operation(summary = "Exportar reporte a Excel",
               description = "Genera y descarga un reporte en formato Excel (.xlsx)")
    public ResponseEntity<byte[]> exportToXLSX(@RequestBody ExportRequestDTO request) {
        try {
            byte[] excelData = exportService.exportToXLSX(request);
            
            String filename = generateFilename(request.getTipoReporte(), "xlsx");
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", filename);
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");
            
            return new ResponseEntity<>(excelData, headers, HttpStatus.OK);
            
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * POST /reportes/export/pdf
     * Exporta un reporte en formato PDF
     */
    @PostMapping("/export/pdf")
    @Operation(summary = "Exportar reporte a PDF",
               description = "Genera y descarga un reporte en formato PDF")
    public ResponseEntity<byte[]> exportToPDF(@RequestBody ExportRequestDTO request) {
        try {
            byte[] pdfData = exportService.exportToPDF(request);
            
            String filename = generateFilename(request.getTipoReporte(), "pdf");
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", filename);
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");
            
            return new ResponseEntity<>(pdfData, headers, HttpStatus.OK);
            
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Genera un nombre de archivo con timestamp para las exportaciones
     */
    private String generateFilename(String tipoReporte, String extension) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        return String.format("reporte_%s_%s.%s", tipoReporte, timestamp, extension);
    }
}

