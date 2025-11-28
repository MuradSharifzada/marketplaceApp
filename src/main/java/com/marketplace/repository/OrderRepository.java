package com.marketplace.repository;

import com.marketplace.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    // Find orders containing products belonging to a specific merchant
    @Query("SELECT o FROM Order o WHERE o.product.merchant.id = :merchantId")
    List<Order> findByMerchantId(Long merchantId);
}