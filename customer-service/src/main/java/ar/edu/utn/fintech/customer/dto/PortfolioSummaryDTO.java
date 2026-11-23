package ar.edu.utn.fintech.customer.dto;

import java.math.BigDecimal;
import java.util.Map;

/** Resumen calculado en tiempo real a partir de product-service. */
public record PortfolioSummaryDTO(Long customerId, int productCount,
                                  BigDecimal totalAmount, Map<String, BigDecimal> totalsByType) { }
