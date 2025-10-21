package ps.utn.frc.tup.ManitasApp.models.auth;

/**
 * Enumeración que define los roles disponibles en el sistema.
 *
 * Los roles determinan los permisos y el nivel de acceso de cada usuario
 * dentro de la aplicación.
 *
 * <p>Valores posibles:</p>
 * <ul>
 *   <li><b>ADMIN</b>: acceso completo al sistema.</li>
 *   <li><b>PRESTADOR</b>: usuario que ofrece servicios.</li>
 *   <li><b>CONTRATADOR</b>: usuario que contrata servicios.</li>
 *   <li><b>USER</b>: usuario general con permisos limitados.</li>
 * </ul>
 *
 */
public enum Role {
    ADMIN,
    PRESTADOR,
    CONTRATADOR,
    USER
}
