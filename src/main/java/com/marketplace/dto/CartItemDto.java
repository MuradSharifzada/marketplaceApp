package com.marketplace.dto;

import java.math.BigDecimal;

public record CartItemDto(Long id, String productName, Integer count, BigDecimal price) {}
