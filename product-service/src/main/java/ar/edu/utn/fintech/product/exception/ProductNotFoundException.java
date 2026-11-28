package ar.edu.utn.fintech.product.exception;
public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(Long id) { super("Producto inexistente: " + id); }
}
