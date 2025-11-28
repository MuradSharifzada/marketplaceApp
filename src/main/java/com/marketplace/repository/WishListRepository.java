package com.marketplace.repository;

import com.marketplace.entity.WishList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WishListRepository extends JpaRepository<WishList, Long> {
    List<WishList> findByCustomerId(Long customerId);
    boolean existsByCustomerIdAndProductId(Long customerId, Long productId);
}