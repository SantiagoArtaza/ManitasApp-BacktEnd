package ps.utn.frc.tup.ManitasApp.controllers.roleChange;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ps.utn.frc.tup.ManitasApp.dtos.roleChange.RoleChangeRequestCreateDTO;
import ps.utn.frc.tup.ManitasApp.dtos.roleChange.RoleChangeRequestDTO;
import ps.utn.frc.tup.ManitasApp.models.roleChange.RequestStatus;
import ps.utn.frc.tup.ManitasApp.models.roleChange.RoleChangeRequestEntity;
import ps.utn.frc.tup.ManitasApp.services.RoleChange.RoleChangeRequestService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/role-requests")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class RoleChangeRequestController {
    private final RoleChangeRequestService service;

    @GetMapping
    public List<RoleChangeRequestDTO> getAll() {
        return service.getAll();
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<RoleChangeRequestDTO> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {

        String statusStr = (String) body.get("status");
        String rejectionReason = (String) body.getOrDefault("rejectionReason", null);

        RequestStatus status = RequestStatus.valueOf(statusStr.toUpperCase());
        RoleChangeRequestDTO updated = service.updateStatus(id, status, rejectionReason);

        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    public ResponseEntity<RoleChangeRequestDTO> create(
            @Valid @RequestBody RoleChangeRequestCreateDTO requestDto) {

        RoleChangeRequestDTO created = service.createRequest(requestDto.getUserId(), requestDto.getMotivation());
        return ResponseEntity.ok(created);
    }


}
