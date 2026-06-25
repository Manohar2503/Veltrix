package com.manu.product_service.controller;

import com.manu.common.dto.ApiResponse;
import com.manu.product_service.dto.AdjustStockRequest;
import com.manu.product_service.dto.ProductRequest;
import com.manu.product_service.dto.ProductResponse;
import com.manu.product_service.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductResponse>>> findAll() {
        return ResponseEntity.ok(ApiResponse.success("Products fetched", productService.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Product fetched", productService.findById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> create(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Product created", productService.create(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Product updated", productService.update(id, request)));
    }

    @PostMapping("/{id}/stock")
    public ResponseEntity<ApiResponse<ProductResponse>> adjustStock(@PathVariable Long id, @Valid @RequestBody AdjustStockRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Stock adjusted", productService.adjustStock(id, request)));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ApiResponse<ProductResponse>> deactivate(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Product deactivated", productService.deactivate(id)));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<ApiResponse<ProductResponse>> activate(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Product activated", productService.activate(id)));
    }
}