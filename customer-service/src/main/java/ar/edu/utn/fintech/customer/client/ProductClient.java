package ar.edu.utn.fintech.customer.client;

import ar.edu.utn.fintech.customer.dto.ProductDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@FeignClient(name="product-service")
public interface ProductClient {
    @GetMapping("/products/customer/{customerId}")
    List<ProductDTO> getProductsByCustomer(@PathVariable("customerId") Long customerId);
}
