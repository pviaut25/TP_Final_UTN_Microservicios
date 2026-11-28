
package ar.edu.utn.fintech.product.controller;

import ar.edu.utn.fintech.product.dto.*;
import ar.edu.utn.fintech.product.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
@Validated
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductResponseDTO> create(
            @Valid @RequestBody ProductRequestDTO request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponseDTO update(@PathVariable("id") @Positive Long id,
            @Valid @RequestBody ProductUpdateDTO request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponseDTO patch(@PathVariable("id") @Positive Long id,
            @Valid @RequestBody ProductPatchDTO request) {
        return service.patch(id, request);
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("@productAccess.canRead(authentication, #customerId)")
    public List<ProductResponseDTO> findByCustomer(
            @PathVariable("customerId") @Positive Long customerId) {

        return service.findByCustomer(customerId);
    }
}
