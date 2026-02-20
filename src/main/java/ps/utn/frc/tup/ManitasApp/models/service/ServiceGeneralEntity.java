package ps.utn.frc.tup.ManitasApp.models.service;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Representa una categoría general de servicios dentro de la aplicación.
 *
 * <p>Esta entidad es la raíz jerárquica de un conjunto de subcategorías
 * específicas ({@link ServiceSubcategoryEntity}) que agrupan servicios
 * ofrecidos por los prestadores. Se utiliza para estructurar y
 * clasificar los distintos tipos de servicios disponibles en la plataforma.</p>
 *
 * <h2>Atributos</h2>
 * <ul>
 *   <li>{@code id}: Identificador único del servicio general (autogenerado).</li>
 *   <li>{@code name}: Nombre de la categoría general (ej.: "Hogar y limpieza").</li>
 *   <li>{@code description}: Descripción del tipo de servicios incluidos.</li>
 *   <li>{@code subservices}: Lista de subcategorías relacionadas.</li>
 * </ul>
 *
 */
@Entity
@Table(name = "service_general")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceGeneralEntity {
    /**
     * Identificador único del servicio general.
     * Se genera automáticamente mediante la estrategia de identidad.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
     * Nombre de la categoría general de servicios.
     * Ejemplo: "Hogar y limpieza".
     */
    private String name;

    /**
     * Descripción general del tipo de servicios que abarca esta categoría.
     */
    private String description;

    /**
     * Lista de subcategorías pertenecientes a esta categoría general.
     *
     * <p>Relación bidireccional con {@link ServiceSubcategoryEntity}
     * mapeada por el campo {@code generalService} en la entidad hija.</p>
     */
    @OneToMany(mappedBy = "generalService", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<ServiceSubcategoryEntity> subservices;
}
