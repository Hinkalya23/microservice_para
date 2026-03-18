package com.ecommerce.products.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.products.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByPriceBetween(BigDecimal min, BigDecimal max);
}
