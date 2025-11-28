package com.marketplace.controller;

import com.marketplace.dto.ProductDto;
import com.marketplace.dto.request.CreateProductRequest;
import com.marketplace.service.MerchantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/merchant")
@PreAuthorize("hasRole('MERCHANT')")
@RequiredArgsConstructor
public class MerchantController {
    private final MerchantService merchantService;

    @PostMapping("/products")
    public ResponseEntity<ProductDto> createProduct(@RequestBody CreateProductRequest req) {
        return ResponseEntity.ok(merchantService.createProduct(req));
    }

    @PutMapping("/products/{id}")
    public ResponseEntity<ProductDto> updateProduct(@PathVariable Long id, @RequestBody CreateProductRequest req) {
        return ResponseEntity.ok(merchantService.updateProduct(id, req));
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        merchantService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/orders")
    public ResponseEntity<?> getOrders() {
        return ResponseEntity.ok(merchantService.getOrders());
    }

    @PutMapping("/orders/{id}/accept")
    public ResponseEntity<Void> acceptOrder(@PathVariable Long id) {
        merchantService.acceptOrder(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/orders/{id}/reject")
    public ResponseEntity<Void> rejectOrder(@PathVariable Long id, @RequestParam String reason) {
        merchantService.rejectOrder(id, reason);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/orders/{id}/deliver")
    public ResponseEntity<Void> deliverOrder(@PathVariable Long id) {
        merchantService.deliverOrder(id);
        return ResponseEntity.ok().build();
    }
}
