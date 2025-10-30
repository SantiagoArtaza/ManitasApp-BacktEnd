package ps.utn.frc.tup.ManitasApp.models.auth;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * Representa la entidad {@code User} del sistema.
 * <p>
 * Esta clase modela a los usuarios registrados en la aplicación, almacenando
 * información personal, credenciales de acceso y estado de verificación.
 * Implementa la interfaz {@link UserDetails} de Spring Security para integrarse
 * con el sistema de autenticación y autorización.
 * </p>
 *
 * <p>
 * La entidad se persiste en la tabla <b>"users"</b> y define una restricción única
 * sobre los campos {@code username} y {@code email}.
 * </p>
 *
 * <h3>Campos principales:</h3>
 * <ul>
 *   <li><b>id:</b> Identificador único del usuario (autogenerado).</li>
 *   <li><b>username:</b> Nombre de usuario, utilizado para autenticación.</li>
 *   <li><b>firstname / lastname:</b> Nombre y apellido del usuario.</li>
 *   <li><b>email:</b> Correo electrónico, también único.</li>
 *   <li><b>tel:</b> Teléfono de contacto.</li>
 *   <li><b>dni:</b> Documento nacional de identidad.</li>
 *   <li><b>photo:</b> URL o ruta a la foto de perfil.</li>
 *   <li><b>password:</b> Contraseña cifrada.</li>
 *   <li><b>role:</b> Rol asignado al usuario (ADMIN, USER, etc.).</li>
 *   <li><b>enabled:</b> Indica si la cuenta está habilitada.</li>
 *   <li><b>delete:</b> Indica si el usuario fue eliminado lógicamente.</li>
 *   <li><b>verificationToken:</b> Token usado para verificar la cuenta.</li>
 *   <li><b>isVerified:</b> Indica si el correo del usuario fue verificado.</li>
 *   <li><b>resetToken:</b> Token utilizado para la recuperación de contraseña.</li>
 *   <li><b>createdAt:</b> Fecha y hora de creación del usuario.</li>
 * </ul>
 *
 * <h3>Integración con Spring Security:</h3>
 * <ul>
 *   <li>El método {@link #getAuthorities()} devuelve la lista de roles (authorities)
 *       del usuario a partir del campo {@code role}.</li>
 *   <li>El método {@link #isEnabled()} combina el estado {@code enabled},
 *       {@code isVerified} y {@code delete} para determinar si el usuario
 *       puede autenticarse.</li>
 * </ul>
 *
 * <h3>Anotaciones destacadas:</h3>
 * <ul>
 *   <li>{@link Data}: Genera automáticamente getters, setters, equals, hashCode y toString.</li>
 *   <li>{@link Builder}: Permite construir instancias de la clase usando el patrón Builder.</li>
 *   <li>{@link Entity}: Marca la clase como una entidad JPA.</li>
 *   <li>{@link Table}: Define el nombre de la tabla y restricciones únicas.</li>
 * </ul>
 *
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="users", uniqueConstraints = {@UniqueConstraint(columnNames = {"username","email"})})
public class User implements UserDetails {

    /** Identificador único del usuario. */
    @Id
    @GeneratedValue
    Integer id;

    /** Nombre de usuario. */
    @Column(nullable = false)
    String username;

    /** Nombre real del usuario. */
    @Column(nullable = false)
    String firstname;

    /** Apellido del usuario. */
    String lastname;

    /** Correo electrónico del usuario, es único y obligatorio. */
    @Column(nullable = false)
    String email;

    /** Teléfono de contacto. */
    String tel;

    /** Documento nacional de identidad. */
    int dni;

    /** URL a la foto de perfil del usuario. */
    String photo;

    /** Contraseña. */
    String password;

    /** Rol del usuario. */
    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    Role role;

    /** Indica si la cuenta del usuario está habilitada. */
    boolean enabled;

    /** Indica si el usuario fue eliminado lógicamente (soft delete). */
    boolean delete;

    /** Token utilizado para verificar la cuenta del usuario. */
    @Column(name = "verification_token")
    private String verificationToken;

    /** Indica si el correo del usuario ha sido verificado. */
    @Column(name = "is_verified")
    private boolean isVerified;

    /** Token utilizado para la recuperación de contraseña. */
    @Column(name = "reset_token")
    private String resetToken;

    /** Fecha y hora de creación del usuario. */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Método que se ejecuta antes de persistir el usuario en la base de datos.
     * Establece automáticamente la fecha de creación si no está definida.
     */
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    /**
     * Devuelve el nombre de usuario utilizado para autenticación.
     *
     * @return el nombre de usuario.
     */
    @Override
    public String getUsername() {
        return username;
    }

    /**
     * Devuelve la contraseña del usuario.
     *
     * @return la contraseña cifrada.
     */
    @Override
    public String getPassword() {
        return password;
    }

    /**
     * Devuelve las autoridades (roles) asociadas al usuario.
     *
     * @return lista con el rol del usuario como {@link SimpleGrantedAuthority}.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority((role.name())));
    }

    /** @return {@code true} siempre, indicando que la cuenta no expira. */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /** @return {@code true} siempre, indicando que la cuenta no está bloqueada. */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /** @return {@code true} siempre, indicando que las credenciales no expiran. */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * Determina si la cuenta del usuario está activa.
     * <p>
     * Un usuario se considera habilitado si está marcado como {@code enabled},
     * ha verificado su correo ({@code isVerified}) y no ha sido eliminado ({@code delete} = false).
     * </p>
     *
     * @return {@code true} si el usuario está habilitado y verificado.
     */
    @Override
    public boolean isEnabled() {
        return enabled && isVerified && !delete;
    }
}
