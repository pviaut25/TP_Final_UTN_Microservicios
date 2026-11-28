package ar.edu.utn.fintech.product.service;

import ar.edu.utn.fintech.product.client.CustomerClient;
import ar.edu.utn.fintech.product.exception.CustomerValidationException;
import feign.FeignException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CustomerValidatorTest {
    private final CustomerClient client = mock(CustomerClient.class);
    private final CustomerValidator validator = new CustomerValidator(client);
    @Test void acceptsExistingCustomer() {
        when(client.findById(1L)).thenReturn(new CustomerClient.CustomerReference(1L));
        assertDoesNotThrow(() -> validator.requireExistingCustomer(1L));
    }
    @Test void rejectsMissingCustomer() {
        when(client.findById(2L)).thenThrow(mock(FeignException.NotFound.class));
        var ex = assertThrows(CustomerValidationException.class, () -> validator.requireExistingCustomer(2L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }
    @Test void rejectsUnexpectedCustomer() {
        when(client.findById(2L)).thenReturn(new CustomerClient.CustomerReference(3L));
        var ex = assertThrows(CustomerValidationException.class, () -> validator.requireExistingCustomer(2L));
        assertEquals(HttpStatus.BAD_GATEWAY, ex.getStatus());
    }
}
