package com.manu.product_service.service;

import com.manu.common.exception.BadRequestException;
import com.manu.common.exception.ResourceNotFoundException;
import com.manu.product_service.dto.AdjustStockRequest;
import com.manu.product_service.dto.ProductRequest;
import com.manu.product_service.dto.ProductResponse;
import com.manu.product_service.entity.Product;
import com.manu.product_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return productRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    public ProductResponse create(ProductRequest request) {
        if (productRepository.existsBySku(request.getSku())) {
            throw new BadRequestException("Product SKU already exists");
        }
        Product saved = productRepository.save(Product.builder()
                .sku(request.getSku())
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stockQuantity(request.getStockQuantity())
                .active(true)
                .build());
        return toResponse(saved);
    }

    public ProductResponse update(Long id, ProductRequest request) {
        Product product = getEntity(id);
        productRepository.findBySku(request.getSku())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> { throw new BadRequestException("Product SKU already exists"); });
        product.setSku(request.getSku());
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        return toResponse(productRepository.save(product));
    }

    public ProductResponse adjustStock(Long id, AdjustStockRequest request) {
        Product product = getEntity(id);
        int newStock = product.getStockQuantity() - request.getQuantity();
        if (newStock < 0) {
            throw new BadRequestException("Insufficient stock for product id " + id);
        }
        product.setStockQuantity(newStock);
        return toResponse(productRepository.save(product));
    }

    public ProductResponse deactivate(Long id) {
        Product product = getEntity(id);
        product.setActive(false);
        return toResponse(productRepository.save(product));
    }

    public ProductResponse activate(Long id) {
        Product product = getEntity(id);
        product.setActive(true);
        return toResponse(productRepository.save(product));
    }

    private Product getEntity(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
    }

    private ProductResponse toResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .sku(product.getSku())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stockQuantity(product.getStockQuantity())
                .active(product.getActive())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}