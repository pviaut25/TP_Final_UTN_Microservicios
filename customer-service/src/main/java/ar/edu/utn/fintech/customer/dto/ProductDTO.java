package ar.edu.utn.fintech.customer.dto;

import java.math.BigDecimal;
public record ProductDTO(Long id, Long customerId, String name, String type, BigDecimal amount) {}
