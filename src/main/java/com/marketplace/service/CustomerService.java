package com.marketplace.service;

import com.marketplace.entity.*;
import com.marketplace.enums.OrderStatus;
import com.marketplace.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;
    private final WishlistRepository wishlistRepository;

    public CartItem addToCart(Long customerId, Long productId, int count) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (count > product.getStockCount()) {
            throw new RuntimeException("Not enough stock available");
        }

        CartItem cartItem = cartItemRepository
                .findByCustomerIdAndProductId(customerId, productId)
                .orElse(new CartItem());

        cartItem.setCustomer(customer);
        cartItem.setProduct(product);
        cartItem.setCount(cartItem.getCount() != null ? cartItem.getCount() + count : count);

        return cartItemRepository.save(cartItem);
    }

    public void removeFromCart(Long customerId, Long productId) {
        cartItemRepository.deleteByCustomerIdAndProductId(customerId, productId);
    }

    public List<CartItem> getCartItems(Long customerId) {
        return cartItemRepository.findByCustomerId(customerId);
    }

    public List<Order> placeOrder(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        List<CartItem> cartItems = cartItemRepository.findByCustomerId(customerId);
        if (cartItems.isEmpty()) throw new RuntimeException("Cart is empty");

        List<Order> orders = new ArrayList<>();
        for (CartItem item : cartItems) {
            Product product = item.getProduct();
            if (item.getCount() > product.getStockCount()) {
                throw new RuntimeException("Not enough stock for product: " + product.getName());
            }

            product.setStockCount(product.getStockCount() - item.getCount());
            productRepository.save(product);

            BigDecimal total = product.getPrice().multiply(BigDecimal.valueOf(item.getCount()));

            Order order = new Order();
            order.setCustomer(customer);
            order.setProduct(product);
            order.setCount(item.getCount());
            order.setTotalAmount(total);
            order.setStatus(OrderStatus.CREATED);
            orders.add(orderRepository.save(order));
        }

        cartItemRepository.deleteAll(cartItems);

        return orders;
    }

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
        return wishlistRepository.save(wishlist);
    }

    public void removeFromWishlist(Long customerId, Long productId) {
        wishlistRepository.findByCustomerIdAndProductId(customerId, productId)
                .ifPresent(wishlistRepository::delete);
    }

    public List<Wishlist> getWishlist(Long customerId) {
        return wishlistRepository.findByCustomerId(customerId);
    }
}

