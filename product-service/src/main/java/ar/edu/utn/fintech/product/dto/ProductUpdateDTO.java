package ar.edu.utn.fintech.product.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record ProductUpdateDTO(@NotBlank @Size(max=80) String name,
    @NotBlank @Size(max=30) String type,
    @NotNull @DecimalMin("0.00") @Digits(integer=17, fraction=2) BigDecimal amount) {}
