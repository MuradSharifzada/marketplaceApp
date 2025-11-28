package com.marketplace.enums;

import lombok.Getter;

@Getter
public enum OrderStatus { CREATED, ACCEPTED, DELIVERED, REJECT_BY_CUSTOMER, REJECT_BY_MERCHANT }
