package com.marketplace.service;

import com.marketplace.entity.CartItem;
import com.marketplace.entity.Customer;
import com.marketplace.entity.Product;
import com.marketplace.repository.CartItemRepository;
import com.marketplace.repository.CustomerRepository;
import com.marketplace.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    public CartItem addItem(Long customerId, Long productId, Integer count) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        CartItem cartItem = cartItemRepository.findByCustomerIdAndProductId(customerId, productId)
                .orElse(new CartItem());

        cartItem.setCustomer(customer);
        cartItem.setProduct(product);
        cartItem.setCount(cartItem.getCount() != null ? cartItem.getCount() + count : count);

        return cartItemRepository.save(cartItem);
    }

    public void removeItem(Long customerId, Long productId) {
        cartItemRepository.findByCustomerIdAndProductId(customerId, productId)
                .ifPresent(cartItemRepository::delete);
    }

    public List<CartItem> getCartItems(Long customerId) {
        return cartItemRepository.findByCustomerId(customerId);
    }

    public void clearCart(Long customerId) {
        List<CartItem> items = cartItemRepository.findByCustomerId(customerId);
        cartItemRepository.deleteAll(items);
    }
}
