package com.marketplace.service;

import com.marketplace.entity.Category;
import com.marketplace.entity.Merchant;
import com.marketplace.entity.Product;
import com.marketplace.repository.CategoryRepository;
import com.marketplace.repository.MerchantRepository;
import com.marketplace.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final MerchantRepository merchantRepository;
    private final CategoryRepository categoryRepository;

    public Product createProduct(Long merchantId, Long categoryId, String name, String details,
                                 BigDecimal price, Integer stockCount) {

        Merchant merchant = merchantRepository.findById(merchantId)
                .orElseThrow(() -> new RuntimeException("Merchant not found"));

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        Product product = new Product();
        product.setMerchant(merchant);
        product.setCategory(category);
        product.setName(name);
        product.setDetails(details);
        product.setPrice(price);
        product.setStockCount(stockCount);
        product.setCreatedAt(LocalDateTime.now());
        return productRepository.save(product);
    }

    public Product updateProduct(Long id, String name, String details,
                                 BigDecimal price, Integer stockCount) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        product.setName(name);
        product.setDetails(details);
        product.setPrice(price);
        product.setStockCount(stockCount);
        product.setUpdatedAt(LocalDateTime.now());
        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Product not found");
        }
        productRepository.deleteById(id);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public List<Product> getProductsByMerchant(Long merchantId) {
        return productRepository.findByMerchantId(merchantId);
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }
}
