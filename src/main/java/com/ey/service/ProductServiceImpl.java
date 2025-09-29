package com.ey.service;


import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ey.dto.ProductRequest;
import com.ey.dto.ProductResponse;
import com.ey.entity.Product;
import com.ey.entity.User;
import com.ey.repository.ProductRepository;
import com.ey.repository.UserRepository;
import com.ey.security.AuthUtil;

@Service
public class ProductServiceImpl implements ProductService {

	@Autowired
    private ProductRepository productRepository;

	@Autowired
    private UserRepository userRepository;
	

    
    @Override
    public ProductResponse addProduct(ProductRequest request) {
    	Long sellerId = AuthUtil.getCurrentUserId();
    	
    	User seller = userRepository.findById(sellerId)
                .orElseThrow(() -> new RuntimeException("Seller not found"));
    	
        Product product = new Product();
        product.setTitle(request.getTitle());
        product.setBrand(request.getBrand());
        product.setCategory(request.getCategory());
        product.setQuantity(request.getQuantity());
        product.setSeller(seller);
        product.setPrice(request.getPrice());

        Product saved = productRepository.save(product);
        return toResponse(saved);
    }

    @Override
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return toResponse(product);
    }

    @Override
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductResponse> getProductsBySellerId() {
    	Long sellerId = AuthUtil.getCurrentUserId();
        return productRepository.findBySellerId(sellerId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ProductResponse updateProduct(Long id, ProductRequest request) {
    	Long sellerId = AuthUtil.getCurrentUserId();
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!product.getSeller().getId().equals(sellerId)) {
            throw new RuntimeException("Unauthorized to update this product");
        }

        product.setTitle(request.getTitle());
        product.setBrand(request.getBrand());
        product.setCategory(request.getCategory());
        product.setQuantity(request.getQuantity());
        product.setPrice(request.getPrice());

        Product updated = productRepository.save(product);
        return toResponse(updated);
    }

    @Override
    public void deleteProduct(Long id) {
    	Long sellerId = AuthUtil.getCurrentUserId();
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!product.getSeller().getId().equals(sellerId)) {
            throw new RuntimeException("Unauthorized to delete this product");
        }

        productRepository.delete(product);
    }

    private ProductResponse toResponse(Product product) {
        ProductResponse response = new ProductResponse();
        response.setId(product.getId());
        response.setTitle(product.getTitle());
        response.setBrand(product.getBrand());
        response.setCategory(product.getCategory());
        response.setQuantity(product.getQuantity());
        response.setPrice(product.getPrice());
        response.setSellerId(product.getSeller().getId());
        return response;
    }
}
