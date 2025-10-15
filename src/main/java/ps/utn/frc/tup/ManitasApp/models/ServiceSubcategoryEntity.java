package ps.utn.frc.tup.ManitasApp.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "service_subcategory")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceSubcategoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;           // Ej: Electricidad
    private String description;

    @ManyToOne
    @JoinColumn(name = "general_service_id")
    @JsonIgnore
    private ServiceGeneralEntity generalService;

    @OneToMany(mappedBy = "subcategory")
    private List<ProviderServiceEntity> providers;

}
