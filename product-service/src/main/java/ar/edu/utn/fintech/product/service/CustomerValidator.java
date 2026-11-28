package ar.edu.utn.fintech.product.service;

import ar.edu.utn.fintech.product.client.CustomerClient;
import ar.edu.utn.fintech.product.exception.CustomerValidationException;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class CustomerValidator {

    private static final Logger log =
            LoggerFactory.getLogger(CustomerValidator.class);

    private final CustomerClient client;

    public CustomerValidator(CustomerClient client) {
        this.client = client;
    }

    public void requireExistingCustomer(Long customerId) {
        try {
            var customer = client.findById(customerId);

            if (customer == null || !customerId.equals(customer.id())) {
                throw new CustomerValidationException(
                        HttpStatus.BAD_GATEWAY,
                        "Respuesta inválida de customer-service");
            }

        } catch (FeignException.NotFound ex) {
            throw new CustomerValidationException(
                    HttpStatus.NOT_FOUND,
                    "El cliente " + customerId + " no existe");

        } catch (FeignException.Unauthorized | FeignException.Forbidden ex) {
            throw new CustomerValidationException(
                    HttpStatus.BAD_GATEWAY,
                    "No se pudo autorizar la validación del cliente");

        } catch (FeignException ex) {

            log.error(
                    "Error Feign al validar cliente {}. Estado HTTP: {}",
                    customerId, ex.status(), ex);

            throw new CustomerValidationException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo validar el cliente en customer-service");
        }
    }
}