package com.marketplace.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;

public record CreateProductRequest(
        @NotNull Long categoryId,
        @NotBlank String name,
        String details,
        @NotNull @Positive BigDecimal price,
        @NotNull @Min(0) Integer stockCount,
        List<String> photoUrls
) {}