package ar.edu.utn.fintech.customer.exception;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(CustomerNotFoundException.class)
    public ProblemDetail notFound(CustomerNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, ex.getMessage());
    }
    @ExceptionHandler(CustomerConflictException.class)
    public ProblemDetail conflict(CustomerConflictException ex) {
        return problem(HttpStatus.CONFLICT, ex.getMessage());
    }
    @ExceptionHandler(ProductServiceException.class)
    public ProblemDetail unavailable(ProductServiceException ex) {
        return problem(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
    }
    @ExceptionHandler({MethodArgumentNotValidException.class, ConstraintViolationException.class})
    public ProblemDetail validation(Exception ex) {
        return problem(HttpStatus.BAD_REQUEST, "Los datos enviados no son válidos");
    }
    private ProblemDetail problem(HttpStatus status, String message) {
        ProblemDetail detail=ProblemDetail.forStatusAndDetail(status, message);
        detail.setTitle(status.getReasonPhrase());
        return detail;
    }
}
