package ar.edu.utn.fintech.customer.mapper;

import ar.edu.utn.fintech.customer.dto.*;
import ar.edu.utn.fintech.customer.entity.Customer;
import org.springframework.stereotype.Component;
@Component
public class CustomerMapper implements CustomerMapping {
    public Customer toEntity(CustomerRequestDTO dto) {
        return new Customer(dto.name(), dto.document(), dto.email(), dto.balance());
    }
    public CustomerResponseDTO toResponse(Customer customer) {
        return new CustomerResponseDTO(customer.getId(), customer.getName(), customer.getDocument(), customer.getEmail(), customer.getBalance());
    }
    public void updateEntity(Customer customer, CustomerRequestDTO dto) {
        customer.update(dto.name(), dto.document(), dto.email(), dto.balance());
    }
}
