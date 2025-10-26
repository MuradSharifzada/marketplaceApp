package com.marketplace.controller;

import com.marketplace.entity.Order;
import com.marketplace.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/place")
    public ResponseEntity<Order> placeOrder(
            @RequestParam Long customerId,
            @RequestParam Long productId,
            @RequestParam Integer count) {
        return ResponseEntity.ok(orderService.placeOrder(customerId, productId, count));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Order>> getOrdersForCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(orderService.getOrdersForCustomer(customerId));
    }

    @GetMapping("/merchant/{merchantId}")
    public ResponseEntity<List<Order>> getOrdersForMerchant(@PathVariable Long merchantId) {
        return ResponseEntity.ok(orderService.getOrdersForMerchant(merchantId));
    }

    @PostMapping("/accept")
    public ResponseEntity<Order> acceptOrder(
            @RequestParam Long orderId,
            @RequestParam Long merchantId) {
        return ResponseEntity.ok(orderService.acceptOrder(orderId, merchantId));
    }

    @PostMapping("/deliver")
    public ResponseEntity<Order> deliverOrder(
            @RequestParam Long orderId,
            @RequestParam Long merchantId) {
        return ResponseEntity.ok(orderService.deliverOrder(orderId, merchantId));
    }

    @PostMapping("/reject/merchant")
    public ResponseEntity<Order> rejectByMerchant(
            @RequestParam Long orderId,
            @RequestParam Long merchantId,
            @RequestParam String reason) {
        return ResponseEntity.ok(orderService.rejectByMerchant(orderId, merchantId, reason));
    }

    @PostMapping("/reject/customer")
    public ResponseEntity<Order> rejectByCustomer(
            @RequestParam Long orderId,
            @RequestParam String reason) {
        return ResponseEntity.ok(orderService.rejectByCustomer(orderId, reason));
    }
}
