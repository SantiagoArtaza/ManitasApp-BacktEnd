package ps.utn.frc.tup.ManitasApp.services.contracts;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ps.utn.frc.tup.ManitasApp.dtos.contracts.ContractResponse;
import ps.utn.frc.tup.ManitasApp.dtos.contracts.CreateContractRequest;
import ps.utn.frc.tup.ManitasApp.models.auth.User;
import ps.utn.frc.tup.ManitasApp.models.contracts.ServiceContractEntity;
import ps.utn.frc.tup.ManitasApp.models.service.ProviderAvailabilityEntity;
import ps.utn.frc.tup.ManitasApp.models.service.ProviderServiceEntity;
import ps.utn.frc.tup.ManitasApp.repositories.Services.ProviderServiceRepository;
import ps.utn.frc.tup.ManitasApp.repositories.User.UserRepository;
import ps.utn.frc.tup.ManitasApp.repositories.contracts.ServiceContractRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ContractService {

    private final ProviderServiceRepository providerServiceRepository;
    private final UserRepository userRepository;
    private final ServiceContractRepository contractRepository;

    @Transactional
    public List<ContractResponse> createContracts(CreateContractRequest request) {
        if (request.getServiceId() == null || request.getAvailabilityIds() == null || request.getAvailabilityIds().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "serviceId y availabilityIds son obligatorios");
        }
        System.out.println( request);
        ProviderServiceEntity service = providerServiceRepository.findById(request.getServiceId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado"));

        User customer = null;
        if (request.getCustomerId() != null) {
            customer = userRepository.findById(request.getCustomerId())
                    .orElse(null); // no forzar por ahora
        }

        // Marcar como no disponibles las disponibilidades seleccionadas y crear contratos
        List<ContractResponse> responses = new ArrayList<>();

        for (Long availabilityId : request.getAvailabilityIds()) {
            ProviderAvailabilityEntity match = service.getAvailabilities()
                    .stream()
                    .filter(a -> Objects.equals(a.getId(), availabilityId))
                    .findFirst()
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Disponibilidad no pertenece al servicio"));

            // Marcar como NO disponible
            match.setAvailable(false);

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
                    .build();

            ServiceContractEntity saved = contractRepository.save(contract);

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
                    .build());
        }

        System.out.println( request);
        System.out.println( request);
        System.out.println( request);
        // Guardar cambios en el servicio (availabilities actualizadas)
        providerServiceRepository.save(service);

        return responses;
    }
}

