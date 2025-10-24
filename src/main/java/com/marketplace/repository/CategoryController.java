package com.marketplace.repository;

import com.marketplace.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryController extends JpaRepository<Category, Long> {
    Optional<Category> findByName(String name);
}
