package ps.utn.frc.tup.ManitasApp.dtos.UserServices;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Subcategoría y categoría principal del servicio.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubcategoryDTO {
    private Long id;
    private String nombre;
    private String categoriaPrincipal;
}
