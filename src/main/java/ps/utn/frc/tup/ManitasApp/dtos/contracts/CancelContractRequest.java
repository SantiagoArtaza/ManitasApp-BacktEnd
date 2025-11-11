package ps.utn.frc.tup.ManitasApp.dtos.contracts;

import lombok.Data;

@Data
public class CancelContractRequest {
    private String reason;
    private Integer canceledById; // opcional, si hay contexto de usuario
}
