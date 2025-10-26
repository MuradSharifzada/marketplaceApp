package com.marketplace.controller;

import com.marketplace.entity.Wishlist;
import com.marketplace.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    @PostMapping("/add")
    public ResponseEntity<Wishlist> addToWishlist(
            @RequestParam Long customerId,
            @RequestParam Long productId) {
        return ResponseEntity.ok(wishlistService.addToWishlist(customerId, productId));
    }

    @DeleteMapping("/remove")
    public ResponseEntity<String> removeFromWishlist(
            @RequestParam Long customerId,
            @RequestParam Long productId) {
        wishlistService.removeFromWishlist(customerId, productId);
        return ResponseEntity.ok("Item removed from wishlist");
    }

    @GetMapping
    public ResponseEntity<List<Wishlist>> getWishlist(@RequestParam Long customerId) {
        return ResponseEntity.ok(wishlistService.getWishlist(customerId));
    }
}
