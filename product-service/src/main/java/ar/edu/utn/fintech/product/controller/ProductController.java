package ar.edu.utn.fintech.product.controller;

import ar.edu.utn.fintech.product.dto.*;
import ar.edu.utn.fintech.product.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import java.util.List;
@RestController
@RequestMapping("/products")
@Validated
public class ProductController {
    private final ProductService service;
    public ProductController(ProductService service) { this.service=service; }
    @PostMapping
    public ResponseEntity<ProductResponseDTO> create(@Valid @RequestBody ProductRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }
    @GetMapping("/customer/{customerId}")
    public List<ProductResponseDTO> findByCustomer(@PathVariable @Positive Long customerId) {
        return service.findByCustomer(customerId);
    }
}
