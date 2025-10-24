package com.marketplace.repository;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<com.marketplace.entity.CartItem, Long> {
}
