package ps.utn.frc.tup.ManitasApp.controllers.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ps.utn.frc.tup.ManitasApp.dtos.Service.ProviderServiceRequest;
import ps.utn.frc.tup.ManitasApp.dtos.Service.ServiceGeneralRequest;
import ps.utn.frc.tup.ManitasApp.dtos.Service.SubserviceRequest;
import ps.utn.frc.tup.ManitasApp.models.service.ProviderServiceEntity;
import ps.utn.frc.tup.ManitasApp.models.service.ServiceGeneralEntity;
import ps.utn.frc.tup.ManitasApp.models.service.ServiceSubcategoryEntity;
import ps.utn.frc.tup.ManitasApp.models.auth.User;
import ps.utn.frc.tup.ManitasApp.repositories.Services.ProviderServiceRepository;
import ps.utn.frc.tup.ManitasApp.repositories.Services.ServiceGeneralRepository;
import ps.utn.frc.tup.ManitasApp.repositories.Services.ServiceSubcategoryRepository;
import ps.utn.frc.tup.ManitasApp.repositories.User.UserRepository;
import ps.utn.frc.tup.ManitasApp.services.ServiciosPrestados.ServiceService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/services")
@RequiredArgsConstructor
public class ServiceController {
    private final ServiceService serviceService;
    private final ServiceGeneralRepository serviceGeneralRepository;
    private final ServiceSubcategoryRepository subcategoryRepository;
    private final UserRepository userRepository;
    private final ProviderServiceRepository providerServiceRepository;


    @GetMapping("/general")
    public ResponseEntity<List<ServiceGeneralEntity>> getAllGeneralServices() {
        return ResponseEntity.ok(serviceService.getAllGenerals());
    }

    @GetMapping("/general/{id}/subservices")
    public ResponseEntity<List<ServiceSubcategoryEntity>> getSubservices(@PathVariable Long id) {
        return ResponseEntity.ok(serviceService.getSubservices(id));
    }

    @PostMapping("/general")
    public ResponseEntity<ServiceGeneralEntity> createGeneralService(@RequestBody ServiceGeneralRequest request) {
        ServiceGeneralEntity general = ServiceGeneralEntity.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();
        ServiceGeneralEntity saved = serviceGeneralRepository.save(general);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PostMapping("/subservice")
    public ResponseEntity<ServiceSubcategoryEntity> createSubservice(@RequestBody SubserviceRequest request) {
        ServiceGeneralEntity general = serviceGeneralRepository.findById(request.getGeneralServiceId())
                .orElseThrow(() -> new RuntimeException("General service not found"));

        ServiceSubcategoryEntity sub = ServiceSubcategoryEntity.builder()
                .name(request.getName())
                .description(request.getDescription())
                .generalService(general)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(subcategoryRepository.save(sub));
    }

    @PostMapping("/provider")
    public ResponseEntity<ProviderServiceEntity> createProviderService(@RequestBody ProviderServiceRequest request) {
        ServiceSubcategoryEntity sub = subcategoryRepository.findById(request.getSubcategoryId())
                .orElseThrow(() -> new RuntimeException("Subservice not found"));
        User provider = userRepository.findById(Math.toIntExact(request.getProviderId()))
                .orElseThrow(() -> new RuntimeException("Provider not found"));

        ProviderServiceEntity entity = ProviderServiceEntity.builder()
                .subcategory(sub)
                .provider(provider)
                .description(request.getDescription())
                .price(request.getPrice())
                .active(request.getActive())
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(providerServiceRepository.save(entity));
    }
}
