package ps.utn.frc.tup.ManitasApp.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "service_general")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceGeneralEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;           // Ej: Hogar y limpieza
    private String description;

    @OneToMany(mappedBy = "generalService", cascade = CascadeType.ALL)
    private List<ServiceSubcategoryEntity> subservices;
}
