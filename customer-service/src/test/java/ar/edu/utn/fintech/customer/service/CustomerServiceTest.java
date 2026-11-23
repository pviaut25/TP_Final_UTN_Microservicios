package ar.edu.utn.fintech.customer.service;

import ar.edu.utn.fintech.customer.client.ProductClient;
import ar.edu.utn.fintech.customer.dto.CustomerRequestDTO;
import ar.edu.utn.fintech.customer.dto.ProductDTO;
import ar.edu.utn.fintech.customer.entity.Customer;
import ar.edu.utn.fintech.customer.exception.CustomerConflictException;
import ar.edu.utn.fintech.customer.exception.CustomerNotFoundException;
import ar.edu.utn.fintech.customer.exception.ProductServiceException;
import ar.edu.utn.fintech.customer.mapper.CustomerMapper;
import ar.edu.utn.fintech.customer.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import feign.FeignException;
import feign.Request;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CustomerServiceTest {
    private CustomerRepository repository;
    private ProductClient productClient;
    private CustomerService service;

    @BeforeEach
    void setUp() {
        repository = mock(CustomerRepository.class);
        productClient = mock(ProductClient.class);
        service = new CustomerService(repository, new CustomerMapper(), productClient);
    }

    @Test
    void createsCustomer() {
        when(repository.saveAndFlush(any(Customer.class))).thenAnswer(inv -> inv.getArgument(0));
        var result = service.create(request());
        assertEquals("Ana", result.name());
        verify(repository).saveAndFlush(any(Customer.class));
    }

    @Test
    void rejectsDuplicateCustomer() {
        when(repository.saveAndFlush(any(Customer.class)))
                .thenThrow(new DataIntegrityViolationException("duplicado"));
        assertThrows(CustomerConflictException.class, () -> service.create(request()));
    }

    @Test
    void returnsNotFoundForUnknownCustomer() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(CustomerNotFoundException.class, () -> service.findById(99L));
    }

    @Test
    void getsProductsThroughFeignClient() {
        when(repository.findById(1L)).thenReturn(Optional.of(customer()));
        var product = new ProductDTO(10L, 1L, "Caja de ahorro", "CUENTA", BigDecimal.TEN);
        when(productClient.getProductsByCustomer(1L)).thenReturn(List.of(product));
        assertEquals(List.of(product), service.findProducts(1L));
    }

    @Test
    void handlesProductServiceFailure() {
        when(repository.findById(1L)).thenReturn(Optional.of(customer()));
        when(productClient.getProductsByCustomer(1L)).thenThrow(new FeignException.ServiceUnavailable("sin conexión", Request.create(Request.HttpMethod.GET, "/products/customer/1", Map.of(), null, null, null), null, Map.of()));
        assertThrows(ProductServiceException.class, () -> service.findProducts(1L));
    }

    private CustomerRequestDTO request() {
        return new CustomerRequestDTO("Ana", "30111222", "ana@example.com", BigDecimal.TEN);
    }

    private Customer customer() {
        return new Customer("Ana", "30111222", "ana@example.com", BigDecimal.TEN);
    }
}
