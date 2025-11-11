package ps.utn.frc.tup.ManitasApp.controllers.Contracts;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import ps.utn.frc.tup.ManitasApp.dtos.contracts.ContractResponse;
import ps.utn.frc.tup.ManitasApp.dtos.contracts.CreateContractRequest;
import ps.utn.frc.tup.ManitasApp.dtos.contracts.AvailableSlotResponse;
import ps.utn.frc.tup.ManitasApp.dtos.contracts.CancelContractRequest;
import ps.utn.frc.tup.ManitasApp.dtos.contracts.CompleteContractRequest;
import ps.utn.frc.tup.ManitasApp.services.contracts.ContractService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/contracts")
@RequiredArgsConstructor
public class ContractsController {

    private final ContractService contractService;

    @PostMapping
    public ResponseEntity<List<ContractResponse>> createContract(@RequestBody CreateContractRequest request) {
        return ResponseEntity.ok(contractService.createContracts(request));
    }

    @GetMapping("/all/{id}")
    public ResponseEntity<List<ContractResponse>> getAllContracts(@PathVariable("id") Long id) {
        return ResponseEntity.ok(contractService.getAllContractsByCustomer(id));
    }

    @GetMapping("/available")
    public ResponseEntity<List<AvailableSlotResponse>> getAvailableSlots(
            @RequestParam("serviceId") Long serviceId,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(contractService.getAvailableSlots(serviceId, date));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ContractResponse> cancelContract(
            @PathVariable("id") Long id,
            @RequestBody CancelContractRequest request
    ) {
        return ResponseEntity.ok(
                contractService.cancelContract(
                        id,
                        request != null ? request.getReason() : null,
                        request != null ? request.getCanceledById() : null
                )
        );
    }

    @PatchMapping("/archive/completed/{customerId}")
    public ResponseEntity<Void> archiveCompleted(@PathVariable Integer customerId) {
        contractService.archiveCompletedContracts(customerId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<ContractResponse> completeContract(
            @PathVariable("id") Long id,
            @RequestBody(required = false) CompleteContractRequest request
    ) {
        Integer completedById = request != null ? request.getCompletedById() : null;
        return ResponseEntity.ok(contractService.completeContract(id, completedById));
    }


}
