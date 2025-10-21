package ps.utn.frc.tup.ManitasApp.dtos.Service;

import lombok.Data;

@Data
public class SubserviceRequest {
    private String name;
    private String description;
    private Long generalServiceId;
}