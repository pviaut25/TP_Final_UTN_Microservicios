package ar.edu.utn.fintech.product.service;

import ar.edu.utn.fintech.product.dto.*;
import ar.edu.utn.fintech.product.mapper.ProductMapping;
import ar.edu.utn.fintech.product.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
public class ProductService {
    private final ProductRepository repository;
    private final ProductMapping mapper;
    public ProductService(ProductRepository repository, ProductMapping mapper) { this.repository=repository; this.mapper=mapper; }
    @Transactional
    public ProductResponseDTO create(ProductRequestDTO request) { return mapper.toResponse(repository.save(mapper.toEntity(request))); }
    @Transactional(readOnly=true)
    public List<ProductResponseDTO> findByCustomer(Long customerId) {
        return repository.findByCustomerId(customerId).stream().map(mapper::toResponse).toList();
    }
}
