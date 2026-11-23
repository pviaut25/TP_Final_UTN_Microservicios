package ar.edu.utn.fintech.customer.repository;

import ar.edu.utn.fintech.customer.entity.Customer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {"spring.cloud.config.enabled=false", "eureka.client.enabled=false"})
@Transactional
class CustomerRepositoryTest {
    @Autowired CustomerRepository repository;

    @Test
    void savesAndFindsCustomer() {
        Customer saved = repository.saveAndFlush(new Customer("Ana", "30111222", "ana@utn.test", BigDecimal.TEN));
        assertEquals("30111222", repository.findById(saved.getId()).orElseThrow().getDocument());
    }
}
