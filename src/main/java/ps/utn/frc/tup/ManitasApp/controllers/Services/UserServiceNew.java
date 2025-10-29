package ps.utn.frc.tup.ManitasApp.controllers.Services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ps.utn.frc.tup.ManitasApp.dtos.User.response.UserDTO;
import ps.utn.frc.tup.ManitasApp.dtos.UserServices.ProviderAvailabilityDTO;
import ps.utn.frc.tup.ManitasApp.dtos.UserServices.ProviderService;
import ps.utn.frc.tup.ManitasApp.dtos.UserServices.UserServicesDTO;
import ps.utn.frc.tup.ManitasApp.models.auth.User;
import ps.utn.frc.tup.ManitasApp.models.service.Location;
import ps.utn.frc.tup.ManitasApp.models.service.ProviderAvailabilityEntity;
import ps.utn.frc.tup.ManitasApp.models.service.ProviderServiceEntity;
import ps.utn.frc.tup.ManitasApp.models.service.ServiceSubcategoryEntity;
import ps.utn.frc.tup.ManitasApp.repositories.Services.ServiceSubcategoryRepository;
import ps.utn.frc.tup.ManitasApp.repositories.User.UserRepository;
import ps.utn.frc.tup.ManitasApp.repositories.userService.Implement.UserServiceNewimpl;
import ps.utn.frc.tup.ManitasApp.repositories.userService.UserServiceRepository;

import java.util.ArrayList;
import java.util.List;



@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/UserServiceNew")
public class UserServiceNew {
    private final UserServiceRepository userServiceRepository;
    private final UserRepository userRepository;
    private final UserServiceNewimpl userServiceNewimpl;
    private final ServiceSubcategoryRepository serviceSubcategoryRepository;



    @GetMapping(value = "id/{id}")
    public ResponseEntity<ProviderServiceEntity> getServicebyId(@PathVariable Long id)
    {
        ProviderServiceEntity UserServicenew = userServiceRepository.getById(id);
        if (UserServicenew==null)
        {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(UserServicenew);
    }
    @GetMapping(value = "/getallUserService")
    public ResponseEntity<List<UserServicesDTO>> getalluserService()
    {
        List<UserServicesDTO> UserServicenew =userServiceNewimpl.getServicesUsers();
        if (UserServicenew==null)
        {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(UserServicenew);
    }

    @GetMapping(value = "getBySubcategory/{id}")
    public ResponseEntity<List<UserServicesDTO>> getBySubcategory(@PathVariable Long id)
    {
        List<UserServicesDTO> UserServicenew =userServiceNewimpl.getServicesUsersbySubcategory(id);
        if (UserServicenew==null)
        {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(UserServicenew);
    }
    @PutMapping()
    @Transactional
    public ResponseEntity<ProviderServiceEntity> upsertUserService(@RequestBody ProviderService request) {

        // 1) Resolver provider y subcategoría
        User provider = userRepository.findByUsername(request.getProvider())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Provider no encontrado"));
        ServiceSubcategoryEntity subcategory = serviceSubcategoryRepository
                .findById(request.getSubcategory())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subcategoría no encontrada"));

        // 2) ¿CREATE o UPDATE?
        boolean isCreate = (request.getId() == null);

        ProviderServiceEntity entity;
        if (isCreate) {
            // ---------- CREATE ----------
            // Location (se persiste por cascade)
            Location location = new Location();
            location.setLatitude(request.getLocation().getLatitude());
            location.setLongitude(request.getLocation().getLongitude());
            location.setRadio(request.getLocation().getRadio());

            entity = ProviderServiceEntity.builder()
                    .subcategory(subcategory)
                    .provider(provider)
                    .tarifa(request.getTarifa())
                    .price(request.getPrice())
                    .modalidad(request.getModalidad())
                    .location(location)
                    .description(request.getDescription())
                    .active(request.getActive())
                    .Title(request.getTitle())   // ← dejas Title como en tu entidad
                    .build();

            // Availabilities (solo válidas) + back-reference
            List<ProviderAvailabilityEntity> availabilityEntities = request.getAvailabilities().stream()
                    .filter(a -> Boolean.TRUE.equals(a.getAvailable()))
                    .peek(a -> {
                        if (a.getDayOfWeek() == null) {
                            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "dayOfWeek es obligatorio");
                        }
                    })
                    .map(a -> ProviderAvailabilityEntity.builder()
                            .dayOfWeek(a.getDayOfWeek())
                            .available(true)
                            .startTime(a.getStartTime())
                            .endTime(a.getEndTime())
                            .providerService(entity) // back-ref
                            .build())
                    .toList();
            entity.setAvailabilities(availabilityEntities);

        } else {
            // ---------- UPDATE ----------
            entity = userServiceRepository.findById(request.getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado"));

            // Campos simples
            entity.setProvider(provider);          // si NO querés permitir cambiar provider, quita esta línea
            entity.setSubcategory(subcategory);
            entity.setTarifa(request.getTarifa());
            entity.setPrice(request.getPrice());
            entity.setModalidad(request.getModalidad());
            entity.setDescription(request.getDescription());
            entity.setActive(request.getActive());
            entity.setTitle(request.getTitle());  // si mantienes "Title" con T mayúscula, usa setTitle como ya tienes

            // Location (mismo objeto por cascade; si no existe, crea)
            Location loc = entity.getLocation();
            if (loc == null) {
                loc = new Location();
                entity.setLocation(loc);
            }
            loc.setLatitude(request.getLocation().getLatitude());
            loc.setLongitude(request.getLocation().getLongitude());
            loc.setRadio(request.getLocation().getRadio());

            // Reconciliar disponibilidades: limpiar y cargar nuevas válidas
            entity.getAvailabilities().clear();
            List<ProviderAvailabilityEntity> availabilityEntities = request.getAvailabilities().stream()
                    .filter(a -> Boolean.TRUE.equals(a.getAvailable()))
                    .peek(a -> {
                        if (a.getDayOfWeek() == null) {
                            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "dayOfWeek es obligatorio");
                        }
                    })
                    .map(a -> ProviderAvailabilityEntity.builder()
                            .dayOfWeek(a.getDayOfWeek())
                            .available(true)
                            .startTime(a.getStartTime())
                            .endTime(a.getEndTime())
                            .providerService(entity) // back-ref
                            .build())
                    .toList();
            entity.getAvailabilities().addAll(availabilityEntities);
        }

        // 3) Persistir (por cascade se guardan location + availabilities)
        ProviderServiceEntity saved = userServiceRepository.save(entity);

        // 4) Respuesta con status adecuado
        return new ResponseEntity<>(saved, isCreate ? HttpStatus.CREATED : HttpStatus.OK);
    }


}
