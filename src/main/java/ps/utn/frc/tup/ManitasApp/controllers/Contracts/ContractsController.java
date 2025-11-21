package ps.utn.frc.tup.ManitasApp.controllers.contracts;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ps.utn.frc.tup.ManitasApp.dtos.contracts.AvailableSlotResponse;
import ps.utn.frc.tup.ManitasApp.dtos.contracts.ContractResponse;
import ps.utn.frc.tup.ManitasApp.dtos.contracts.CreateContractRequest;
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

    @PostMapping
    public ResponseEntity<List<ContractResponse>> create(@RequestBody CreateContractRequest request) {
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
        return ResponseEntity.ok(contractService.getAllContractsByCustomer(customerId));
    }

    @GetMapping("/provider/{providerId}")
    public ResponseEntity<List<ContractResponse>> getAllByProvider(@PathVariable Integer providerId) {
        return ResponseEntity.ok(contractService.getAllContractsByProvider(providerId));
    }

    @PatchMapping("/{contractId}/cancel")
    public ResponseEntity<ContractResponse> cancel(@PathVariable Long contractId,
                                                   @RequestBody CancelContractRequest body) {
        return ResponseEntity.ok(contractService.cancelContract(contractId, body.getReason(), body.getCanceledById()));
    }

    @PatchMapping("/{contractId}/complete")
    public ResponseEntity<ContractResponse> complete(@PathVariable Long contractId,
                                                     @RequestParam(required = false) Integer completedById) {
        return ResponseEntity.ok(contractService.completeContract(contractId, completedById));
    }

    @PostMapping("/archive-completed/{customerId}")
    public ResponseEntity<Integer> archiveCompleted(@PathVariable Integer customerId) {
        return ResponseEntity.ok(contractService.archiveCompletedContracts(customerId));
    }

    @GetMapping("/{contractId}/status")
    public ResponseEntity<ContractStatusResponse> getStatus(@PathVariable Long contractId) {
        return contractService.getById(contractId)
                .map(c -> ResponseEntity.ok(new ContractStatusResponse(c.getId(), c.getStatus(), c.getPaymentReference())))
                .orElse(ResponseEntity.notFound().build());
    }

    public record ContractStatusResponse(Long id, String status, String paymentReference) {}

    @PatchMapping("/{contractId}/advance")
    public ResponseEntity<ContractResponse> advance(@PathVariable Long contractId) {
        return ResponseEntity.ok(contractService.advanceStatus(contractId));
    }

    @PostMapping("/{contractId}/payment-link")
    public ResponseEntity<PaymentLinkResponse> createPaymentLink(@PathVariable Long contractId) {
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
}
