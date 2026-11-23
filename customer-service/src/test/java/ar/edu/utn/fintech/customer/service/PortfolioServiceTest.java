package ar.edu.utn.fintech.customer.service;

import ar.edu.utn.fintech.customer.dto.ProductDTO;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PortfolioServiceTest {
    @Test
    void aggregatesProductsByTypeWithoutFloatingPointRounding() {
        CustomerService customers = mock(CustomerService.class);
        when(customers.findProducts(7L)).thenReturn(List.of(
                new ProductDTO(1L, 7L, "Cuenta", "CUENTA", new BigDecimal("100.10")),
                new ProductDTO(2L, 7L, "Cuenta 2", "CUENTA", new BigDecimal("20.20")),
                new ProductDTO(3L, 7L, "Inversion", "INVERSION", new BigDecimal("5.05"))));
        var result = new PortfolioService(customers, new ByProductTypeAggregation()).summarize(7L);
        assertEquals(3, result.productCount());
        assertEquals(0, new BigDecimal("125.35").compareTo(result.totalAmount()));
        assertEquals(0, new BigDecimal("120.30").compareTo(result.totalsByType().get("CUENTA")));
        verify(customers).findProducts(7L);
    }

    @Test
    void returnsZeroForEmptyPortfolio() {
        CustomerService customers = mock(CustomerService.class);
        when(customers.findProducts(8L)).thenReturn(List.of());
        var result = new PortfolioService(customers, new ByProductTypeAggregation()).summarize(8L);
        assertEquals(0, result.productCount());
        assertEquals(BigDecimal.ZERO, result.totalAmount());
        assertTrue(result.totalsByType().isEmpty());
    }
    @Test
    void acceptsAlternativeAggregationWithoutChangingOrchestrator() {
        CustomerProducts source = mock(CustomerProducts.class);
        when(source.findProducts(5L)).thenReturn(List.of());
        PortfolioAggregation alternative = (id, products) ->
                new ar.edu.utn.fintech.customer.dto.PortfolioSummaryDTO(
                        id, products.size(), BigDecimal.ZERO, java.util.Map.of());
        var summary = new PortfolioService(source, alternative).summarize(5L);
        assertEquals(5L, summary.customerId());
        verify(source).findProducts(5L);
    }

}
