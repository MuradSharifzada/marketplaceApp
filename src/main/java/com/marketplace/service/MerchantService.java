package com.marketplace.service;

import com.marketplace.dto.OrderDto;
import com.marketplace.dto.ProductDto;
import com.marketplace.dto.request.CreateProductRequest;
import com.marketplace.entity.*;
import com.marketplace.enums.OrderStatus;
import com.marketplace.exception.ForbiddenException;
import com.marketplace.exception.NotFoundException;
import com.marketplace.repository.CategoryRepository;
import com.marketplace.repository.MerchantRepository;
import com.marketplace.repository.OrderRepository;
import com.marketplace.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MerchantService {
    private final ProductRepository productRepository;
    private final MerchantRepository merchantRepository;
    private final CategoryRepository categoryRepository;
    private final OrderRepository orderRepository;
    private final AuthService authService;

    private Merchant getCurrentMerchant() {
        log.info("Fetching current merchant");
        return merchantRepository.findByUser(authService.getCurrentUser())
                .orElseThrow(() -> {
                    log.warn("Not a merchant");
                    return new ForbiddenException("Not a merchant");
                });
    }

    public ProductDto createProduct(CreateProductRequest req) {
        log.info("Creating product: {}", req.name());
        Merchant merchant = getCurrentMerchant();
        Category category = categoryRepository.findById(req.categoryId())
                .orElseThrow(() -> {
                    log.warn("Category not found: {}", req.categoryId());
                    return new NotFoundException("Category not found");
                });

        Product product = Product.builder()
                .name(req.name())
                .details(req.details())
                .price(req.price())
                .stockCount(req.stockCount())
                .category(category)
                .merchant(merchant)
                .build();

        if (req.photoUrls() != null) {
            List<ProductPhoto> photos = req.photoUrls().stream()
                    .map(url -> ProductPhoto.builder().url(url).product(product).build())
                    .collect(Collectors.toList());
            product.setPhotos(photos);
            log.info("Attached {} photo URLs", photos.size());
        }

        Product saved = productRepository.save(product);
        log.info("Product created with ID {}", saved.getId());
        return mapToDto(saved);
    }

    public ProductDto updateProduct(Long id, CreateProductRequest req) {
        log.info("Updating product ID {}", id);
        Product product = getMerchantProduct(id);
        product.setName(req.name());
        product.setDetails(req.details());
        product.setPrice(req.price());
        product.setStockCount(req.stockCount());
        Product saved = productRepository.save(product);
        log.info("Product updated ID {}", saved.getId());
        return mapToDto(saved);
    }

    @Transactional
    public void deleteProduct(Long id) {
        log.info("Deleting product ID {}", id);
        Product product = getMerchantProduct(id);
        productRepository.delete(product);
        log.info("Product deleted ID {}", id);
    }

    public List<OrderDto> getOrders() {
        log.info("Fetching orders for current merchant");
        Merchant merchant = getCurrentMerchant();
        return orderRepository.findByMerchantId(merchant.getId()).stream()
                .map(this::mapOrderToDto)
                .collect(Collectors.toList());
    }

    public void acceptOrder(Long id) {
        log.info("Accepting order ID {}", id);
        updateOrderStatus(id, OrderStatus.ACCEPTED);
    }

    public void rejectOrder(Long id, String reason) {
        log.info("Rejecting order ID {} with reason: {}", id, reason);
        Order order = updateOrderStatus(id, OrderStatus.REJECT_BY_MERCHANT);

        Product p = order.getProduct();
        p.setStockCount(p.getStockCount() + order.getCount());
        Customer c = order.getCustomer();
        c.setBalance(c.getBalance().add(order.getTotalAmount()));

        log.info("Order rejected and refunded: {}", id);
    }

    public void deliverOrder(Long id) {
        log.info("Delivering order ID {}", id);
        updateOrderStatus(id, OrderStatus.DELIVERED);
    }

    private Order updateOrderStatus(Long id, OrderStatus status) {
        log.info("Updating order status: id={}, status={}", id, status);
        Merchant merchant = getCurrentMerchant();
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Order not found {}", id);
                    return new NotFoundException("Order not found");
                });

        if (!order.getProduct().getMerchant().getId().equals(merchant.getId())) {
            log.warn("Order {} does not belong to merchant {}", id, merchant.getId());
            throw new ForbiddenException("Order does not belong to this merchant");
        }

        order.setStatus(status);
        Order saved = orderRepository.save(order);
        log.info("Order status updated: {}", saved.getId());
        return saved;
    }

    private Product getMerchantProduct(Long id) {
        log.info("Fetching merchant's product ID {}", id);
        Merchant merchant = getCurrentMerchant();
        Product product = productRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Product not found {}", id);
                    return new NotFoundException("Product not found");
                });

        if (!product.getMerchant().getId().equals(merchant.getId())) {
            log.warn("Unauthorized access to product {} by merchant {}", id, merchant.getId());
            throw new ForbiddenException("You do not own this product");
        }

        return product;
    }

    private ProductDto mapToDto(Product p) {
        List<String> urls = p.getPhotos() != null ? p.getPhotos().stream().map(ProductPhoto::getUrl).toList() : List.of();
        return new ProductDto(p.getId(), p.getCategory().getId(), p.getName(), p.getDetails(), p.getPrice(), p.getStockCount(), urls);
    }

    private OrderDto mapOrderToDto(Order o) {
        return new OrderDto(o.getId(), o.getProduct().getName(), o.getCount(), o.getTotalAmount(), o.getStatus().name());
    }
}
