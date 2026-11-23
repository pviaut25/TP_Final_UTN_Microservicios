package ar.edu.utn.fintech.customer.service;

import ar.edu.utn.fintech.customer.dto.PortfolioSummaryDTO;
import ar.edu.utn.fintech.customer.dto.ProductDTO;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** Agrupa importes nominales por tipo; no representa patrimonio neto. */
@Component
public class ByProductTypeAggregation implements PortfolioAggregation {
    @Override
    public PortfolioSummaryDTO aggregate(Long customerId, List<ProductDTO> products) {
        Map<String, BigDecimal> byType = products.stream().collect(Collectors.groupingBy(
                ProductDTO::type, TreeMap::new,
                Collectors.reducing(BigDecimal.ZERO, ProductDTO::amount, BigDecimal::add)));
        BigDecimal total = byType.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return new PortfolioSummaryDTO(customerId, products.size(), total, Map.copyOf(byType));
    }
}
