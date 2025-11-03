package ps.utn.frc.tup.ManitasApp.dtos.MercadoPago;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WebhookNotificationDTO {
    private String action;
    
    @JsonProperty("api_version")
    private String apiVersion;
    
    private WebhookDataDTO data;
    
    @JsonProperty("date_created")
    private String dateCreated;
    
    private Long id;
    
    @JsonProperty("live_mode")
    private Boolean liveMode;
    
    private String type;
    
    @JsonProperty("user_id")
    private Long userId;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WebhookDataDTO {
        private String id;
    }
}
