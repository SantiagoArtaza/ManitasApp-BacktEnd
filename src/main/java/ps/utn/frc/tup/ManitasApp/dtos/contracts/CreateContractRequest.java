package ps.utn.frc.tup.ManitasApp.dtos.contracts;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class CreateContractRequest {
    private Long serviceId;
    private List<Long> availabilityIds; // IDs de ProviderAvailability seleccionados
    private LocalDate bookedDate; // opcional si el front aún no lo maneja
    private Integer customerId; // opcional (si no hay auth)
    private String paymentReference; // opcional
}

