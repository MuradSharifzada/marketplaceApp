package com.marketplace.service;

import com.marketplace.entity.Merchant;
import com.marketplace.entity.Order;
import com.marketplace.entity.Product;
import com.marketplace.enums.OrderStatus;
import com.marketplace.repository.MerchantRepository;
import com.marketplace.repository.OrderRepository;
import com.marketplace.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MerchantService {

    private final MerchantRepository merchantRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public Product addProduct(Long merchantId, Product product) {
        Merchant merchant = merchantRepository.findById(merchantId)
                .orElseThrow(() -> new RuntimeException("Merchant not found"));
        product.setMerchant(merchant);
        return productRepository.save(product);
    }

    public Product updateProduct(Long merchantId, Long productId, Product updated) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        if (!product.getMerchant().getId().equals(merchantId)) {
            throw new RuntimeException("Unauthorized");
        }
        product.setName(updated.getName());
        product.setDetails(updated.getDetails());
        product.setPrice(updated.getPrice());
        product.setStockCount(updated.getStockCount());
        product.setCategory(updated.getCategory());
        product.setPhotos(updated.getPhotos());
        return productRepository.save(product);
    }

    public void deleteProduct(Long merchantId, Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        if (!product.getMerchant().getId().equals(merchantId)) {
            throw new RuntimeException("Unauthorized");
        }
        productRepository.delete(product);
    }

    public List<Order> getOrders(Long merchantId) {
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

    public Order rejectOrder(Long orderId, Long merchantId, String reason) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        if (!order.getProduct().getMerchant().getId().equals(merchantId)) {
            throw new RuntimeException("Unauthorized");
        }
        order.setStatus(OrderStatus.REJECT_BY_MERCHANT);
        order.setRejectReason(reason);
        return orderRepository.save(order);
    }
}
