package ps.utn.frc.tup.ManitasApp.models.service;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import ps.utn.frc.tup.ManitasApp.models.auth.User;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad que representa la relación entre un prestador y un servicio ofrecido.
 *
 * <p>
 * Modela los servicios que un usuario con rol <b>PRESTADOR</b> ofrece dentro de la plataforma,
 * incluyendo su descripción, precio y estado de disponibilidad.
 * </p>
 *
 * <p>
 * Se almacena en la tabla <b>"provider_service"</b> y mantiene relaciones con:
 * </p>
 * <ul>
 *   <li>{@link ServiceSubcategoryEntity} → subcategoría del servicio.</li>
 *   <li>{@link User} → usuario proveedor del servicio.</li>
 * </ul>
 *
 * Campos principales:
 * <ul>
 *   <li><b>id:</b> identificador único del registro.</li>
 *   <li><b>subcategory:</b> categoría específica del servicio (por ejemplo, plomería, electricidad).</li>
 *   <li><b>provider:</b> usuario que ofrece el servicio.</li>
 *   <li><b>description:</b> detalle o características del servicio.</li>
 *   <li><b>price:</b> costo del servicio (tipo {@link BigDecimal}).</li>
 *   <li><b>active:</b> indica si el servicio está activo o pausado.</li>
 * </ul>
 *
 * <p>
 * Utiliza las anotaciones de Lombok para generar métodos básicos
 * y se integra con JPA mediante {@link Entity} y {@link Table}.
 * </p>
 *
 */
@Entity
@Table(name = "provider_service")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class ProviderServiceEntity {
    /** Identificador único del servicio ofrecido por el prestador. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Subcategoría a la que pertenece el servicio. */
    @ManyToOne
    @JoinColumn(name = "subcategory_id")
    @JsonIgnore
    private ServiceSubcategoryEntity subcategory;

    /** Usuario que ofrece el servicio (rol PRESTADOR). */
    @ManyToOne

    @JoinColumn(name = "provider_id")
    @JsonIgnore
    private User provider; // tu entidad de usuario con rol PRESTADOR

    @Column(name = "title", length = 500)
    private String Title ;

    private Tarifa tarifa ;

    private BigDecimal price;

    private Modalidad modalidad;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, optional = false)
    @JoinColumn(name = "location_id")
    @JsonIgnore
    private Location location;

    @OneToMany(mappedBy = "providerService", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JsonIgnore
    private List<ProviderAvailabilityEntity> availabilities = new ArrayList<>();

    /** Descripción detallada del servicio ofrecido. */
    @Column(length = 2000)
    private String description;

    @Column(columnDefinition = "text")
    private String archive;

    /** Indica si el servicio está activo (true) o deshabilitado (false). */
    private Boolean active;


}
