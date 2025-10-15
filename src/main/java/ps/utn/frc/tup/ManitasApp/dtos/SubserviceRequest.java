package ps.utn.frc.tup.ManitasApp.dtos;

import lombok.Data;

@Data
public class SubserviceRequest {
    private String name;
    private String description;
    private Long generalServiceId;
}