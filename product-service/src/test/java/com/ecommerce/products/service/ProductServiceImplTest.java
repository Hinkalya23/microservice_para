package com.ecommerce.products.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ecommerce.products.dto.ProductCreateRequest;
import com.ecommerce.products.dto.ProductUpdateRequest;
import com.ecommerce.products.entity.Product;
import com.ecommerce.products.exception.ResourceNotFoundException;
import com.ecommerce.products.repository.ProductRepository;
import com.ecommerce.products.service.impl.ProductServiceImpl;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    private ProductServiceImpl productService;

    @BeforeEach
    void setUp() {
        productService = new ProductServiceImpl(productRepository);
    }

    @Test
    void shouldCreateProduct() {
        ProductCreateRequest request = new ProductCreateRequest("Phone", "Smart phone", BigDecimal.valueOf(100), 5);
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product p = invocation.getArgument(0);
            p.setId(1L);
            p.setCreatedAt(Instant.now());
            return p;
        });

        var response = productService.create(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Phone");
    }

    @Test
    void shouldGetById() {
        Product p = sampleProduct();
        when(productRepository.findById(1L)).thenReturn(Optional.of(p));

        var response = productService.getById(1L);

        assertThat(response.id()).isEqualTo(1L);
    }

    @Test
    void shouldThrowWhenNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void shouldFilterByPrice() {
        when(productRepository.findByPriceBetween(BigDecimal.TEN, BigDecimal.valueOf(200)))
                .thenReturn(List.of(sampleProduct()));

        var result = productService.getAll(BigDecimal.TEN, BigDecimal.valueOf(200));

        assertThat(result).hasSize(1);
    }

    @Test
    void shouldUpdateStock() {
        Product p = sampleProduct();
        when(productRepository.findById(1L)).thenReturn(Optional.of(p));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = productService.updateStock(1L, 2);

        assertThat(response.stock()).isEqualTo(2);
    }

    @Test
    void shouldUpdateProduct() {
        Product p = sampleProduct();
        when(productRepository.findById(1L)).thenReturn(Optional.of(p));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = productService.update(
                1L,
                new ProductUpdateRequest("Tablet", "Updated", BigDecimal.valueOf(200), 3));

        assertThat(response.name()).isEqualTo("Tablet");
        assertThat(response.price()).isEqualTo(BigDecimal.valueOf(200));
    }

    private Product sampleProduct() {
        Product p = new Product();
        p.setId(1L);
        p.setName("Phone");
        p.setDescription("Smart phone");
        p.setPrice(BigDecimal.valueOf(100));
        p.setStock(5);
        p.setCreatedAt(Instant.now());
        return p;
    }
}
