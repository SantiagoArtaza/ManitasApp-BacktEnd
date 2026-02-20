package ps.utn.frc.tup.ManitasApp.services.contracts;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ps.utn.frc.tup.ManitasApp.dtos.contracts.ContractResponse;
import ps.utn.frc.tup.ManitasApp.dtos.contracts.AvailableSlotResponse;
import ps.utn.frc.tup.ManitasApp.dtos.contracts.CreateContractRequest;
import ps.utn.frc.tup.ManitasApp.models.auth.User;
import ps.utn.frc.tup.ManitasApp.models.contracts.ServiceContractEntity;
import ps.utn.frc.tup.ManitasApp.models.service.ProviderAvailabilityEntity;
import ps.utn.frc.tup.ManitasApp.models.service.ProviderServiceEntity;
import ps.utn.frc.tup.ManitasApp.models.service.DayOfWeek;
import ps.utn.frc.tup.ManitasApp.repositories.Services.ProviderServiceRepository;
import ps.utn.frc.tup.ManitasApp.repositories.User.UserRepository;
import ps.utn.frc.tup.ManitasApp.repositories.contracts.ServiceContractRepository;
import ps.utn.frc.tup.ManitasApp.repositories.PaymentRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import ps.utn.frc.tup.ManitasApp.services.notifications.NotificationsService;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContractService {

    private final ProviderServiceRepository providerServiceRepository;
    private final UserRepository userRepository;
    private final ServiceContractRepository contractRepository;
    private final PaymentRepository paymentRepository;

    @Transactional
    public List<ContractResponse> createContracts(CreateContractRequest request) {
        if (request.getServiceId() == null || request.getAvailabilityIds() == null || request.getAvailabilityIds().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "serviceId y availabilityIds son obligatorios");
        }
        if (request.getBookedDate() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "bookedDate es obligatorio");
        }
        log.debug("Creating contracts for request: {}", request);
        ProviderServiceEntity service = providerServiceRepository.findById(request.getServiceId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado"));

        User customer = null;
        if (request.getCustomerId() != null) {
            customer = userRepository.findById(request.getCustomerId())
                    .orElse(null); // no forzar por ahora
        }

        // Crear contratos en la fecha seleccionada evitando solapamientos
        List<ContractResponse> responses = new ArrayList<>();

        DayOfWeek selectedDay = mapToCustomDayOfWeek(request.getBookedDate());
        List<ServiceContractEntity> contractsSameDay = contractRepository
                .findByProviderService_IdAndBookedDate(service.getId(), request.getBookedDate());

        for (Long availabilityId : request.getAvailabilityIds()) {
            ProviderAvailabilityEntity match = service.getAvailabilities()
                    .stream()
                    .filter(a -> Objects.equals(a.getId(), availabilityId))
                    .findFirst()
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Disponibilidad no pertenece al servicio"));

            // Validar que la fecha elegida coincida con el día de semana de la disponibilidad
            if (match.getDayOfWeek() != selectedDay) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha seleccionada no corresponde al día de la disponibilidad elegida");
            }

            // Verificar conflictos de horario en la misma fecha (solo contratos activos, no cancelados)
            boolean overlaps = contractsSameDay.stream()
                    .filter(c -> !"CANCELADO".equalsIgnoreCase(c.getStatus()))
                    .anyMatch(c -> timeOverlaps(match.getStartTime(), match.getEndTime(), c.getStartTime(), c.getEndTime())
            );
            if (overlaps) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese horario ya está reservado para la fecha seleccionada");
            }

            // Crear registro de contrato
            ServiceContractEntity contract = ServiceContractEntity.builder()
                    .providerService(service)
                    .customer(customer)
                    .bookedDate(request.getBookedDate())
                    .bookedDayOfWeek(match.getDayOfWeek())
                    .startTime(match.getStartTime())
                    .endTime(match.getEndTime())
                    .createdAt(LocalDateTime.now())
                    .status("PENDIENTE")
                    .paymentReference(request.getPaymentReference())
                    .archived(false)
                    .build();

            ServiceContractEntity saved = contractRepository.save(contract);
            // Incluir la nueva reserva en la lista para validar múltiples selecciones en la misma petición
            contractsSameDay.add(saved);

            responses.add(ContractResponse.builder()
                    .id(saved.getId())
                    .serviceId(service.getId())
                    .customerId(customer != null ? customer.getId() : null)
                    .bookedDate(saved.getBookedDate())
                    .bookedDayOfWeek(saved.getBookedDayOfWeek() != null ? saved.getBookedDayOfWeek().name() : null)
                    .startTime(saved.getStartTime())
                    .endTime(saved.getEndTime())
                    .createdAt(saved.getCreatedAt())
                    .status(saved.getStatus())
                    .paymentReference(saved.getPaymentReference())
                    .paymentStatus(resolvePaymentStatus(saved.getId()))
                    .serviceTitle(service.getTitle())
                    .serviceDescription(service.getDescription())
                    .servicePrice(service.getPrice())
                    .serviceTarifa(service.getTarifa())
                    .serviceModalidad(service.getModalidad())
                    .providerId(service.getProvider() != null ? service.getProvider().getId() : null)
                    .providerName(service.getProvider() != null ? (service.getProvider().getFirstname() + " " + (service.getProvider().getLastname() != null ? service.getProvider().getLastname() : "")).trim() : null)
                    .providerEmail(service.getProvider() != null ? service.getProvider().getEmail() : null)
                    .providerTel(service.getProvider() != null ? service.getProvider().getTel() : null)
                    .subcategoryId(service.getSubcategory() != null ? service.getSubcategory().getId() : null)
                    .subcategoryName(service.getSubcategory() != null ? service.getSubcategory().getName() : null)
                    .generalCategoryName(service.getSubcategory() != null && service.getSubcategory().getGeneralService() != null ? service.getSubcategory().getGeneralService().getName() : null)
                    .build());
        }

        log.info("Created {} contract(s) for service {}", responses.size(), request.getServiceId());
        // No cambiamos las disponibilidades semanales; la ocupación es por fecha específica
        return responses;
    }

    @Transactional(readOnly = true)
    public List<ContractResponse> getAllContractsByCustomer(Long customerId) {
        List<ServiceContractEntity> contracts = contractRepository.findByCustomerId(Math.toIntExact(customerId));

        // Incluir contratos no archivados (archived == null o false)
        return contracts.stream()
                .filter(c -> c.getArchived() == null || !c.getArchived())
                .map(contract -> ContractResponse.builder()
                .id(contract.getId())
                .serviceId(contract.getProviderService().getId())
                .customerId(contract.getCustomer() != null ? contract.getCustomer().getId() : null)
                .customerUsername(contract.getCustomer() != null ? contract.getCustomer().getUsername() : null)
                .customerEmail(contract.getCustomer() != null ? contract.getCustomer().getEmail() : null)
                .customerTel(contract.getCustomer() != null ? contract.getCustomer().getTel() : null)
                .bookedDate(contract.getBookedDate())
                .bookedDayOfWeek(contract.getBookedDayOfWeek() != null ? contract.getBookedDayOfWeek().name() : null)
                .startTime(contract.getStartTime())
                .endTime(contract.getEndTime())
                .createdAt(contract.getCreatedAt())
                .status(contract.getStatus())
                .paymentReference(contract.getPaymentReference())
                .paymentStatus(resolvePaymentStatus(contract.getId()))
                .cancellationReason(contract.getCancellationReason())
                .canceledAt(contract.getCanceledAt())
                .canceledById(contract.getCanceledBy() != null ? contract.getCanceledBy().getId() : null)
                .completedAt(contract.getCompletedAt())
                .completedById(contract.getCompletedBy() != null ? contract.getCompletedBy().getId() : null)
                .serviceTitle(contract.getProviderService().getTitle())
                .serviceDescription(contract.getProviderService().getDescription())
                .servicePrice(contract.getProviderService().getPrice())
                .serviceTarifa(contract.getProviderService().getTarifa())
                .serviceModalidad(contract.getProviderService().getModalidad())
                .providerId(contract.getProviderService().getProvider() != null ? contract.getProviderService().getProvider().getId() : null)
                .providerName(contract.getProviderService().getProvider() != null ? (contract.getProviderService().getProvider().getFirstname() + " " + (contract.getProviderService().getProvider().getLastname() != null ? contract.getProviderService().getProvider().getLastname() : "")).trim() : null)
                .providerEmail(contract.getProviderService().getProvider() != null ? contract.getProviderService().getProvider().getEmail() : null)
                .providerTel(contract.getProviderService().getProvider() != null ? contract.getProviderService().getProvider().getTel() : null)
                .subcategoryId(contract.getProviderService().getSubcategory() != null ? contract.getProviderService().getSubcategory().getId() : null)
                .subcategoryName(contract.getProviderService().getSubcategory() != null ? contract.getProviderService().getSubcategory().getName() : null)
                .generalCategoryName(contract.getProviderService().getSubcategory() != null && contract.getProviderService().getSubcategory().getGeneralService() != null ? contract.getProviderService().getSubcategory().getGeneralService().getName() : null)
                .build()
        ).toList();
    }

    @Transactional(readOnly = true)
    public List<ContractResponse> getAllContractsByProvider(Integer providerId) {
        List<ServiceContractEntity> contracts = contractRepository.findByProviderService_Provider_IdAndArchivedFalse(providerId);
        return contracts.stream()
                .map(contract -> ContractResponse.builder()
                        .id(contract.getId())
                        .serviceId(contract.getProviderService().getId())
                        .customerId(contract.getCustomer() != null ? contract.getCustomer().getId() : null)
                        .customerUsername(contract.getCustomer() != null ? contract.getCustomer().getUsername() : null)
                        .customerEmail(contract.getCustomer() != null ? contract.getCustomer().getEmail() : null)
                        .customerTel(contract.getCustomer() != null ? contract.getCustomer().getTel() : null)
                        .bookedDate(contract.getBookedDate())
                        .bookedDayOfWeek(contract.getBookedDayOfWeek() != null ? contract.getBookedDayOfWeek().name() : null)
                        .startTime(contract.getStartTime())
                        .endTime(contract.getEndTime())
                        .createdAt(contract.getCreatedAt())
                        .status(contract.getStatus())
                        .paymentReference(contract.getPaymentReference())
                        .paymentStatus(resolvePaymentStatus(contract.getId()))
                        .completedAt(contract.getCompletedAt())
                        .completedById(contract.getCompletedBy() != null ? contract.getCompletedBy().getId() : null)
                        .serviceTitle(contract.getProviderService().getTitle())
                        .serviceDescription(contract.getProviderService().getDescription())
                        .servicePrice(contract.getProviderService().getPrice())
                        .serviceTarifa(contract.getProviderService().getTarifa())
                        .serviceModalidad(contract.getProviderService().getModalidad())
                        .providerId(contract.getProviderService().getProvider() != null ? contract.getProviderService().getProvider().getId() : null)
                        .providerName(contract.getProviderService().getProvider() != null ? (contract.getProviderService().getProvider().getFirstname() + " " + (contract.getProviderService().getProvider().getLastname() != null ? contract.getProviderService().getProvider().getLastname() : "")).trim() : null)
                        .providerEmail(contract.getProviderService().getProvider() != null ? contract.getProviderService().getProvider().getEmail() : null)
                        .providerTel(contract.getProviderService().getProvider() != null ? contract.getProviderService().getProvider().getTel() : null)
                        .subcategoryId(contract.getProviderService().getSubcategory() != null ? contract.getProviderService().getSubcategory().getId() : null)
                        .subcategoryName(contract.getProviderService().getSubcategory() != null ? contract.getProviderService().getSubcategory().getName() : null)
                        .generalCategoryName(contract.getProviderService().getSubcategory() != null && contract.getProviderService().getSubcategory().getGeneralService() != null ? contract.getProviderService().getSubcategory().getGeneralService().getName() : null)
                        .build())
                .toList();
    }

    /**
     * Marca como COMPLETADO los contratos CONFIRMADO cuyo horario ya pas3.
     * Regla: bookedDate < hoy, o bookedDate == hoy y endTime < ahora.
     * Devuelve la cantidad de contratos actualizados.
     */
    @Transactional
    public int autoCompleteOverdue() {
        List<ServiceContractEntity> confirmed = contractRepository.findByStatusIgnoreCase("CONFIRMADO");
        if (confirmed == null || confirmed.isEmpty()) return 0;
        int updated = 0;
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();
        for (ServiceContractEntity c : confirmed) {
            LocalDate d = c.getBookedDate();
            LocalTime end = c.getEndTime();
            boolean shouldComplete = false;
            if (d != null) {
                if (d.isBefore(today)) shouldComplete = true;
                else if (d.isEqual(today) && end != null && end.isBefore(now)) shouldComplete = true;
            }
            if (shouldComplete) {
                c.setStatus("COMPLETADO");
                c.setCompletedAt(LocalDateTime.now());
                contractRepository.save(c);
                updated++;
            }
        }
        return updated;
    }

    @Transactional
    public ContractResponse advanceStatus(Long contractId) {
        ServiceContractEntity entity = contractRepository.findById(contractId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contrato no encontrado"));
        String current = entity.getStatus() != null ? entity.getStatus().toUpperCase() : "PENDIENTE";
        if ("PENDIENTE".equals(current)) entity.setStatus("CONFIRMADO");
        else if ("CONFIRMADO".equals(current)) entity.setStatus("COMPLETADO");
        entity = contractRepository.save(entity);
        return ContractResponse.builder()
                .id(entity.getId())
                .serviceId(entity.getProviderService().getId())
                .customerId(entity.getCustomer() != null ? entity.getCustomer().getId() : null)
                .customerUsername(entity.getCustomer() != null ? entity.getCustomer().getUsername() : null)
                .customerEmail(entity.getCustomer() != null ? entity.getCustomer().getEmail() : null)
                .customerTel(entity.getCustomer() != null ? entity.getCustomer().getTel() : null)
                .bookedDate(entity.getBookedDate())
                .bookedDayOfWeek(entity.getBookedDayOfWeek() != null ? entity.getBookedDayOfWeek().name() : null)
                .startTime(entity.getStartTime())
                .endTime(entity.getEndTime())
                .createdAt(entity.getCreatedAt())
                .status(entity.getStatus())
                .paymentReference(entity.getPaymentReference())
                .paymentStatus(resolvePaymentStatus(entity.getId()))
                .serviceTitle(entity.getProviderService().getTitle())
                .serviceDescription(entity.getProviderService().getDescription())
                .servicePrice(entity.getProviderService().getPrice())
                .serviceTarifa(entity.getProviderService().getTarifa())
                .serviceModalidad(entity.getProviderService().getModalidad())
                .providerId(entity.getProviderService().getProvider() != null ? entity.getProviderService().getProvider().getId() : null)
                .providerName(entity.getProviderService().getProvider() != null ? (entity.getProviderService().getProvider().getFirstname() + " " + (entity.getProviderService().getProvider().getLastname() != null ? entity.getProviderService().getProvider().getLastname() : "")).trim() : null)
                .providerEmail(entity.getProviderService().getProvider() != null ? entity.getProviderService().getProvider().getEmail() : null)
                .providerTel(entity.getProviderService().getProvider() != null ? entity.getProviderService().getProvider().getTel() : null)
                .subcategoryId(entity.getProviderService().getSubcategory() != null ? entity.getProviderService().getSubcategory().getId() : null)
                .subcategoryName(entity.getProviderService().getSubcategory() != null ? entity.getProviderService().getSubcategory().getName() : null)
                .generalCategoryName(entity.getProviderService().getSubcategory() != null && entity.getProviderService().getSubcategory().getGeneralService() != null ? entity.getProviderService().getSubcategory().getGeneralService().getName() : null)
                .build();
    }

    private final NotificationsService notificationsService;

    @Transactional
    public ContractResponse cancelContract(Long contractId, String reason, Integer canceledById) {
        if (reason == null || reason.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El motivo de cancelación es obligatorio");
        }
        ServiceContractEntity entity = contractRepository.findById(contractId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contrato no encontrado"));

        // Validar que la cancelación sea al menos 2 días antes de la fecha reservada
        if (entity.getBookedDate() != null) {
            LocalDate today = LocalDate.now();
            LocalDate bookedDate = entity.getBookedDate();
            long daysUntilService = java.time.temporal.ChronoUnit.DAYS.between(today, bookedDate);
            if (daysUntilService < 2) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, 
                    "No se puede cancelar con menos de 2 días de anticipación. Faltan " + daysUntilService + " día(s).");
            }
        }

        if (!"CANCELADO".equalsIgnoreCase(entity.getStatus())) {
            entity.setStatus("CANCELADO");
        }
        entity.setCancellationReason(reason);
        entity.setCanceledAt(LocalDateTime.now());
        if (canceledById != null) {
            userRepository.findById(canceledById).ifPresent(entity::setCanceledBy);
        }
        entity = contractRepository.save(entity);

        // Liberar el horario cancelado eliminando el registro del contrato para que quede disponible nuevamente
        // No eliminamos el contrato porque necesitamos el historial, pero el horario queda libre
        // porque al consultar disponibilidad se filtran contratos CANCELADOS
        log.info("Contrato {} cancelado. El horario {} - {} del día {} queda disponible nuevamente.",
                contractId, entity.getStartTime(), entity.getEndTime(), entity.getBookedDate());

        // Notificaciones por cancelación
        try {
            String serviceTitle = entity.getProviderService() != null ? entity.getProviderService().getTitle() : "Servicio";
            String customerUsername = entity.getCustomer() != null ? entity.getCustomer().getUsername() : null;
            String providerUsername = entity.getProviderService() != null && entity.getProviderService().getProvider() != null
                    ? entity.getProviderService().getProvider().getUsername() : null;
            String whoCanceled = null;
            if (entity.getCanceledBy() != null) {
                whoCanceled = entity.getCanceledBy().getUsername();
            }
            if (customerUsername != null) {
                notificationsService.create(
                        customerUsername,
                        "payment_canceled",
                        "Servicio cancelado",
                        (whoCanceled != null ? (whoCanceled + " ") : "") + "canceló el servicio: " + serviceTitle,
                        "client",
                        reason
                );
            }
            if (providerUsername != null) {
                notificationsService.create(
                        providerUsername,
                        "payment_canceled",
                        "Servicio cancelado",
                        (whoCanceled != null ? (whoCanceled + " ") : "El cliente ") + "canceló el servicio: " + serviceTitle,
                        "provider",
                        reason
                );
            }
        } catch (Exception e) {
            // No romper flujo por notificaciones
        }

        return ContractResponse.builder()
                .id(entity.getId())
                .serviceId(entity.getProviderService().getId())
                .customerId(entity.getCustomer() != null ? entity.getCustomer().getId() : null)
                .bookedDate(entity.getBookedDate())
                .bookedDayOfWeek(entity.getBookedDayOfWeek() != null ? entity.getBookedDayOfWeek().name() : null)
                .startTime(entity.getStartTime())
                .endTime(entity.getEndTime())
                .createdAt(entity.getCreatedAt())
                .status(entity.getStatus())
                .paymentReference(entity.getPaymentReference())
                .paymentStatus(resolvePaymentStatus(entity.getId()))
                .cancellationReason(entity.getCancellationReason())
                .canceledAt(entity.getCanceledAt())
                .canceledById(entity.getCanceledBy() != null ? entity.getCanceledBy().getId() : null)
                .serviceTitle(entity.getProviderService().getTitle())
                .serviceDescription(entity.getProviderService().getDescription())
                .servicePrice(entity.getProviderService().getPrice())
                .serviceTarifa(entity.getProviderService().getTarifa())
                .serviceModalidad(entity.getProviderService().getModalidad())
                .providerId(entity.getProviderService().getProvider() != null ? entity.getProviderService().getProvider().getId() : null)
                .providerName(entity.getProviderService().getProvider() != null ? (entity.getProviderService().getProvider().getFirstname() + " " + (entity.getProviderService().getProvider().getLastname() != null ? entity.getProviderService().getProvider().getLastname() : "")).trim() : null)
                .providerEmail(entity.getProviderService().getProvider() != null ? entity.getProviderService().getProvider().getEmail() : null)
                .providerTel(entity.getProviderService().getProvider() != null ? entity.getProviderService().getProvider().getTel() : null)
                .subcategoryId(entity.getProviderService().getSubcategory() != null ? entity.getProviderService().getSubcategory().getId() : null)
                .subcategoryName(entity.getProviderService().getSubcategory() != null ? entity.getProviderService().getSubcategory().getName() : null)
                .generalCategoryName(entity.getProviderService().getSubcategory() != null && entity.getProviderService().getSubcategory().getGeneralService() != null ? entity.getProviderService().getSubcategory().getGeneralService().getName() : null)
                .build();
    }

    @Transactional(readOnly = true)
    public List<AvailableSlotResponse> getAvailableSlots(Long serviceId, LocalDate date) {
        ProviderServiceEntity service = providerServiceRepository.findById(serviceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado"));

        DayOfWeek day = mapToCustomDayOfWeek(date);
        List<ServiceContractEntity> contractsSameDay = contractRepository
                .findByProviderService_IdAndBookedDate(serviceId, date);

        List<ProviderAvailabilityEntity> dayAvailabilities = service.getAvailabilities().stream()
                .filter(a -> Boolean.TRUE.equals(a.getAvailable()))
                .filter(a -> a.getDayOfWeek() == day)
                .toList();

        List<AvailableSlotResponse> result = new ArrayList<>();
        for (ProviderAvailabilityEntity a : dayAvailabilities) {
            // Solo considerar contratos activos (no cancelados) para verificar disponibilidad
            boolean taken = contractsSameDay.stream()
                    .filter(c -> !"CANCELADO".equalsIgnoreCase(c.getStatus()))
                    .anyMatch(c -> timeOverlaps(a.getStartTime(), a.getEndTime(), c.getStartTime(), c.getEndTime())
            );
            if (!taken) {
                result.add(AvailableSlotResponse.builder()
                        .availabilityId(a.getId())
                        .startTime(a.getStartTime())
                        .endTime(a.getEndTime())
                        .build());
            }
        }
        return result;
    }

    @Transactional
    public ContractResponse completeContract(Long contractId, Integer completedById) {
        ServiceContractEntity entity = contractRepository.findById(contractId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contrato no encontrado"));

        if ("CANCELADO".equalsIgnoreCase(entity.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede completar un contrato cancelado");
        }
        if (!"COMPLETADO".equalsIgnoreCase(entity.getStatus())) {
            entity.setStatus("COMPLETADO");
            entity.setCompletedAt(LocalDateTime.now());
            if (completedById != null) {
                userRepository.findById(completedById).ifPresent(entity::setCompletedBy);
            }
            entity = contractRepository.save(entity);

            // Notificaciones al completar
            try {
                String serviceTitle = entity.getProviderService() != null ? entity.getProviderService().getTitle() : "Servicio";
                String customerUsername = entity.getCustomer() != null ? entity.getCustomer().getUsername() : null;
                String providerUsername = entity.getProviderService() != null && entity.getProviderService().getProvider() != null
                        ? entity.getProviderService().getProvider().getUsername() : null;
                if (customerUsername != null) {
                    notificationsService.create(
                            customerUsername,
                            "contract_completed",
                            "Servicio completado",
                            "Marcaste como completado: " + serviceTitle,
                            "client",
                            String.valueOf(entity.getId())
                    );
                }
                if (providerUsername != null) {
                    notificationsService.create(
                            providerUsername,
                            "contract_completed",
                            "Servicio completado",
                            "El cliente marcó como completado: " + serviceTitle,
                            "provider",
                            String.valueOf(entity.getId())
                    );
                }
            } catch (Exception ignored) { }
        }

        return ContractResponse.builder()
                .id(entity.getId())
                .serviceId(entity.getProviderService().getId())
                .customerId(entity.getCustomer() != null ? entity.getCustomer().getId() : null)
                .customerUsername(entity.getCustomer() != null ? entity.getCustomer().getUsername() : null)
                .customerEmail(entity.getCustomer() != null ? entity.getCustomer().getEmail() : null)
                .customerTel(entity.getCustomer() != null ? entity.getCustomer().getTel() : null)
                .bookedDate(entity.getBookedDate())
                .bookedDayOfWeek(entity.getBookedDayOfWeek() != null ? entity.getBookedDayOfWeek().name() : null)
                .startTime(entity.getStartTime())
                .endTime(entity.getEndTime())
                .createdAt(entity.getCreatedAt())
                .status(entity.getStatus())
                .paymentReference(entity.getPaymentReference())
                .cancellationReason(entity.getCancellationReason())
                .canceledAt(entity.getCanceledAt())
                .canceledById(entity.getCanceledBy() != null ? entity.getCanceledBy().getId() : null)
                .completedAt(entity.getCompletedAt())
                .completedById(entity.getCompletedBy() != null ? entity.getCompletedBy().getId() : null)
                .serviceTitle(entity.getProviderService().getTitle())
                .serviceDescription(entity.getProviderService().getDescription())
                .servicePrice(entity.getProviderService().getPrice())
                .serviceTarifa(entity.getProviderService().getTarifa())
                .serviceModalidad(entity.getProviderService().getModalidad())
                .providerId(entity.getProviderService().getProvider() != null ? entity.getProviderService().getProvider().getId() : null)
                .providerName(entity.getProviderService().getProvider() != null ? (entity.getProviderService().getProvider().getFirstname() + " " + (entity.getProviderService().getProvider().getLastname() != null ? entity.getProviderService().getProvider().getLastname() : "")).trim() : null)
                .providerEmail(entity.getProviderService().getProvider() != null ? entity.getProviderService().getProvider().getEmail() : null)
                .providerTel(entity.getProviderService().getProvider() != null ? entity.getProviderService().getProvider().getTel() : null)
                .subcategoryId(entity.getProviderService().getSubcategory() != null ? entity.getProviderService().getSubcategory().getId() : null)
                .subcategoryName(entity.getProviderService().getSubcategory() != null ? entity.getProviderService().getSubcategory().getName() : null)
                .generalCategoryName(entity.getProviderService().getSubcategory() != null && entity.getProviderService().getSubcategory().getGeneralService() != null ? entity.getProviderService().getSubcategory().getGeneralService().getName() : null)
                .build();
    }

    @Transactional
    public int archiveCompletedContracts(Integer customerId) {
        List<ServiceContractEntity> all = contractRepository.findByCustomerId(customerId);
        List<ServiceContractEntity> toArchive = all.stream()
                .filter(c -> c.getArchived() == null || !c.getArchived())
                .filter(c -> "COMPLETADO".equalsIgnoreCase(c.getStatus()) || "CANCELADO".equalsIgnoreCase(c.getStatus()))
                .toList();
        toArchive.forEach(c -> c.setArchived(true));
        contractRepository.saveAll(toArchive);
        log.info("Archivados {} contratos para el cliente {}", toArchive.size(), customerId);
        return toArchive.size();
    }

    private boolean timeOverlaps(LocalTime aStart, LocalTime aEnd, LocalTime bStart, LocalTime bEnd) {
        return aStart.isBefore(bEnd) && aEnd.isAfter(bStart);
    }

    private DayOfWeek mapToCustomDayOfWeek(LocalDate date) {
        return switch (date.getDayOfWeek()) {
            case MONDAY -> DayOfWeek.LUNES;
            case TUESDAY -> DayOfWeek.MARTES;
            case WEDNESDAY -> DayOfWeek.MIERCOLES;
            case THURSDAY -> DayOfWeek.JUEVES;
            case FRIDAY -> DayOfWeek.VIERNES;
            case SATURDAY -> DayOfWeek.SABADO;
            case SUNDAY -> DayOfWeek.DOMINGO;
        };
    }

    @Transactional(readOnly = true)
    public Optional<ServiceContractEntity> getById(Long contractId) {
        return contractRepository.findById(contractId);
    }

    private String resolvePaymentStatus(Long contractId) {
        try {
            var payments = paymentRepository.findByContractId(contractId);
            if (payments == null || payments.isEmpty()) return null;
            boolean approved = payments.stream().anyMatch(p -> "approved".equalsIgnoreCase(p.getStatus()));
            if (approved) return "approved";
            boolean pending = payments.stream().anyMatch(p -> {
                String s = p.getStatus() != null ? p.getStatus().toLowerCase() : "";
                return s.contains("pending") || s.contains("in_process");
            });
            if (pending) return "pending";
            boolean rejected = payments.stream().anyMatch(p -> "rejected".equalsIgnoreCase(p.getStatus()));
            if (rejected) return "rejected";
            return payments.get(0).getStatus();
        } catch (Exception e) {
            return null;
        }
    }
}

