package ar.edu.utn.fintech.customer.service;

import ar.edu.utn.fintech.customer.dto.PortfolioSummaryDTO;
import ar.edu.utn.fintech.customer.dto.ProductDTO;
import java.util.List;

/** Estrategia extensible para calcular un resumen financiero. */
public interface PortfolioAggregation {
    PortfolioSummaryDTO aggregate(Long customerId, List<ProductDTO> products);
}
