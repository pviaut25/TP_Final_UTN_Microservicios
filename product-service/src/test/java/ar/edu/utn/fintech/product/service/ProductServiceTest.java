package ar.edu.utn.fintech.product.service;

import ar.edu.utn.fintech.product.dto.ProductRequestDTO;
import ar.edu.utn.fintech.product.entity.Product;
import ar.edu.utn.fintech.product.mapper.ProductMapper;
import ar.edu.utn.fintech.product.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProductServiceTest {
    private ProductRepository repository;
    private ProductService service;
    private CustomerValidator customerValidator;

    @BeforeEach
    void setUp() {
        repository = mock(ProductRepository.class);
        customerValidator = mock(CustomerValidator.class);
        service = new ProductService(repository, new ProductMapper(), customerValidator);
    }

    @Test
    void createsProduct() {
        when(repository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        var request = new ProductRequestDTO(1L, "Caja de ahorro", "CUENTA", BigDecimal.TEN);
        var result = service.create(request);
        verify(customerValidator).requireExistingCustomer(1L);
        assertEquals(1L, result.customerId());
        assertEquals("CUENTA", result.type());
    }

    @Test
    void doesNotSaveWhenCustomerValidationFails() {
        doThrow(new ar.edu.utn.fintech.product.exception.CustomerValidationException(
                org.springframework.http.HttpStatus.NOT_FOUND, "Cliente inexistente"))
                .when(customerValidator).requireExistingCustomer(999L);
        var request = new ProductRequestDTO(999L, "Caja", "CUENTA", BigDecimal.TEN);
        assertThrows(ar.edu.utn.fintech.product.exception.CustomerValidationException.class,
                () -> service.create(request));
        verify(repository, never()).save(any());
    }

    @Test
    void listsProductsByCustomer() {
        when(repository.findByCustomerId(1L)).thenReturn(List.of(
                new Product(1L, "Tarjeta", "TARJETA", BigDecimal.ZERO)));
        var result = service.findByCustomer(1L);
        assertEquals(1, result.size());
        assertEquals("Tarjeta", result.get(0).name());
    }

    @Test
    void returnsEmptyListWhenNoProductsExist() {
        when(repository.findByCustomerId(1L)).thenReturn(List.of());
        assertTrue(service.findByCustomer(1L).isEmpty());
    }
    @Test
    void updatesProductWithoutChangingOwner() {
        var product = new Product(1L, "Caja", "CUENTA", BigDecimal.TEN);
        when(repository.findById(1L)).thenReturn(java.util.Optional.of(product));
        when(repository.save(product)).thenReturn(product);
        var result = service.update(1L, new ar.edu.utn.fintech.product.dto.ProductUpdateDTO("Nueva", "AHORRO", BigDecimal.ONE));
        assertEquals(1L, result.customerId());
        assertEquals("Nueva", result.name());
    }
    @Test
    void patchesOnlyProvidedFields() {
        var product = new Product(1L, "Caja", "CUENTA", BigDecimal.TEN);
        when(repository.findById(1L)).thenReturn(java.util.Optional.of(product));
        when(repository.save(product)).thenReturn(product);
        var result = service.patch(1L, new ar.edu.utn.fintech.product.dto.ProductPatchDTO(null, null, BigDecimal.ZERO));
        assertEquals("Caja", result.name());
        assertEquals(BigDecimal.ZERO, result.amount());
    }
    @Test
    void rejectsMissingProduct() {
        when(repository.findById(999L)).thenReturn(java.util.Optional.empty());
        assertThrows(ar.edu.utn.fintech.product.exception.ProductNotFoundException.class,
            () -> service.patch(999L, new ar.edu.utn.fintech.product.dto.ProductPatchDTO("Nueva", null, null)));
        verify(repository, never()).save(any());
    }
}
