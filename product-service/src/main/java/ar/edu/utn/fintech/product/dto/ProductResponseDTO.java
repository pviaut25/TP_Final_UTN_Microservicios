package ar.edu.utn.fintech.product.dto;

import java.math.BigDecimal;
public record ProductResponseDTO(Long id, Long customerId, String name, String type, BigDecimal amount) {}
