package ps.utn.frc.tup.ManitasApp.services.ServiciosPrestados;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ps.utn.frc.tup.ManitasApp.models.service.ProviderServiceEntity;
import ps.utn.frc.tup.ManitasApp.models.service.ServiceGeneralEntity;
import ps.utn.frc.tup.ManitasApp.models.service.ServiceSubcategoryEntity;
import ps.utn.frc.tup.ManitasApp.repositories.Services.ProviderServiceRepository;
import ps.utn.frc.tup.ManitasApp.repositories.Services.ServiceGeneralRepository;
import ps.utn.frc.tup.ManitasApp.repositories.Services.ServiceSubcategoryRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ServiceService {
    private final ServiceGeneralRepository generalRepository;
    private final ServiceSubcategoryRepository subcategoryRepository;
    private final ProviderServiceRepository providerServiceRepository;

    public List<ServiceGeneralEntity> getAllGenerals() {
        return generalRepository.findAll();
    }

    public List<ServiceSubcategoryEntity> getSubservices(Long generalId) {
        return subcategoryRepository.findByGeneralServiceId(generalId);
    }

    /**
     * Desactiva lógicamente un servicio del prestador.
     * El servicio no es borrado de la base de datos, solo se marca como inactivo.
     *
     * @param serviceId ID del servicio a desactivar
     * @param providerId ID del prestador propietario del servicio
     * @param isAdmin Si es true, permite desactivar cualquier servicio sin validar ownership
     * @return El servicio desactivado
     * @throws RuntimeException si el servicio no existe o no pertenece al prestador
     */
    public ProviderServiceEntity deactivateService(Long serviceId, Integer providerId, boolean isAdmin) {
        ProviderServiceEntity service;
        
        if (isAdmin) {
            // Admin puede desactivar cualquier servicio
            service = providerServiceRepository.findById(serviceId)
                    .orElseThrow(() -> new RuntimeException("Servicio no encontrado con ID: " + serviceId));
        } else {
            // Provider solo puede desactivar sus propios servicios
            service = providerServiceRepository.findByIdAndProviderId(serviceId, providerId)
                    .orElseThrow(() -> new RuntimeException("Servicio no encontrado o no pertenece al prestador con ID: " + providerId));
        }

        service.setActive(false);
        return providerServiceRepository.save(service);
    }

    /**
     * Activa un servicio del prestador que estaba desactivado.
     *
     * @param serviceId ID del servicio a activar
     * @param providerId ID del prestador propietario del servicio
     * @param isAdmin Si es true, permite activar cualquier servicio sin validar ownership
     * @return El servicio activado
     * @throws RuntimeException si el servicio no existe o no pertenece al prestador
     */
    public ProviderServiceEntity activateService(Long serviceId, Integer providerId, boolean isAdmin) {
        ProviderServiceEntity service;
        
        if (isAdmin) {
            // Admin puede activar cualquier servicio
            service = providerServiceRepository.findById(serviceId)
                    .orElseThrow(() -> new RuntimeException("Servicio no encontrado con ID: " + serviceId));
        } else {
            // Provider solo puede activar sus propios servicios
            service = providerServiceRepository.findByIdAndProviderId(serviceId, providerId)
                    .orElseThrow(() -> new RuntimeException("Servicio no encontrado o no pertenece al prestador con ID: " + providerId));
        }

        service.setActive(true);
        return providerServiceRepository.save(service);
    }

    /**
     * Desactiva un servicio sin requerir autenticación (modo desarrollo).
     */
    public ProviderServiceEntity deactivateServiceWithoutAuth(Long serviceId) {
        ProviderServiceEntity service = providerServiceRepository.findById(serviceId)
                .orElseThrow(() -> new RuntimeException("Servicio no encontrado con ID: " + serviceId));
        service.setActive(false);
        return providerServiceRepository.save(service);
    }

    /**
     * Activa un servicio sin requerir autenticación (modo desarrollo).
     */
    public ProviderServiceEntity activateServiceWithoutAuth(Long serviceId) {
        ProviderServiceEntity service = providerServiceRepository.findById(serviceId)
                .orElseThrow(() -> new RuntimeException("Servicio no encontrado con ID: " + serviceId));
        service.setActive(true);
        return providerServiceRepository.save(service);
    }
}
