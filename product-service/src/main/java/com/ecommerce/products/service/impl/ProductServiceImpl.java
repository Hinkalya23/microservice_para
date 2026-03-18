package com.ecommerce.products.service.impl;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.products.dto.ProductAvailabilityResponse;
import com.ecommerce.products.dto.ProductCreateRequest;
import com.ecommerce.products.dto.ProductResponse;
import com.ecommerce.products.dto.ProductUpdateRequest;
import com.ecommerce.products.entity.Product;
import com.ecommerce.products.exception.ResourceNotFoundException;
import com.ecommerce.products.repository.ProductRepository;
import com.ecommerce.products.service.ProductService;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse create(ProductCreateRequest request) {
        log.info("Creating product name={}", request.name());

        Product product = new Product();
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setCreatedAt(Instant.now());

        return toResponse(productRepository.save(product));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        log.info("Fetching product id={}", id);
        return toResponse(getEntityById(id));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "products", key = "#minPrice + '-' + #maxPrice")
    public List<ProductResponse> getAll(BigDecimal minPrice, BigDecimal maxPrice) {
        log.info("Fetching products with minPrice={} maxPrice={}", minPrice, maxPrice);
        List<Product> products;

        if (minPrice != null && maxPrice != null) {
            products = productRepository.findByPriceBetween(minPrice, maxPrice);
        } else {
            products = productRepository.findAll();
        }

        return products.stream().map(this::toResponse).toList();
    }

    @Override
    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse update(Long id, ProductUpdateRequest request) {
        log.info("Updating product id={}", id);
        Product product = getEntityById(id);
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStock(request.stock());
        return toResponse(productRepository.save(product));
    }

    @Override
    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse updateStock(Long id, Integer stock) {
        log.info("Updating stock for product id={} stock={}", id, stock);
        Product product = getEntityById(id);
        product.setStock(stock);
        return toResponse(productRepository.save(product));
    }

    @Override
    @CacheEvict(value = "products", allEntries = true)
    public void delete(Long id) {
        log.info("Deleting product id={}", id);
        Product product = getEntityById(id);
        productRepository.delete(product);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductAvailabilityResponse checkAvailability(Long id, Integer requestedQuantity) {
        Product product = getEntityById(id);
        boolean available = product.getStock() >= requestedQuantity;
        return new ProductAvailabilityResponse(product.getId(), available, product.getStock());
    }

    private Product getEntityById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product with id=" + id + " not found"));
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.getCreatedAt());
    }
}
