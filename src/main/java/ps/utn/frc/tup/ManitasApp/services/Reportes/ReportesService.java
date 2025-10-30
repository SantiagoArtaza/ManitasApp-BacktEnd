package ps.utn.frc.tup.ManitasApp.services.Reportes;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ps.utn.frc.tup.ManitasApp.dtos.Reportes.*;
import ps.utn.frc.tup.ManitasApp.models.auth.Role;
import ps.utn.frc.tup.ManitasApp.models.roleChange.RequestStatus;
import ps.utn.frc.tup.ManitasApp.repositories.Services.ProviderServiceRepository;
import ps.utn.frc.tup.ManitasApp.repositories.User.UserRepository;

import ps.utn.frc.tup.ManitasApp.repositories.roleChange.RoleChangeRequestRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportesService {

    private final UserRepository userRepository;
    private final ProviderServiceRepository providerServiceRepository;
    private final RoleChangeRequestRepository roleChangeRequestRepository;

    /**
     * Obtiene los KPIs principales del dashboard
     */
    public KPIsDTO getKPIs() {
        long totalUsuarios = userRepository.count();
        long totalPrestadores = userRepository.countByRole(Role.PRESTADOR);
        long totalServicios = providerServiceRepository.count();
        long solicitudesPendientes = roleChangeRequestRepository.countByRequestStatus(RequestStatus.PENDING);
        
        // TODO: Implementar cuando exista tabla de reportes de usuarios
        long usuariosReportados = 0L;
        
        // TODO: Implementar cuando exista tabla de pagos/transacciones
        BigDecimal ingresosTotales = BigDecimal.ZERO;
        
        // TODO: Calcular promedio real de calificaciones
        BigDecimal promedioCalificacion = BigDecimal.valueOf(4.5);

        return KPIsDTO.builder()
                .totalUsuarios(totalUsuarios)
                .totalPrestadores(totalPrestadores)
                .totalServicios(totalServicios)
                .totalSolicitudesPendientes(solicitudesPendientes)
                .totalUsuariosReportados(usuariosReportados)
                .ingresosTotales(ingresosTotales)
                .promedioCalificacion(promedioCalificacion)
                .build();
    }

    /**
     * Obtiene los pagos más recientes
     * TODO: Implementar cuando exista la tabla de pagos/transacciones
     */
    public List<PagoRecienteDTO> getPagosRecientes(int limit) {
        // Por ahora retorna datos de ejemplo
        List<PagoRecienteDTO> pagos = new ArrayList<>();
        
        // Aquí iría la consulta real a la base de datos:
        // return pagoRepository.findTopNByOrderByFechaDesc(PageRequest.of(0, limit));
        
        return pagos;
    }

    /**
     * Obtiene usuarios reportados
     * TODO: Implementar cuando exista la tabla de reportes
     */
    public List<UsuarioReportadoDTO> getUsuariosReportados() {
        List<UsuarioReportadoDTO> reportados = new ArrayList<>();
        
        // Aquí iría la consulta real:
        // return reporteRepository.findUsuariosConReportes();
        
        return reportados;
    }

    /**
     * Obtiene los prestadores con mejor desempeño
     */
    public List<PrestadorTopDTO> getPrestadoresTop(int limit) {
        var prestadores = userRepository.findByRole(Role.PRESTADOR);
        
        return prestadores.stream()
                .limit(limit)
                .map(prestador -> {
                    long serviciosOfrecidos = providerServiceRepository.countByProviderId(prestador.getId());
                    
                    // TODO: Calcular estos valores reales cuando existan las tablas correspondientes
                    long totalTrabajos = serviciosOfrecidos * 5; // Valor estimado
                    BigDecimal ingresos = BigDecimal.valueOf(serviciosOfrecidos * 15000);
                    BigDecimal calificacion = BigDecimal.valueOf(4.0 + new Random().nextDouble())
                            .setScale(2, RoundingMode.HALF_UP);
                    
                    return PrestadorTopDTO.builder()
                            .id(prestador.getId().longValue())
                            .username(prestador.getUsername())
                            .nombreCompleto(prestador.getFirstname() + " " + prestador.getLastname())
                            .totalServicios(serviciosOfrecidos)
                            .promedioCalificacion(calificacion)
                            .totalTrabajos(totalTrabajos)
                            .ingresosGenerados(ingresos)
                            .build();
                })
                .collect(Collectors.toList());
    }

    /**
     * Obtiene el registro de auditoría
     * TODO: Implementar cuando exista la tabla de auditoría
     */
    public List<AuditoriaDTO> getAuditoria(int limit) {
        List<AuditoriaDTO> auditoria = new ArrayList<>();
        
        // Aquí iría la consulta real:
        // return auditoriaRepository.findTopNByOrderByFechaDesc(PageRequest.of(0, limit));
        
        return auditoria;
    }
}
