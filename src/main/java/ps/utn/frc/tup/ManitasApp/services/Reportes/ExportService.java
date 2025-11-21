package ps.utn.frc.tup.ManitasApp.services.Reportes;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.opencsv.CSVWriter;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import ps.utn.frc.tup.ManitasApp.dtos.Reportes.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExportService {

    private final ReportesService reportesService;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /**
     * Exporta el reporte a CSV
     */
    public byte[] exportToCSV(ExportRequestDTO request) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        CSVWriter writer = new CSVWriter(new OutputStreamWriter(baos));

        switch (request.getTipoReporte()) {
            case "kpis":
                exportKPIsToCSV(writer, request.getFechaInicio(), request.getFechaFin());
                break;
            case "pagos":
                exportPagosToCSV(writer,
                        request.getLimit() != null ? request.getLimit() : 50,
                        request.getFechaInicio(), request.getFechaFin(),
                        request.getPrestador());
                break;
            case "usuarios_reportados":
                exportUsuariosReportadosToCSV(writer);
                break;
            case "prestadores_top":
                exportPrestadoresTopToCSV(writer, request.getLimit() != null ? request.getLimit() : 10);
                break;
            case "auditoria":
                exportAuditoriaToCSV(writer, request.getLimit() != null ? request.getLimit() : 100);
                break;
        }

        writer.close();
        return baos.toByteArray();
    }

    /**
     * Exporta el reporte a Excel
     */
    public byte[] exportToXLSX(ExportRequestDTO request) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Reporte");

        switch (request.getTipoReporte()) {
            case "kpis":
                exportKPIsToExcel(sheet, workbook, request.getFechaInicio(), request.getFechaFin());
                break;
            case "pagos":
                exportPagosToExcel(sheet, workbook,
                        request.getLimit() != null ? request.getLimit() : 50,
                        request.getFechaInicio(), request.getFechaFin(),
                        request.getPrestador());
                break;
            case "usuarios_reportados":
                exportUsuariosReportadosToExcel(sheet, workbook);
                break;
            case "prestadores_top":
                exportPrestadoresTopToExcel(sheet, workbook, request.getLimit() != null ? request.getLimit() : 10);
                break;
            case "auditoria":
                exportAuditoriaToExcel(sheet, workbook, request.getLimit() != null ? request.getLimit() : 100);
                break;
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        workbook.write(baos);
        workbook.close();
        return baos.toByteArray();
    }

    /**
     * Exporta el reporte a PDF
     */
    public byte[] exportToPDF(ExportRequestDTO request) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdfDoc = new PdfDocument(writer);
        Document document = new Document(pdfDoc);

        document.add(new Paragraph("Reporte ManitasApp").setFontSize(20).setBold());
        document.add(new Paragraph(" "));

        switch (request.getTipoReporte()) {
            case "kpis":
                exportKPIsToPDF(document, request.getFechaInicio(), request.getFechaFin());
                break;
            case "pagos":
                exportPagosToPDF(document,
                        request.getLimit() != null ? request.getLimit() : 50,
                        request.getFechaInicio(), request.getFechaFin(),
                        request.getPrestador());
                break;
            case "usuarios_reportados":
                exportUsuariosReportadosToPDF(document);
                break;
            case "prestadores_top":
                exportPrestadoresTopToPDF(document, request.getLimit() != null ? request.getLimit() : 10);
                break;
            case "auditoria":
                exportAuditoriaToPDF(document, request.getLimit() != null ? request.getLimit() : 100);
                break;
        }

        document.close();
        return baos.toByteArray();
    }

    // ==================== CSV Export Methods ====================

    private void exportKPIsToCSV(CSVWriter writer, java.time.LocalDateTime fechaInicio, java.time.LocalDateTime fechaFin) {
        KPIsDTO kpis = reportesService.getKPIs(fechaInicio, fechaFin);
        writer.writeNext(new String[]{"Métrica", "Valor"});
        writer.writeNext(new String[]{"Total Usuarios", String.valueOf(kpis.getTotalUsuarios())});
        writer.writeNext(new String[]{"Total Prestadores", String.valueOf(kpis.getTotalPrestadores())});
        writer.writeNext(new String[]{"Total Servicios", String.valueOf(kpis.getTotalServicios())});
        writer.writeNext(new String[]{"Solicitudes Pendientes", String.valueOf(kpis.getTotalSolicitudesPendientes())});
        writer.writeNext(new String[]{"Usuarios Reportados", String.valueOf(kpis.getTotalUsuariosReportados())});
        writer.writeNext(new String[]{"Ingresos Totales", formatMoney(kpis.getIngresosTotales())});
        writer.writeNext(new String[]{"Promedio Calificación", String.valueOf(kpis.getPromedioCalificacion())});
    }

    private void exportPagosToCSV(CSVWriter writer, int limit, java.time.LocalDateTime fechaInicio, java.time.LocalDateTime fechaFin, String prestador) {
        List<PagoRecienteDTO> pagos = reportesService.getPagosRecientes(limit, fechaInicio, fechaFin);
        if (prestador != null && !prestador.isBlank()) {
            final String f = prestador.trim().toLowerCase();
            pagos = pagos.stream()
                    .filter(p -> p.getPrestador() != null && p.getPrestador().toLowerCase().contains(f))
                    .collect(java.util.stream.Collectors.toList());
        }
        writer.writeNext(new String[]{"ID", "Usuario", "Prestador", "Servicio", "Método", "Monto", "Estado", "Fecha"});
        for (PagoRecienteDTO pago : pagos) {
            writer.writeNext(new String[]{
                    String.valueOf(pago.getId()),
                    pago.getUsuario(),
                    pago.getPrestador(),
                    pago.getServicio(),
                    pago.getMetodo(),
                    formatMoney(pago.getMonto()),
                    pago.getEstado(),
                    pago.getFecha().format(FORMATTER)
            });
        }
    }

    private void exportUsuariosReportadosToCSV(CSVWriter writer) {
        List<UsuarioReportadoDTO> usuarios = reportesService.getUsuariosReportados();
        writer.writeNext(new String[]{"ID", "Username", "Email", "Cantidad Reportes", "Motivo Principal", "Último Reporte", "Estado"});
        for (UsuarioReportadoDTO usuario : usuarios) {
            writer.writeNext(new String[]{
                    String.valueOf(usuario.getId()),
                    usuario.getUsername(),
                    usuario.getEmail(),
                    String.valueOf(usuario.getCantidadReportes()),
                    usuario.getMotivoPrincipal(),
                    usuario.getUltimoReporte().format(FORMATTER),
                    usuario.getEstadoCuenta()
            });
        }
    }

    private void exportPrestadoresTopToCSV(CSVWriter writer, int limit) {
        List<PrestadorTopDTO> prestadores = reportesService.getPrestadoresTop(limit);
        writer.writeNext(new String[]{"ID", "Username", "Nombre Completo", "Total Servicios", "Calificación", "Total Trabajos", "Ingresos"});
        for (PrestadorTopDTO prestador : prestadores) {
            writer.writeNext(new String[]{
                    String.valueOf(prestador.getId()),
                    prestador.getUsername(),
                    prestador.getNombreCompleto(),
                    String.valueOf(prestador.getTotalServicios()),
                    String.valueOf(prestador.getPromedioCalificacion()),
                    String.valueOf(prestador.getTotalTrabajos()),
                    formatMoney(prestador.getIngresosGenerados())
            });
        }
    }

    private void exportAuditoriaToCSV(CSVWriter writer, int limit) {
        List<AuditoriaDTO> auditoria = reportesService.getAuditoria(limit);
        writer.writeNext(new String[]{"ID", "Usuario", "Acción", "Entidad", "Detalles", "Fecha", "IP"});
        for (AuditoriaDTO registro : auditoria) {
            writer.writeNext(new String[]{
                    String.valueOf(registro.getId()),
                    registro.getUsuario(),
                    registro.getAccion(),
                    registro.getEntidad(),
                    registro.getDetalles(),
                    registro.getFecha().format(FORMATTER),
                    registro.getIpOrigen()
            });
        }
    }

    // ==================== Excel Export Methods ====================

    private void exportKPIsToExcel(Sheet sheet, Workbook workbook, java.time.LocalDateTime fechaInicio, java.time.LocalDateTime fechaFin) {
        KPIsDTO kpis = reportesService.getKPIs(fechaInicio, fechaFin);
        CellStyle headerStyle = createHeaderStyle(workbook);

        Row headerRow = sheet.createRow(0);
        createCell(headerRow, 0, "Métrica", headerStyle);
        createCell(headerRow, 1, "Valor", headerStyle);

        createDataRow(sheet, 1, "Total Usuarios", String.valueOf(kpis.getTotalUsuarios()));
        createDataRow(sheet, 2, "Total Prestadores", String.valueOf(kpis.getTotalPrestadores()));
        createDataRow(sheet, 3, "Total Servicios", String.valueOf(kpis.getTotalServicios()));
        createDataRow(sheet, 4, "Solicitudes Pendientes", String.valueOf(kpis.getTotalSolicitudesPendientes()));
        createDataRow(sheet, 5, "Usuarios Reportados", String.valueOf(kpis.getTotalUsuariosReportados()));
        createDataRow(sheet, 6, "Ingresos Totales", formatMoney(kpis.getIngresosTotales()));
        createDataRow(sheet, 7, "Promedio Calificación", String.valueOf(kpis.getPromedioCalificacion()));

        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
    }

    private void exportPagosToExcel(Sheet sheet, Workbook workbook, int limit, java.time.LocalDateTime fechaInicio, java.time.LocalDateTime fechaFin, String prestador) {
        List<PagoRecienteDTO> pagos = reportesService.getPagosRecientes(limit, fechaInicio, fechaFin);
        if (prestador != null && !prestador.isBlank()) {
            final String f = prestador.trim().toLowerCase();
            pagos = pagos.stream()
                    .filter(p -> p.getPrestador() != null && p.getPrestador().toLowerCase().contains(f))
                    .collect(java.util.stream.Collectors.toList());
        }
        CellStyle headerStyle = createHeaderStyle(workbook);

        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "Usuario", "Prestador", "Servicio", "Método", "Monto", "Estado", "Fecha"};
        for (int i = 0; i < headers.length; i++) {
            createCell(headerRow, i, headers[i], headerStyle);
        }

        int rowNum = 1;
        for (PagoRecienteDTO pago : pagos) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(pago.getId());
            row.createCell(1).setCellValue(pago.getUsuario());
            row.createCell(2).setCellValue(pago.getPrestador());
            row.createCell(3).setCellValue(pago.getServicio());
            row.createCell(4).setCellValue(pago.getMetodo());
            row.createCell(5).setCellValue(formatMoney(pago.getMonto()));
            row.createCell(6).setCellValue(pago.getEstado());
            row.createCell(7).setCellValue(pago.getFecha().format(FORMATTER));
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private void exportUsuariosReportadosToExcel(Sheet sheet, Workbook workbook) {
        List<UsuarioReportadoDTO> usuarios = reportesService.getUsuariosReportados();
        CellStyle headerStyle = createHeaderStyle(workbook);

        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "Username", "Email", "Reportes", "Motivo", "Último Reporte", "Estado"};
        for (int i = 0; i < headers.length; i++) {
            createCell(headerRow, i, headers[i], headerStyle);
        }

        int rowNum = 1;
        for (UsuarioReportadoDTO usuario : usuarios) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(usuario.getId());
            row.createCell(1).setCellValue(usuario.getUsername());
            row.createCell(2).setCellValue(usuario.getEmail());
            row.createCell(3).setCellValue(usuario.getCantidadReportes());
            row.createCell(4).setCellValue(usuario.getMotivoPrincipal());
            row.createCell(5).setCellValue(usuario.getUltimoReporte().format(FORMATTER));
            row.createCell(6).setCellValue(usuario.getEstadoCuenta());
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private void exportPrestadoresTopToExcel(Sheet sheet, Workbook workbook, int limit) {
        List<PrestadorTopDTO> prestadores = reportesService.getPrestadoresTop(limit);
        CellStyle headerStyle = createHeaderStyle(workbook);

        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "Username", "Nombre", "Servicios", "Calificación", "Trabajos", "Ingresos"};
        for (int i = 0; i < headers.length; i++) {
            createCell(headerRow, i, headers[i], headerStyle);
        }

        int rowNum = 1;
        for (PrestadorTopDTO prestador : prestadores) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(prestador.getId());
            row.createCell(1).setCellValue(prestador.getUsername());
            row.createCell(2).setCellValue(prestador.getNombreCompleto());
            row.createCell(3).setCellValue(prestador.getTotalServicios());
            row.createCell(4).setCellValue(prestador.getPromedioCalificacion().doubleValue());
            row.createCell(5).setCellValue(prestador.getTotalTrabajos());
            row.createCell(6).setCellValue(formatMoney(prestador.getIngresosGenerados()));
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private void exportAuditoriaToExcel(Sheet sheet, Workbook workbook, int limit) {
        List<AuditoriaDTO> auditoria = reportesService.getAuditoria(limit);
        CellStyle headerStyle = createHeaderStyle(workbook);

        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "Usuario", "Acción", "Entidad", "Detalles", "Fecha", "IP"};
        for (int i = 0; i < headers.length; i++) {
            createCell(headerRow, i, headers[i], headerStyle);
        }

        int rowNum = 1;
        for (AuditoriaDTO registro : auditoria) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(registro.getId());
            row.createCell(1).setCellValue(registro.getUsuario());
            row.createCell(2).setCellValue(registro.getAccion());
            row.createCell(3).setCellValue(registro.getEntidad());
            row.createCell(4).setCellValue(registro.getDetalles());
            row.createCell(5).setCellValue(registro.getFecha().format(FORMATTER));
            row.createCell(6).setCellValue(registro.getIpOrigen());
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    // ==================== PDF Export Methods ====================

    private void exportKPIsToPDF(Document document, java.time.LocalDateTime fechaInicio, java.time.LocalDateTime fechaFin) {
        KPIsDTO kpis = reportesService.getKPIs(fechaInicio, fechaFin);
        document.add(new Paragraph("KPIs del Sistema").setFontSize(16).setBold());

        float[] columnWidths = {3, 2};
        Table table = new Table(columnWidths);
        table.setWidth(400);

        addPDFTableHeader(table, new String[]{"Métrica", "Valor"});
        addPDFTableRow(table, "Total Usuarios", String.valueOf(kpis.getTotalUsuarios()));
        addPDFTableRow(table, "Total Prestadores", String.valueOf(kpis.getTotalPrestadores()));
        addPDFTableRow(table, "Total Servicios", String.valueOf(kpis.getTotalServicios()));
        addPDFTableRow(table, "Solicitudes Pendientes", String.valueOf(kpis.getTotalSolicitudesPendientes()));
        addPDFTableRow(table, "Usuarios Reportados", String.valueOf(kpis.getTotalUsuariosReportados()));
        addPDFTableRow(table, "Ingresos Totales", formatMoney(kpis.getIngresosTotales()));
        addPDFTableRow(table, "Promedio Calificación", String.valueOf(kpis.getPromedioCalificacion()));

        document.add(table);
    }

    private void exportPagosToPDF(Document document, int limit, java.time.LocalDateTime fechaInicio, java.time.LocalDateTime fechaFin, String prestador) {
        List<PagoRecienteDTO> pagos = reportesService.getPagosRecientes(limit, fechaInicio, fechaFin);
        if (prestador != null && !prestador.isBlank()) {
            final String f = prestador.trim().toLowerCase();
            pagos = pagos.stream()
                    .filter(p -> p.getPrestador() != null && p.getPrestador().toLowerCase().contains(f))
                    .collect(java.util.stream.Collectors.toList());
        }
        document.add(new Paragraph("Pagos Recientes").setFontSize(16).setBold());

        float[] columnWidths = {1, 2, 2, 2, 1.5f, 1.5f, 1.5f, 2};
        Table table = new Table(columnWidths);

        addPDFTableHeader(table, new String[]{"ID", "Usuario", "Prestador", "Servicio", "Método", "Monto", "Estado", "Fecha"});
        
        for (PagoRecienteDTO pago : pagos) {
            table.addCell(String.valueOf(pago.getId()));
            table.addCell(pago.getUsuario());
            table.addCell(pago.getPrestador());
            table.addCell(pago.getServicio());
            table.addCell(pago.getMetodo());
            table.addCell(formatMoney(pago.getMonto()));
            table.addCell(pago.getEstado());
            table.addCell(pago.getFecha().format(FORMATTER));
        }

        document.add(table);
    }

    private void exportUsuariosReportadosToPDF(Document document) {
        List<UsuarioReportadoDTO> usuarios = reportesService.getUsuariosReportados();
        document.add(new Paragraph("Usuarios Reportados").setFontSize(16).setBold());

        float[] columnWidths = {1, 2, 2, 1.5f, 2, 2, 1.5f};
        Table table = new Table(columnWidths);

        addPDFTableHeader(table, new String[]{"ID", "Usuario", "Email", "Reportes", "Motivo", "Último", "Estado"});

        for (UsuarioReportadoDTO usuario : usuarios) {
            table.addCell(String.valueOf(usuario.getId()));
            table.addCell(usuario.getUsername());
            table.addCell(usuario.getEmail());
            table.addCell(String.valueOf(usuario.getCantidadReportes()));
            table.addCell(usuario.getMotivoPrincipal());
            table.addCell(usuario.getUltimoReporte().format(FORMATTER));
            table.addCell(usuario.getEstadoCuenta());
        }

        document.add(table);
    }

    private void exportPrestadoresTopToPDF(Document document, int limit) {
        List<PrestadorTopDTO> prestadores = reportesService.getPrestadoresTop(limit);
        document.add(new Paragraph("Prestadores Top").setFontSize(16).setBold());

        float[] columnWidths = {1, 2, 2, 1.5f, 1.5f, 1.5f, 2};
        Table table = new Table(columnWidths);

        addPDFTableHeader(table, new String[]{"ID", "Usuario", "Nombre", "Servicios", "Rating", "Trabajos", "Ingresos"});

        for (PrestadorTopDTO prestador : prestadores) {
            table.addCell(String.valueOf(prestador.getId()));
            table.addCell(prestador.getUsername());
            table.addCell(prestador.getNombreCompleto());
            table.addCell(String.valueOf(prestador.getTotalServicios()));
            table.addCell(String.valueOf(prestador.getPromedioCalificacion()));
            table.addCell(String.valueOf(prestador.getTotalTrabajos()));
            table.addCell(formatMoney(prestador.getIngresosGenerados()));
        }

        document.add(table);
    }

    private void exportAuditoriaToPDF(Document document, int limit) {
        List<AuditoriaDTO> auditoria = reportesService.getAuditoria(limit);
        document.add(new Paragraph("Registro de Auditoría").setFontSize(16).setBold());

        float[] columnWidths = {1, 2, 2, 1.5f, 3, 2, 2};
        Table table = new Table(columnWidths);

        addPDFTableHeader(table, new String[]{"ID", "Usuario", "Acción", "Entidad", "Detalles", "Fecha", "IP"});

        for (AuditoriaDTO registro : auditoria) {
            table.addCell(String.valueOf(registro.getId()));
            table.addCell(registro.getUsuario());
            table.addCell(registro.getAccion());
            table.addCell(registro.getEntidad());
            table.addCell(registro.getDetalles());
            table.addCell(registro.getFecha().format(FORMATTER));
            table.addCell(registro.getIpOrigen());
        }

        document.add(table);
    }

    // ==================== Helper Methods ====================

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        return style;
    }

    private void createCell(Row row, int column, String value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private void createDataRow(Sheet sheet, int rowNum, String label, String value) {
        Row row = sheet.createRow(rowNum);
        row.createCell(0).setCellValue(label);
        row.createCell(1).setCellValue(value);
    }

    private void addPDFTableHeader(Table table, String[] headers) {
        for (String header : headers) {
            table.addHeaderCell(header);
        }
    }

    private void addPDFTableRow(Table table, String label, String value) {
        table.addCell(label);
        table.addCell(value);
    }

    private String formatMoney(BigDecimal amount) {
        if (amount == null) return "$0.00";
        return String.format("$%,.2f", amount);
    }
}


