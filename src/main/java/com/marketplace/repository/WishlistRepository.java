package com.marketplace.repository;

import com.marketplace.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface WishlistRepository extends JpaRepository<Wishlist, Long> {
    List<Wishlist> findByCustomerId(Long customerId);

    Optional<Wishlist> findByCustomerIdAndProductId(Long customerId, Long productId);

    @Query("SELECT w FROM Wishlist w WHERE w.createdAt <= :date")
    List<Wishlist> findOlderThan(@Param("date") LocalDateTime date);

    @Modifying
    @Query("DELETE FROM Wishlist w WHERE w.customer.id = :customerId AND w.product.id = :productId")
    void deleteByCustomerIdAndProductId(@Param("customerId") Long customerId,
                                        @Param("productId") Long productId);
}
