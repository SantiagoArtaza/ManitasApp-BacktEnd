package ps.utn.frc.tup.ManitasApp.dtos;

import lombok.Data;

@Data
public class ContactRequest {
    private String nombre;
    private String email;
    private String mensaje;
}
