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

    @BeforeEach
    void setUp() {
        repository = mock(ProductRepository.class);
        service = new ProductService(repository, new ProductMapper());
    }

    @Test
    void createsProduct() {
        when(repository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        var request = new ProductRequestDTO(1L, "Caja de ahorro", "CUENTA", BigDecimal.TEN);
        var result = service.create(request);
        assertEquals(1L, result.customerId());
        assertEquals("CUENTA", result.type());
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
}
