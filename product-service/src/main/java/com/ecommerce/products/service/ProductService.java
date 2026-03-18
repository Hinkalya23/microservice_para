package com.ecommerce.products.service;

import java.math.BigDecimal;
import java.util.List;

import com.ecommerce.products.dto.ProductAvailabilityResponse;
import com.ecommerce.products.dto.ProductCreateRequest;
import com.ecommerce.products.dto.ProductResponse;
import com.ecommerce.products.dto.ProductUpdateRequest;

public interface ProductService {

    ProductResponse create(ProductCreateRequest request);

    ProductResponse getById(Long id);

    List<ProductResponse> getAll(BigDecimal minPrice, BigDecimal maxPrice);

    ProductResponse update(Long id, ProductUpdateRequest request);

    ProductResponse updateStock(Long id, Integer stock);

    void delete(Long id);

    ProductAvailabilityResponse checkAvailability(Long id, Integer requestedQuantity);
}
