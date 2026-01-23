package ps.utn.frc.tup.ManitasApp.controllers.contracts;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ps.utn.frc.tup.ManitasApp.dtos.contracts.AvailableSlotResponse;
import ps.utn.frc.tup.ManitasApp.dtos.contracts.ContractResponse;
import ps.utn.frc.tup.ManitasApp.dtos.contracts.CreateContractRequest;
import ps.utn.frc.tup.ManitasApp.models.auth.Role;
import ps.utn.frc.tup.ManitasApp.models.auth.User;
import ps.utn.frc.tup.ManitasApp.repositories.User.UserRepository;
import ps.utn.frc.tup.ManitasApp.services.contracts.ContractService;
import ps.utn.frc.tup.ManitasApp.dtos.MercadoPago.CreatePreferenceRequest;
import ps.utn.frc.tup.ManitasApp.services.MercadoPago.MercadoPagoService;
import com.mercadopago.resources.preference.Preference;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/contracts")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class ContractsController {

    private final ContractService contractService;
    private final MercadoPagoService mercadoPagoService;
    private final UserRepository userRepository;

    @PostMapping
    public ResponseEntity<List<ContractResponse>> create(@RequestBody CreateContractRequest request) {
        User current = requireCurrentUser();
        if (!isAdmin(current)) {
            request.setCustomerId(current.getId());
        } else if (request.getCustomerId() == null) {
            request.setCustomerId(current.getId());
        }
        List<ContractResponse> created = contractService.createContracts(request);
        return ResponseEntity.ok(created);
    }

    @GetMapping("/available")
    public ResponseEntity<List<AvailableSlotResponse>> getAvailable(
            @RequestParam Long serviceId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(contractService.getAvailableSlots(serviceId, date));
    }

    @GetMapping("/all/{customerId}")
    public ResponseEntity<List<ContractResponse>> getAllByCustomer(@PathVariable Long customerId) {
        User current = requireCurrentUser();
        assertSelfOrAdmin(current, customerId);
        return ResponseEntity.ok(contractService.getAllContractsByCustomer(customerId));
    }

    @GetMapping("/provider/{providerId}")
    public ResponseEntity<List<ContractResponse>> getAllByProvider(@PathVariable Integer providerId) {
        User current = requireCurrentUser();
        assertSelfOrAdmin(current, providerId.longValue());
        return ResponseEntity.ok(contractService.getAllContractsByProvider(providerId));
    }

    @PatchMapping("/{contractId}/cancel")
    public ResponseEntity<ContractResponse> cancel(@PathVariable Long contractId,
                                                   @RequestBody CancelContractRequest body) {
        User current = requireCurrentUser();
        assertCanAccessContract(current, contractId);
        return ResponseEntity.ok(contractService.cancelContract(contractId, body.getReason(), current.getId()));
    }

    @PatchMapping("/{contractId}/complete")
    public ResponseEntity<ContractResponse> complete(@PathVariable Long contractId,
                                                     @RequestParam(required = false) Integer completedById) {
        User current = requireCurrentUser();
        assertCanAccessContract(current, contractId);
        return ResponseEntity.ok(contractService.completeContract(contractId, current.getId()));
    }

    @PostMapping("/archive-completed/{customerId}")
    public ResponseEntity<Integer> archiveCompleted(@PathVariable Integer customerId) {
        User current = requireCurrentUser();
        assertSelfOrAdmin(current, customerId.longValue());
        return ResponseEntity.ok(contractService.archiveCompletedContracts(customerId));
    }

    @GetMapping("/{contractId}/status")
    public ResponseEntity<ContractStatusResponse> getStatus(@PathVariable Long contractId) {
        User current = requireCurrentUser();
        assertCanAccessContract(current, contractId);
        return contractService.getById(contractId)
                .map(c -> ResponseEntity.ok(new ContractStatusResponse(c.getId(), c.getStatus(), c.getPaymentReference())))
                .orElse(ResponseEntity.notFound().build());
    }

    public record ContractStatusResponse(Long id, String status, String paymentReference) {}

    @PatchMapping("/{contractId}/advance")
    public ResponseEntity<ContractResponse> advance(@PathVariable Long contractId) {
        User current = requireCurrentUser();
        assertCanAccessContract(current, contractId);
        return ResponseEntity.ok(contractService.advanceStatus(contractId));
    }

    @PostMapping("/{contractId}/payment-link")
    public ResponseEntity<PaymentLinkResponse> createPaymentLink(@PathVariable Long contractId) {
        User current = requireCurrentUser();
        assertCanAccessContract(current, contractId);
        var opt = contractService.getById(contractId);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        var c = opt.get();
        var ps = c.getProviderService();
        if (ps == null) return ResponseEntity.badRequest().build();

        CreatePreferenceRequest req = CreatePreferenceRequest.builder()
                .titulo(ps.getTitle() != null ? ps.getTitle() : "Servicio")
                .descripcion(ps.getDescription() != null ? ps.getDescription() : "")
                .monto(ps.getPrice())
                .providerServiceId(ps.getId())
                .referenciaExterna("CT-" + contractId)
                .build();
        Preference p = mercadoPagoService.crearPreferencia(req);
        return ResponseEntity.ok(new PaymentLinkResponse(p.getId(), p.getInitPoint(), p.getExternalReference()));
    }

    public record PaymentLinkResponse(String preferenceId, String initPoint, String externalReference) {}

    public static class CancelContractRequest {
        private String reason;
        private Integer canceledById;

        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
        public Integer getCanceledById() { return canceledById; }
        public void setCanceledById(Integer canceledById) { this.canceledById = canceledById; }
    }

    // Utilidad: completar automticamente contratos vencidos (CONFIRMADO cuyo horario ya pas3)
    @PostMapping("/auto-complete-overdue")
    public ResponseEntity<Integer> autoCompleteOverdue() {
        int updated = contractService.autoCompleteOverdue();
        return ResponseEntity.ok(updated);
    }

    private User requireCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No autenticado");
        }
        String username = auth.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));
    }

    private boolean isAdmin(User user) {
        return user.getRole() == Role.ADMIN;
    }

    private void assertSelfOrAdmin(User current, Long targetId) {
        if (isAdmin(current)) return;
        if (targetId == null || !targetId.equals(current.getId().longValue())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acceso denegado");
        }
    }

    private void assertCanAccessContract(User current, Long contractId) {
        if (isAdmin(current)) return;
        var contract = contractService.getById(contractId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contrato no encontrado"));
        Integer currentId = current.getId();
        Integer customerId = contract.getCustomer() != null ? contract.getCustomer().getId() : null;
        Integer providerId = contract.getProviderService() != null && contract.getProviderService().getProvider() != null
                ? contract.getProviderService().getProvider().getId()
                : null;
        if (!currentId.equals(customerId) && !currentId.equals(providerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acceso denegado");
        }
    }
}
