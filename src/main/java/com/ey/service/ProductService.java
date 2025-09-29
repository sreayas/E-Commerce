package com.ey.service;

import java.util.List;

import com.ey.dto.ProductRequest;
import com.ey.dto.ProductResponse;

public interface ProductService {
    ProductResponse addProduct(ProductRequest request);
    ProductResponse getProductById(Long id);
    List<ProductResponse> getAllProducts();
    List<ProductResponse> getProductsBySellerId();
    ProductResponse updateProduct(Long id, ProductRequest request);
    void deleteProduct(Long id);
}
