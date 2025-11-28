package com.marketplace.dto.request;


import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record RegisterRequest(
        @NotBlank String name,
        @NotBlank String surname,
        @NotBlank String password,
        String companyName,
        BigDecimal initialBalance,
        String role
) {}
