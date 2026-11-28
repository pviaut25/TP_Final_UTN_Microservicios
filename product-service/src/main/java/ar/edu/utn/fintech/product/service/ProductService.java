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
    private final CustomerValidator customerValidator;
    public ProductService(ProductRepository repository, ProductMapping mapper, CustomerValidator customerValidator) { this.repository=repository; this.mapper=mapper; this.customerValidator=customerValidator; }
    @Transactional
    public ProductResponseDTO create(ProductRequestDTO request) {
        customerValidator.requireExistingCustomer(request.customerId());
        return mapper.toResponse(repository.save(mapper.toEntity(request)));
    }
    @Transactional
    public ProductResponseDTO update(Long id, ProductUpdateDTO request) {
        var product = requireProduct(id);
        product.update(request.name(), request.type(), request.amount());
        return mapper.toResponse(repository.save(product));
    }
    @Transactional
    public ProductResponseDTO patch(Long id, ProductPatchDTO request) {
        var product = requireProduct(id);
        product.update(request.name() == null ? product.getName() : request.name(),
                request.type() == null ? product.getType() : request.type(),
                request.amount() == null ? product.getAmount() : request.amount());
        return mapper.toResponse(repository.save(product));
    }
    private ar.edu.utn.fintech.product.entity.Product requireProduct(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ar.edu.utn.fintech.product.exception.ProductNotFoundException(id));
    }
    @Transactional(readOnly=true)
    public List<ProductResponseDTO> findByCustomer(Long customerId) {
        return repository.findByCustomerId(customerId).stream().map(mapper::toResponse).toList();
    }
}
