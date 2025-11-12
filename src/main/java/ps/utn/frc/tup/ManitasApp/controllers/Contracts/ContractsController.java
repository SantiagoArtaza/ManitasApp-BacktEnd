package ps.utn.frc.tup.ManitasApp.controllers.contracts;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ps.utn.frc.tup.ManitasApp.dtos.contracts.AvailableSlotResponse;
import ps.utn.frc.tup.ManitasApp.dtos.contracts.ContractResponse;
import ps.utn.frc.tup.ManitasApp.dtos.contracts.CreateContractRequest;
import ps.utn.frc.tup.ManitasApp.services.contracts.ContractService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/contracts")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class ContractsController {

    private final ContractService contractService;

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

    @PatchMapping("/{contractId}/cancel")
    public ResponseEntity<ContractResponse> cancel(@PathVariable Long contractId,
                                                   @RequestBody CancelContractRequest body) {
        return ResponseEntity.ok(contractService.cancelContract(contractId, body.getReason(), body.getCanceledById()));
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

    public static class CancelContractRequest {
        private String reason;
        private Integer canceledById;

        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
        public Integer getCanceledById() { return canceledById; }
        public void setCanceledById(Integer canceledById) { this.canceledById = canceledById; }
    }
}
