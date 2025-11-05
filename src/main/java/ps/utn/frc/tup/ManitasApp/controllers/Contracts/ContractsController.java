package ps.utn.frc.tup.ManitasApp.controllers.Contracts;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ps.utn.frc.tup.ManitasApp.dtos.contracts.ContractResponse;
import ps.utn.frc.tup.ManitasApp.dtos.contracts.CreateContractRequest;
import ps.utn.frc.tup.ManitasApp.services.contracts.ContractService;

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
}

