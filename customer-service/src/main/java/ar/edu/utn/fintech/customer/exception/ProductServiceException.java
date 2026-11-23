package ar.edu.utn.fintech.customer.exception;

public class ProductServiceException extends RuntimeException {
    public ProductServiceException(Long id, Throwable cause) { super("No se pudieron consultar los productos del cliente " + id, cause); }
}
