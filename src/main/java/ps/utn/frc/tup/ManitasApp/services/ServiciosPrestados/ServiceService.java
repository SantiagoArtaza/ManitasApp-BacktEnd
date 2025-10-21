package ps.utn.frc.tup.ManitasApp.services.ServiciosPrestados;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ps.utn.frc.tup.ManitasApp.models.service.ServiceGeneralEntity;
import ps.utn.frc.tup.ManitasApp.models.service.ServiceSubcategoryEntity;
import ps.utn.frc.tup.ManitasApp.repositories.Services.ServiceGeneralRepository;
import ps.utn.frc.tup.ManitasApp.repositories.Services.ServiceSubcategoryRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ServiceService {
    private final ServiceGeneralRepository generalRepository;
    private final ServiceSubcategoryRepository subcategoryRepository;

    public List<ServiceGeneralEntity> getAllGenerals() {
        return generalRepository.findAll();
    }

    public List<ServiceSubcategoryEntity> getSubservices(Long generalId) {
        return subcategoryRepository.findByGeneralServiceId(generalId);
    }
}
