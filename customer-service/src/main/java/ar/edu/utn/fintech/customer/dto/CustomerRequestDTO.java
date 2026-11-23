package ar.edu.utn.fintech.customer.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CustomerRequestDTO(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 40) String document,
        @NotBlank @Email @Size(max = 150) String email,
        @NotNull @DecimalMin("0.00") @Digits(integer = 17, fraction = 2) BigDecimal balance
) {}
