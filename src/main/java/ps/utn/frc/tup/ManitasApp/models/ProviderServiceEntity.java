package ps.utn.frc.tup.ManitasApp.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "provider_service")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProviderServiceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "subcategory_id")
    @JsonIgnore
    private ServiceSubcategoryEntity subcategory;

    @ManyToOne
    @JoinColumn(name = "provider_id")
    private User provider; // tu entidad de usuario con rol PRESTADOR

    private String description;
    private BigDecimal price;
    private Boolean active;
}
