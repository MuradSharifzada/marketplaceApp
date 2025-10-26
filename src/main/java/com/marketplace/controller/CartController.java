package com.marketplace.controller;

import com.marketplace.entity.CartItem;
import com.marketplace.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/add")
    public ResponseEntity<CartItem> addItem(
            @RequestParam Long customerId,
            @RequestParam Long productId,
            @RequestParam Integer count) {
        return ResponseEntity.ok(cartService.addItem(customerId, productId, count));
    }

    @DeleteMapping("/remove")
    public ResponseEntity<String> removeItem(
            @RequestParam Long customerId,
            @RequestParam Long productId) {
        cartService.removeItem(customerId, productId);
        return ResponseEntity.ok("Item removed from cart");
    }

    @GetMapping
    public ResponseEntity<List<CartItem>> getCartItems(@RequestParam Long customerId) {
        return ResponseEntity.ok(cartService.getCartItems(customerId));
    }

    @DeleteMapping("/clear")
    public ResponseEntity<String> clearCart(@RequestParam Long customerId) {
        cartService.clearCart(customerId);
        return ResponseEntity.ok("Cart cleared");
    }
}
