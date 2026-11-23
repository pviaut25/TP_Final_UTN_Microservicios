package ar.edu.utn.fintech.product.mapper;

import ar.edu.utn.fintech.product.dto.ProductRequestDTO;
import ar.edu.utn.fintech.product.dto.ProductResponseDTO;
import ar.edu.utn.fintech.product.entity.Product;

public interface ProductMapping {
    Product toEntity(ProductRequestDTO dto);
    ProductResponseDTO toResponse(Product product);
}
