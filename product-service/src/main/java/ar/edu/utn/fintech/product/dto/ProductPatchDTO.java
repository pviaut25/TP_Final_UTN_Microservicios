package ar.edu.utn.fintech.product.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record ProductPatchDTO(@Size(max=80) @Pattern(regexp="(?s).*\\S.*") String name,
    @Size(max=30) @Pattern(regexp="(?s).*\\S.*") String type,
    @DecimalMin("0.00") @Digits(integer=17, fraction=2) BigDecimal amount) {}
