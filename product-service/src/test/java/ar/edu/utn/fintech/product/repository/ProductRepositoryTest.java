package ar.edu.utn.fintech.product.repository;

import ar.edu.utn.fintech.product.entity.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {"spring.cloud.config.enabled=false", "eureka.client.enabled=false", "app.jwt.secret=clave-exclusiva-para-pruebas-unitarias-2026-no-usar-en-produccion"})
@Transactional
class ProductRepositoryTest {
    @Autowired ProductRepository repository;

    @Test
    void findsProductsByCustomerId() {
        repository.saveAndFlush(new Product(77L, "Caja de ahorro", "CUENTA", BigDecimal.TEN));
        assertEquals(1, repository.findByCustomerId(77L).size());
        assertTrue(repository.findByCustomerId(88L).isEmpty());
    }
}
