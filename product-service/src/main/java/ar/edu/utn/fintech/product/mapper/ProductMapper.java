package ar.edu.utn.fintech.product.mapper;

import ar.edu.utn.fintech.product.dto.*;
import ar.edu.utn.fintech.product.entity.Product;
import org.springframework.stereotype.Component;
@Component
public class ProductMapper implements ProductMapping {
    public Product toEntity(ProductRequestDTO dto) {
        return new Product(dto.customerId(), dto.name(), dto.type(), dto.amount());
    }
    public ProductResponseDTO toResponse(Product product) {
        return new ProductResponseDTO(product.getId(), product.getCustomerId(), product.getName(), product.getType(), product.getAmount());
    }
}
