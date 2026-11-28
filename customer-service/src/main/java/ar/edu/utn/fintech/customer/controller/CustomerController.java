package ar.edu.utn.fintech.customer.controller;

import ar.edu.utn.fintech.customer.dto.*;
import ar.edu.utn.fintech.customer.service.CustomerService;
import ar.edu.utn.fintech.customer.service.PortfolioService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.constraints.Positive;
import org.springframework.http.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/customers")
@Validated
public class CustomerController {
    private final CustomerService service;
    private final PortfolioService portfolioService;

    public CustomerController(CustomerService service, PortfolioService portfolioService) {
        this.service = service;
        this.portfolioService = portfolioService;
    }
    @PostMapping
    public ResponseEntity<CustomerResponseDTO> create(@Valid @RequestBody CustomerRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<CustomerResponseDTO> findAll() {
        return service.findAll();
    }
    @PreAuthorize("@customerAccess.canRead(authentication, #id)")
    @GetMapping("/{id}")
    public CustomerResponseDTO findById(@PathVariable @Positive Long id) { return service.findById(id); }
    @PutMapping("/{id}")
    public CustomerResponseDTO update(@PathVariable @Positive Long id, @Valid @RequestBody CustomerRequestDTO request) {
        return service.update(id, request);
    }
    @PreAuthorize("@customerAccess.canRead(authentication, #id)")
    @GetMapping("/{id}/portfolio-summary")
    public PortfolioSummaryDTO portfolioSummary(@PathVariable @Positive Long id) {
        return portfolioService.summarize(id);
    }

    @PreAuthorize("@customerAccess.canRead(authentication, #id)")
    @GetMapping("/{id}/products")
    public List<ProductDTO> findProducts(@PathVariable @Positive Long id) { return service.findProducts(id); }
}
