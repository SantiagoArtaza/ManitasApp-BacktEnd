package ps.utn.frc.tup.ManitasApp.models.service;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
/**
 * Entidad que representa una subcategoría de servicio dentro del sistema.
 *
 * <p>
 * Cada subcategoría pertenece a un {@link ServiceGeneralEntity} (categoría general)
 * y puede estar asociada a múltiples servicios ofrecidos por distintos prestadores
 * ({@link ProviderServiceEntity}).
 * </p>
 *
 * <p>
 * Se almacena en la tabla <b>"service_subcategory"</b> y agrupa los servicios
 * según un área específica, por ejemplo: Electricidad, Plomería, Limpieza, etc.
 * </p>
 *
 * Campos principales:
 * <ul>
 *   <li><b>id:</b> identificador único de la subcategoría.</li>
 *   <li><b>name:</b> nombre descriptivo de la subcategoría (ejemplo: "Electricidad").</li>
 *   <li><b>description:</b> breve detalle o explicación del tipo de servicio.</li>
 *   <li><b>generalService:</b> categoría general a la que pertenece.</li>
 *   <li><b>providers:</b> lista de servicios ofrecidos por prestadores asociados a esta subcategoría.</li>
 * </ul>
 *
 * <p>
 * Utiliza anotaciones de Lombok para generar automáticamente getters, setters y constructores,
 * y se integra con JPA mediante {@link Entity}, {@link Table}, {@link ManyToOne} y {@link OneToMany}.
 * </p>
 *
 */
@Entity
@Table(name = "service_subcategory")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceSubcategoryEntity {

    /** Identificador único de la subcategoría de servicio. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Nombre de la subcategoría */
    private String name;

    /** Descripción o detalle adicional de la subcategoría. */
    private String description;

    /** Categoría general a la que pertenece esta subcategoría.*/
    @ManyToOne
    @JoinColumn(name = "general_service_id")
    @JsonIgnore
    private ServiceGeneralEntity generalService;

    /** Lista de servicios ofrecidos por prestadores que pertenecen a esta subcategoría.*/
    @OneToMany(mappedBy = "subcategory", fetch = FetchType.EAGER)
    private List<ProviderServiceEntity> providers;

}
