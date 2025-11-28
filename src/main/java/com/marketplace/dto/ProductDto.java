package com.marketplace.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProductDto(
        Long id,
        Long categoryId,
        String name,
        String details,
        BigDecimal price,
        Integer stockCount,
        List<String> photoUrls
) {}