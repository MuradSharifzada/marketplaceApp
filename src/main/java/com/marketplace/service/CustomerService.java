package com.marketplace.service;

import com.marketplace.dto.ProductDto;
import com.marketplace.dto.WishlistDto;
import com.marketplace.dto.request.AddCartItemRequest;
import com.marketplace.entity.*;
import com.marketplace.enums.OrderStatus;
import com.marketplace.exception.BadRequestException;
import com.marketplace.exception.ForbiddenException;
import com.marketplace.exception.NotFoundException;
import com.marketplace.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerService {
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;
    private final WishListRepository wishListRepository;
    private final AuthService authService;

    private Customer getCurrentCustomer() {
        log.info("Fetching current customer");
        return customerRepository.findByUser(authService.getCurrentUser())
                .orElseThrow(() -> {
                    log.warn("Not a customer");
                    return new ForbiddenException("Not a customer");
                });
    }

    public List<ProductDto> getAllProducts() {
        log.info("Fetching all products");
        return productRepository.findAll().stream().map(this::mapToDto).toList();
    }

    public ProductDto getProduct(Long id) {
        log.info("Fetching product with id {}", id);
        return productRepository.findById(id).map(this::mapToDto)
                .orElseThrow(() -> {
                    log.warn("Product not found: {}", id);
                    return new NotFoundException("Product not found");
                });
    }

    public void addToCart(AddCartItemRequest req) {
        log.info("Add to cart request: product={}, count={}", req.productId(), req.count());
        Customer customer = getCurrentCustomer();
        Cart cart = cartRepository.findByUserId(customer.getUser().getId()).orElseThrow();
        Product product = productRepository.findById(req.productId())
                .orElseThrow(() -> {
                    log.warn("Product not found: {}", req.productId());
                    return new NotFoundException("Product not found");
                });

        if (product.getStockCount() < req.count()) {
            log.warn("Stock insufficient for product {}", req.productId());
            throw new BadRequestException("Insufficient stock");
        }

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(req.productId()))
                .findFirst()
                .orElse(CartItem.builder().cart(cart).product(product).count(0).build());

        item.setCount(item.getCount() + req.count());
        cartItemRepository.save(item);
        log.info("Item added to cart: {}", item.getId());
    }

    @Transactional
    public void removeFromCart(Long cartItemId) {
        log.info("Remove from cart request: item={}", cartItemId);
        Customer customer = getCurrentCustomer();
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> {
                    log.warn("Item not found {}", cartItemId);
                    return new NotFoundException("Item not found");
                });

        if(!item.getCart().getUser().getId().equals(customer.getUser().getId())) {
            log.warn("Unauthorized cart access by user {}", customer.getUser().getId());
            throw new ForbiddenException("Not your cart");
        }

        cartItemRepository.delete(item);
        log.info("Item removed: {}", cartItemId);
    }

    public void checkout() {
        log.info("Checkout attempt");
        Customer customer = getCurrentCustomer();
        Cart cart = cartRepository.findByUserId(customer.getUser().getId()).orElseThrow();
        List<CartItem> items = cart.getItems();

        if (items.isEmpty()) {
            log.warn("Cart is empty");
            throw new BadRequestException("Cart is empty");
        }

        for (CartItem item : items) {
            Product product = item.getProduct();

            if (product.getStockCount() < item.getCount()) {
                log.warn("Insufficient stock: {}", product.getId());
                throw new BadRequestException("Insufficient stock for product: " + product.getName());
            }

            BigDecimal totalItemCost = product.getPrice().multiply(BigDecimal.valueOf(item.getCount()));

            if (customer.getBalance().compareTo(totalItemCost) < 0) {
                log.warn("Insufficient balance for customer {}", customer.getId());
                throw new BadRequestException("Insufficient balance");
            }

            product.setStockCount(product.getStockCount() - item.getCount());
            customer.setBalance(customer.getBalance().subtract(totalItemCost));

            Order order = Order.builder()
                    .customer(customer)
                    .product(product)
                    .count(item.getCount())
                    .totalAmount(totalItemCost)
                    .status(OrderStatus.CREATED)
                    .build();
            orderRepository.save(order);

            productRepository.save(product);
            customerRepository.save(customer);

            log.info("Order created: {}", order.getId());
        }

        cart.getItems().clear();
        cartRepository.save(cart);
        log.info("Checkout completed, cart cleared");
    }

    public List<WishlistDto> getWishlist() {
        log.info("Fetching wishlist");
        Customer customer = getCurrentCustomer();
        return wishListRepository.findByCustomerId(customer.getId()).stream()
                .map(w -> new WishlistDto(w.getId(), w.getProduct().getId(), w.getProduct().getName()))
                .collect(Collectors.toList());
    }

    public void addToWishlist(Long productId) {
        log.info("Add to wishlist: product={}", productId);
        Customer customer = getCurrentCustomer();
        if (wishListRepository.existsByCustomerIdAndProductId(customer.getId(), productId)) {
            log.info("Product already in wishlist");
            return;
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> {
                    log.warn("Product not found {}", productId);
                    return new NotFoundException("Product not found");
                });

        WishList wishList = WishList.builder().customer(customer).product(product).build();
        wishListRepository.save(wishList);
        log.info("Added to wishlist");
    }

    @Transactional
    public void removeFromWishlist(Long productId) {
        log.info("Remove from wishlist: product={}", productId);
        Customer customer = getCurrentCustomer();

        List<WishList> list = wishListRepository.findByCustomerId(customer.getId());
        WishList target = list.stream().filter(w -> w.getProduct().getId().equals(productId)).findFirst()
                .orElseThrow(() -> {
                    log.warn("Product not in wishlist: {}", productId);
                    return new NotFoundException("Product not in wishlist");
                });

        wishListRepository.delete(target);
        log.info("Removed from wishlist");
    }

    private ProductDto mapToDto(Product p) {
        List<String> urls = p.getPhotos() != null ? p.getPhotos().stream().map(ProductPhoto::getUrl).toList() : List.of();
        return new ProductDto(p.getId(), p.getCategory().getId(), p.getName(), p.getDetails(), p.getPrice(), p.getStockCount(), urls);
    }
}
