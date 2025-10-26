package com.marketplace.service;

import com.marketplace.entity.Customer;
import com.marketplace.entity.Product;
import com.marketplace.entity.Wishlist;
import com.marketplace.repository.CustomerRepository;
import com.marketplace.repository.ProductRepository;
import com.marketplace.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    public Wishlist addToWishlist(Long customerId, Long productId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (wishlistRepository.findByCustomerIdAndProductId(customerId, productId).isPresent()) {
            throw new RuntimeException("Product already in wishlist");
        }

        Wishlist wishlist = new Wishlist();
        wishlist.setCustomer(customer);
        wishlist.setProduct(product);
        wishlist.setCreatedAt(LocalDateTime.now());
        return wishlistRepository.save(wishlist);
    }

    public void removeFromWishlist(Long customerId, Long productId) {
        wishlistRepository.findByCustomerIdAndProductId(customerId, productId)
                .ifPresent(wishlistRepository::delete);
    }

    public List<Wishlist> getWishlist(Long customerId) {
        return wishlistRepository.findByCustomerId(customerId);
    }

    @Scheduled(cron = "0 0 9 * * *")
    public void sendWishlistNotifications() {
        LocalDateTime threeDaysAgo = LocalDateTime.now().minusDays(3);
        List<Wishlist> oldWishlists = wishlistRepository.findOlderThan(threeDaysAgo);
        for (Wishlist wishlist : oldWishlists) {
            System.out.printf("Reminder: %s, your wishlist item '%s' is still waiting for you%n",
                    wishlist.getCustomer().getUser().getName(), wishlist.getProduct().getName());
        }
    }
}
