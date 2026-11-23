package ar.edu.utn.fintech.customer.mapper;

import ar.edu.utn.fintech.customer.dto.CustomerRequestDTO;
import ar.edu.utn.fintech.customer.dto.CustomerResponseDTO;
import ar.edu.utn.fintech.customer.entity.Customer;

/** Contrato de transformación independiente de su implementación. */
public interface CustomerMapping {
    Customer toEntity(CustomerRequestDTO dto);
    CustomerResponseDTO toResponse(Customer customer);
    void updateEntity(Customer customer, CustomerRequestDTO dto);
}
