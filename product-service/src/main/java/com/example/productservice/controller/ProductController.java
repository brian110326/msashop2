package com.example.productservice.controller;

import com.example.productservice.dto.ProductRequestDto;
import com.example.productservice.dto.ProductResponseDto;
import com.example.productservice.dto.ProductSearchDto;
import com.example.productservice.service.ProductService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final RestTemplate restTemplate;
    private final String userServiceUrl = "http://localhost:8000/users/validate";

    public ProductController(ProductService productService, RestTemplateBuilder restTemplate) {
        this.productService = productService;
        this.restTemplate = restTemplate.build();
    }

    @PostMapping
    public ProductResponseDto createProduct(@RequestBody ProductRequestDto productRequestDto,
                                            @RequestHeader("Authorization") String token) {

        System.out.println("userServiceUrl!! = " + userServiceUrl);
        System.out.println("token!! = " + token);

        return productService.createProduct(productRequestDto);
    }


    @GetMapping("/getAll")
    public Page<ProductResponseDto> getProducts(ProductSearchDto searchDto, Pageable pageable) {
        System.out.println("Product-Service: getAll called");
        return productService.getProducts(searchDto, pageable);
    }

    @GetMapping("/{productId}")
    public ProductResponseDto getProductById(@PathVariable Long productId) {
        return productService.getProductById(productId);
    }

    //@PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{productId}")
    public ProductResponseDto updateProduct(@PathVariable Long productId,
                                            @RequestBody ProductRequestDto orderRequestDto,
                                            @RequestHeader(value = "role", required = true) String role) {
        return productService.updateProduct(productId, orderRequestDto);
    }

    //@PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{productId}")
    public void deleteProduct(@PathVariable Long productId) {
        productService.deleteProduct(productId);
    }

    //@PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}/reduceQuantity")
    public void reduceProductQuantity(@PathVariable Long id, @RequestParam int quantity) {
        productService.reduceProductQuantity(id, quantity);
    }

}
