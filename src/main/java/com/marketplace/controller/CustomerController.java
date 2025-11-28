package com.marketplace.controller;

import com.marketplace.dto.request.AddCartItemRequest;
import com.marketplace.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
public class CustomerController {
    private final CustomerService customerService;

    @GetMapping("/products")
    public ResponseEntity<?> getProducts() {
        return ResponseEntity.ok(customerService.getAllProducts());
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<?> getProduct(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getProduct(id));
    }

    @PostMapping("/cart/items")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Void> addToCart(@RequestBody AddCartItemRequest req) {
        customerService.addToCart(req);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/cart/items/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Void> removeFromCart(@PathVariable Long id) {
        customerService.removeFromCart(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/cart/checkout")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Void> checkout() {
        customerService.checkout();
        return ResponseEntity.ok().build();
    }

    @GetMapping("/wishlist")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> getWishlist() {
        return ResponseEntity.ok(customerService.getWishlist());
    }

    @PostMapping("/wishlist/{productId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Void> addToWishlist(@PathVariable Long productId) {
        customerService.addToWishlist(productId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/wishlist/{productId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Void> removeFromWishlist(@PathVariable Long productId) {
        customerService.removeFromWishlist(productId);
        return ResponseEntity.ok().build();
    }
}