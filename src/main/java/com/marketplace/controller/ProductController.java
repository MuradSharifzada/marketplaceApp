package com.marketplace.controller;

import com.marketplace.entity.Product;
import com.marketplace.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<Product> createProduct(
            @RequestParam Long merchantId,
            @RequestParam Long categoryId,
            @RequestParam String name,
            @RequestParam String details,
            @RequestParam BigDecimal price,
            @RequestParam Integer stockCount) {
        return ResponseEntity.ok(productService.createProduct(merchantId, categoryId, name, details, price, stockCount));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam String details,
            @RequestParam BigDecimal price,
            @RequestParam Integer stockCount) {
        return ResponseEntity.ok(productService.updateProduct(id, name, details, price, stockCount));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok("Product deleted successfully");
    }

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @GetMapping("/merchant/{merchantId}")
    public ResponseEntity<List<Product>> getProductsByMerchant(@PathVariable Long merchantId) {
        return ResponseEntity.ok(productService.getProductsByMerchant(merchantId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }
}
