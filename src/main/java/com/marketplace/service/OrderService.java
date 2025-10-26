package com.marketplace.service;

import com.marketplace.entity.Customer;
import com.marketplace.entity.Order;
import com.marketplace.entity.Product;
import com.marketplace.enums.OrderStatus;
import com.marketplace.repository.CustomerRepository;
import com.marketplace.repository.OrderRepository;
import com.marketplace.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;


@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    public Order placeOrder(Long customerId, Long productId, Integer count) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (count > product.getStockCount()) {
            throw new RuntimeException("Not enough stock");
        }

        product.setStockCount(product.getStockCount() - count);
        productRepository.save(product);

        Order order = new Order();
        order.setCustomer(customer);
        order.setProduct(product);
        order.setCount(count);
        order.setTotalAmount(product.getPrice().multiply(BigDecimal.valueOf(count)));
        order.setStatus(OrderStatus.CREATED);
        return orderRepository.save(order);
    }

    public List<Order> getOrdersForCustomer(Long customerId) {
        return orderRepository.findByCustomerId(customerId);
    }

    public List<Order> getOrdersForMerchant(Long merchantId) {
        return orderRepository.findByProductMerchantId(merchantId);
    }

    public Order acceptOrder(Long orderId, Long merchantId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        if (!order.getProduct().getMerchant().getId().equals(merchantId)) {
            throw new RuntimeException("Unauthorized");
        }
        order.setStatus(OrderStatus.ACCEPTED);
        return orderRepository.save(order);
    }

    public Order deliverOrder(Long orderId, Long merchantId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        if (!order.getProduct().getMerchant().getId().equals(merchantId)) {
            throw new RuntimeException("Unauthorized");
        }
        order.setStatus(OrderStatus.DELIVERED);
        return orderRepository.save(order);
    }

    public Order rejectByMerchant(Long orderId, Long merchantId, String reason) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        if (!order.getProduct().getMerchant().getId().equals(merchantId)) {
            throw new RuntimeException("Unauthorized");
        }
        order.setStatus(OrderStatus.REJECT_BY_MERCHANT);
        order.setRejectReason(reason);
        return orderRepository.save(order);
    }

    public Order rejectByCustomer(Long orderId, String reason) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(OrderStatus.REJECT_BY_CUSTOMER);
        order.setRejectReason(reason);
        return orderRepository.save(order);
    }
}
