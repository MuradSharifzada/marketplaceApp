package com.marketplace.dto;

import java.math.BigDecimal;

public record OrderDto(Long id, String productName, Integer count, BigDecimal totalAmount, String status) {}
