package ar.edu.utn.fintech.customer.service;

import ar.edu.utn.fintech.customer.dto.ProductDTO;
import java.util.List;

/** Puerto de lectura de productos, sin acoplar la cartera a Feign o JPA. */
public interface CustomerProducts {
    List<ProductDTO> findProducts(Long customerId);
}
