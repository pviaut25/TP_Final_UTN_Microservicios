package ar.edu.utn.fintech.customer.exception;

public class CustomerNotFoundException extends RuntimeException {
    public CustomerNotFoundException(Long id) { super("Cliente no encontrado con ID: " + id); }
}
