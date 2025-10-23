package ps.utn.frc.tup.ManitasApp.services.RoleChange;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import ps.utn.frc.tup.ManitasApp.dtos.User.response.UserDTO;
import ps.utn.frc.tup.ManitasApp.dtos.roleChange.RoleChangeRequestDTO;
import ps.utn.frc.tup.ManitasApp.models.auth.Role;
import ps.utn.frc.tup.ManitasApp.models.auth.User;
import ps.utn.frc.tup.ManitasApp.models.roleChange.RequestStatus;
import ps.utn.frc.tup.ManitasApp.models.roleChange.RoleChangeRequestEntity;
import ps.utn.frc.tup.ManitasApp.repositories.User.UserRepository;
import ps.utn.frc.tup.ManitasApp.repositories.roleChange.RoleChangeRequestRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleChangeRequestService {
    private final RoleChangeRequestRepository repository;
    private final UserRepository userRepository;

    public List<RoleChangeRequestDTO> getAll() {
        return repository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    public RoleChangeRequestDTO updateStatus(Long id, RequestStatus status, String rejectionReason) {
        RoleChangeRequestEntity request = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Solicitud no encontrada"));

        request.setRequestStatus(status);

        if (status == RequestStatus.APPROVED) {
            User user = userRepository.findById(request.getUser().getId())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            user.setRole(Role.PRESTADOR);
            userRepository.save(user);
        }

        if (status == RequestStatus.REJECTED) {
            request.setRejectionReason(rejectionReason);
        }

        RoleChangeRequestEntity updated = repository.save(request);
        return convertToDTO(updated);
    }

    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Solicitud no encontrada");
        }
        repository.deleteById(id);
    }

    public RoleChangeRequestDTO createRequest(Long userId, String motivation) {
        Optional<User> userOpt = userRepository.findById(Math.toIntExact(userId));
        User user = userOpt.orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        RoleChangeRequestEntity request = RoleChangeRequestEntity.builder()
                .user(user)
                .requestDate(LocalDateTime.now())
                .requestStatus(RequestStatus.PENDING)
                .motivation(motivation)
                .build();

        RoleChangeRequestEntity saved = repository.save(request);
        return convertToDTO(saved);
    }

    // Mapper interno Entity -> DTO
    public RoleChangeRequestDTO convertToDTO(RoleChangeRequestEntity entity) {
        if (entity == null) return null;

        return RoleChangeRequestDTO.builder()
                .id(entity.getId())
                .userId(Long.valueOf(entity.getUser() != null ? entity.getUser().getId() : null))
                .userFirstname(entity.getUser() != null ? entity.getUser().getFirstname() : null)
                .userLastname(entity.getUser() != null ? entity.getUser().getLastname() : null)
                .userEmail(entity.getUser() != null ? entity.getUser().getEmail() : null)
                .userPhoto(entity.getUser() != null ? entity.getUser().getPhoto() : null)
                .motivation(entity.getMotivation())
                .rejectionReason(entity.getRejectionReason())
                .requestStatus(entity.getRequestStatus())
                .requestDate(entity.getRequestDate() != null ? LocalDateTime.parse(entity.getRequestDate().toString()) : null)
                .build();
    }
}
