package ar.edu.utn.fintech.product.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "customer-service",
        configuration = CustomerFeignConfig.class
)
public interface CustomerClient {

    @GetMapping("/customers/{id}")
    CustomerReference findById(@PathVariable("id") Long id);

    @JsonIgnoreProperties(ignoreUnknown = true)
    record CustomerReference(Long id) {}
}