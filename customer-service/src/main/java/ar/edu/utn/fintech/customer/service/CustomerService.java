package ar.edu.utn.fintech.customer.service;

import ar.edu.utn.fintech.customer.client.ProductClient;
import ar.edu.utn.fintech.customer.dto.CustomerRequestDTO;
import ar.edu.utn.fintech.customer.dto.CustomerResponseDTO;
import ar.edu.utn.fintech.customer.dto.ProductDTO;
import ar.edu.utn.fintech.customer.entity.Customer;
import ar.edu.utn.fintech.customer.exception.CustomerConflictException;
import ar.edu.utn.fintech.customer.exception.CustomerNotFoundException;
import ar.edu.utn.fintech.customer.exception.ProductServiceException;
import ar.edu.utn.fintech.customer.mapper.CustomerMapping;
import ar.edu.utn.fintech.customer.repository.CustomerRepository;
import org.springframework.dao.DataIntegrityViolationException;
import feign.FeignException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerService implements CustomerProducts {
    private final CustomerRepository repository;
    private final CustomerMapping mapper;
    private final ProductClient productClient;

    public CustomerService(CustomerRepository repository, CustomerMapping mapper, ProductClient productClient) {
        this.repository = repository;
        this.mapper = mapper;
        this.productClient = productClient;
    }

    @Transactional
    public CustomerResponseDTO create(CustomerRequestDTO request) {
        try {
            Customer saved = repository.saveAndFlush(mapper.toEntity(request));
            return mapper.toResponse(saved);
        } catch (DataIntegrityViolationException ex) {
            throw new CustomerConflictException("Ya existe un cliente con ese documento o correo", ex);
        }
    }

    @Transactional(readOnly = true)
    public CustomerResponseDTO findById(Long id) {
        return mapper.toResponse(getCustomer(id));
    }

    @Transactional(readOnly = true)
    public List<CustomerResponseDTO> findAll() {
        return repository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional
    public CustomerResponseDTO update(Long id, CustomerRequestDTO request) {
        Customer customer = getCustomer(id);
        mapper.updateEntity(customer, request);
        try {
            return mapper.toResponse(repository.saveAndFlush(customer));
        } catch (DataIntegrityViolationException ex) {
            throw new CustomerConflictException("Ya existe un cliente con ese documento o correo", ex);
        }
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> findProducts(Long id) {
        getCustomer(id);
        try {
            return productClient.getProductsByCustomer(id);
        } catch (FeignException ex) {
            throw new ProductServiceException(id, ex);
        }
    }

    private Customer getCustomer(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));
    }
}
