package ps.utn.frc.tup.ManitasApp.dtos.contracts;

import lombok.Data;

@Data
public class CompleteContractRequest {
    private Integer completedById; // opcional
    private String notes; // opcional, no persistido por ahora
}

