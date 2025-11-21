package ps.utn.frc.tup.ManitasApp.services.Reportes;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import ps.utn.frc.tup.ManitasApp.dtos.Reportes.*;
import ps.utn.frc.tup.ManitasApp.models.auth.Role;
import ps.utn.frc.tup.ManitasApp.models.roleChange.RequestStatus;
import ps.utn.frc.tup.ManitasApp.models.service.ProviderServiceEntity;
import ps.utn.frc.tup.ManitasApp.models.review.ReviewsEntity;
import ps.utn.frc.tup.ManitasApp.repositories.PaymentRepository;
import ps.utn.frc.tup.ManitasApp.repositories.Services.ProviderServiceRepository;
import ps.utn.frc.tup.ManitasApp.repositories.User.UserRepository;

import ps.utn.frc.tup.ManitasApp.repositories.reviews.ReviewsRepository;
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

    private boolean excludeSeedOrMock(ps.utn.frc.tup.ManitasApp.models.Payment p) {
        try {
            if (p.getProcessingNotes() != null && "seed".equalsIgnoreCase(p.getProcessingNotes())) return true;
            String email = p.getPayerEmail();
            if (email != null && email.toLowerCase().endsWith("@mail.local")) return true;
            String detail = p.getStatusDetail();
            if (detail != null && detail.equalsIgnoreCase("status_detail")) return true;
        } catch (Exception ignored) {}
        return false;
    }
    private final ProviderServiceRepository providerServiceRepository;
    private final RoleChangeRequestRepository roleChangeRequestRepository;
    private final PaymentRepository paymentRepository;
    private final ReviewsRepository reviewsRepository;

    /**
     * Obtiene los KPIs principales del dashboard
     */
    public KPIsDTO getKPIs() {
        return getKPIs(null, null);
    }

    public KPIsDTO getKPIs(java.time.LocalDateTime fechaInicio, java.time.LocalDateTime fechaFin) {
        long totalUsuarios = userRepository.count();
        long totalPrestadores = userRepository.countByRole(Role.PRESTADOR);
        long totalServicios = providerServiceRepository.count();
        long solicitudesPendientes = roleChangeRequestRepository.countByRequestStatus(RequestStatus.PENDING);
        
        // Aún no hay tabla de reportes de usuarios
        long usuariosReportados = 0L;
        
        // Ingresos totales reales: suma de pagos aprobados
        BigDecimal ingresosTotales;
        if (fechaInicio != null && fechaFin != null) {
            ingresosTotales = paymentRepository.findByStatusAndDateApprovedBetween("approved", fechaInicio, fechaFin)
                    .stream()
                    .filter(p -> !excludeSeedOrMock(p))
                    .map(p -> p.getTransactionAmount() != null ? p.getTransactionAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        } else {
            ingresosTotales = paymentRepository.findByStatus("approved")
                    .stream()
                    .filter(p -> !excludeSeedOrMock(p))
                    .map(p -> p.getTransactionAmount() != null ? p.getTransactionAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        
        // Promedio real de calificaciones (reviews activas si hay flag, o todas)
        List<ReviewsEntity> allReviews = reviewsRepository.findAll();
        BigDecimal promedioCalificacion = allReviews.isEmpty() ? BigDecimal.ZERO :
                BigDecimal.valueOf(
                        allReviews.stream()
                                .filter(r -> r.getStars() != null && (r.getActive() == null || r.getActive()))
                                .mapToLong(ReviewsEntity::getStars)
                                .average()
                                .orElse(0.0)
                ).setScale(2, RoundingMode.HALF_UP);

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
        return getPagosRecientes(limit, null, null);
    }

    public List<PagoRecienteDTO> getPagosRecientes(int limit, java.time.LocalDateTime fechaInicio, java.time.LocalDateTime fechaFin) {
        var page = paymentRepository.findAll(
                PageRequest.of(0, Math.max(1, limit),
                        Sort.by(Sort.Direction.DESC,
                                // priorizar fecha aprobada, luego última actualización, luego creación
                                "dateApproved", "dateLastUpdated", "dateCreated", "webhookReceivedAt"))
        );

        return page.getContent().stream()
                // excluir registros de seed/mock
                .filter(p -> !excludeSeedOrMock(p))
                .filter(p -> {
            if (fechaInicio == null || fechaFin == null) return true;
            java.time.LocalDateTime f = p.getDateApproved() != null ? p.getDateApproved()
                    : (p.getDateLastUpdated() != null ? p.getDateLastUpdated()
                    : (p.getDateCreated() != null ? p.getDateCreated() : p.getWebhookReceivedAt()));
            return f == null || (!f.isBefore(fechaInicio) && !f.isAfter(fechaFin));
        })
                .map(p -> {
            // Resolver datos de servicio y prestador a partir de externalReference si tiene formato PS-{id}
            String servicioNombre = "N/D";
            String prestadorNombre = "N/D";
            Long psId = p.getProviderServiceId();
            if (psId == null && p.getExternalReference() != null && p.getExternalReference().contains("PS-")) {
                try {
                    // Soporta formatos combinados: CT-..|PS-..
                    String ref = p.getExternalReference();
                    for (String part : ref.split("\\|")) {
                        part = part.trim();
                        if (part.startsWith("PS-")) {
                            psId = Long.parseLong(part.substring(3));
                            break;
                        }
                    }
                } catch (NumberFormatException ignored) {}
            }
            if (psId != null) {
                try {
                    Long serviceId = psId;
                    providerServiceRepository.findById(serviceId).ifPresent(service -> {
                        // nombre del servicio
                        String title = service.getTitle() != null ? service.getTitle() : null;
                        String sub = service.getSubcategory() != null ? service.getSubcategory().getName() : null;
                        String resolvedService = title != null ? title : (sub != null ? sub : "Servicio");
                        
                        // nombre del prestador
                        String resolvedPrestador = service.getProvider() != null
                                ? (service.getProvider().getFirstname() + " " + service.getProvider().getLastname()).trim()
                                : "Prestador";
                        
                        // asignar a variables externas usando arreglo mutable
                    });
                    // Releer para asignar fuera del lambda (workaround simple)
                    ProviderServiceEntity svc = providerServiceRepository.findById(serviceId).orElse(null);
                    if (svc != null) {
                        servicioNombre = (svc.getTitle() != null) ? svc.getTitle() :
                                (svc.getSubcategory() != null ? svc.getSubcategory().getName() : "Servicio");
                        if (svc.getProvider() != null) {
                            String nombre = (svc.getProvider().getFirstname() != null ? svc.getProvider().getFirstname() : "");
                            String apellido = (svc.getProvider().getLastname() != null ? svc.getProvider().getLastname() : "");
                            prestadorNombre = (nombre + " " + apellido).trim();
                            if (prestadorNombre.isBlank()) {
                                prestadorNombre = svc.getProvider().getUsername();
                            }
                        }
                    }
                } catch (NumberFormatException ignored) {}
            }
            
            LocalDateTime fecha = p.getDateApproved() != null ? p.getDateApproved()
                    : (p.getDateLastUpdated() != null ? p.getDateLastUpdated()
                    : (p.getDateCreated() != null ? p.getDateCreated() : p.getWebhookReceivedAt()));
            
            String usuarioStr = (p.getPayerEmail() != null && !p.getPayerEmail().isBlank()) ? p.getPayerEmail()
                    : ((p.getPayerFirstName() != null ? p.getPayerFirstName() : "") + " " +
                       (p.getPayerLastName() != null ? p.getPayerLastName() : "")).trim();
            if (usuarioStr.isBlank()) usuarioStr = "N/D";
            
            return PagoRecienteDTO.builder()
                    .id(p.getId())
                    .usuario(usuarioStr)
                    .prestador(prestadorNombre)
                    .servicio(servicioNombre)
                    .metodo(categorizePaymentMethod(p.getPaymentType(), p.getPaymentMethodId()))
                    .monto(p.getTransactionAmount() != null ? p.getTransactionAmount() : BigDecimal.ZERO)
                    .estado(p.getStatus())
                    .fecha(fecha)
                    .build();
        }).collect(Collectors.toList());
    }

    private String categorizePaymentMethod(String paymentType, String paymentMethodId) {
        String type = paymentType != null ? paymentType.trim().toLowerCase() : "";
        String method = paymentMethodId != null ? paymentMethodId.trim().toLowerCase() : "";

        // Tarjeta
        if ("credit_card".equals(type) || "debit_card".equals(type)
                || method.contains("visa") || method.contains("master") || method.contains("amex")
                || method.contains("naranja") || method.contains("cabal") || method.contains("maestro")) {
            return "Tarjeta";
        }
        // Efectivo (cupones / ticket / rapipago / pagofacil)
        if ("ticket".equals(type) || "cash".equals(type)
                || method.contains("rapipago") || method.contains("pagofacil") || method.contains("efectivo")) {
            return "Efectivo";
        }
        // Billetera (saldo en cuenta)
        if ("account_money".equals(type) || method.contains("account_money") || method.contains("billetera")) {
            return "Billetera";
        }
        // Transferencia / PIX / banco
        if ("bank_transfer".equals(type) || method.contains("transfer") || method.contains("pix") || method.contains("cvu")) {
            return "Transferencia";
        }

        return "Otros";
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
                .map(prestador -> {
                    long serviciosOfrecidos = providerServiceRepository.countByProviderId(prestador.getId());
                    
                    // Promedio de calificación basado en reviews reales
                    List<ReviewsEntity> reviews = reviewsRepository.findByProviderId(prestador.getId().longValue());
                    BigDecimal calificacion = reviews.isEmpty() ? BigDecimal.ZERO :
                            BigDecimal.valueOf(
                                    reviews.stream()
                                            .filter(r -> r.getStars() != null && (r.getActive() == null || r.getActive()))
                                            .mapToLong(ReviewsEntity::getStars)
                                            .average()
                                            .orElse(0.0)
                            ).setScale(2, RoundingMode.HALF_UP);
                    
                    long totalTrabajos = reviews.stream()
                            .filter(r -> r.getActive() == null || r.getActive())
                            .count();
                    
                    // Ingresos generados: sumar pagos aprobados para servicios del prestador si hay referencia PS-<id>
                    BigDecimal ingresos = BigDecimal.ZERO;
                    try {
                        // Obtener servicios del prestador y mapear a referencias PS-<id>
                        List<ProviderServiceEntity> servicios = providerServiceRepository.findByProviderId(prestador.getId());
                        for (ProviderServiceEntity svc : servicios) {
                            String ref = "PS-" + svc.getId();
                            var pagos = paymentRepository.findByExternalReference(ref);
                            for (var p : pagos) {
                                if (p != null && "approved".equalsIgnoreCase(p.getStatus()) && p.getTransactionAmount() != null) {
                                    ingresos = ingresos.add(p.getTransactionAmount());
                                }
                            }
                        }
                    } catch (Exception ignored) {}
                    
                    return PrestadorTopDTO.builder()
                            .id(prestador.getId().longValue())
                            .username(prestador.getUsername())
                            .nombreCompleto((prestador.getFirstname() + " " + prestador.getLastname()).trim())
                            .totalServicios(serviciosOfrecidos)
                            .promedioCalificacion(calificacion)
                            .totalTrabajos(totalTrabajos)
                            .ingresosGenerados(ingresos)
                            .build();
                })
                .sorted((a, b) -> b.getPromedioCalificacion().compareTo(a.getPromedioCalificacion()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene el registro de auditoría
     * TODO: Implementar cuando exista la tabla de auditoría
     */
    public List<AuditoriaDTO> getAuditoria(int limit) {
        // Aún no hay tabla de auditoría implementada; devolver vacío
        return new ArrayList<>();
    }
}


