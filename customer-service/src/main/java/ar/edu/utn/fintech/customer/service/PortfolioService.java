package ar.edu.utn.fintech.customer.service;

import ar.edu.utn.fintech.customer.dto.PortfolioSummaryDTO;
import org.springframework.stereotype.Service;

/** Orquesta la consulta y delega el cálculo en una estrategia sustituible. */
@Service
public class PortfolioService {
    private final CustomerProducts customerProducts;
    private final PortfolioAggregation aggregation;

    public PortfolioService(CustomerProducts customerProducts, PortfolioAggregation aggregation) {
        this.customerProducts = customerProducts;
        this.aggregation = aggregation;
    }

    public PortfolioSummaryDTO summarize(Long customerId) {
        return aggregation.aggregate(customerId, customerProducts.findProducts(customerId));
    }
}
