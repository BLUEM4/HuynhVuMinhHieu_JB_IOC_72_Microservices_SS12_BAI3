package com.shop.flashsale.controller;

import com.shop.flashsale.model.Product;
import com.shop.flashsale.repository.ProductRepository;
import com.shop.flashsale.service.FlashSaleService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
public class FlashSaleController {

    private final FlashSaleService flashSaleService;
    private final ProductRepository productRepository;

    public FlashSaleController(FlashSaleService flashSaleService, ProductRepository productRepository) {
        this.flashSaleService = flashSaleService;
        this.productRepository = productRepository;
    }

    @PostMapping("/api/v1/products/{id}/buy")
    public Map<String, String> buy(@PathVariable Long id) {
        String result = flashSaleService.buyProduct(id);

        Map<String, String> response = new LinkedHashMap<>();
        response.put("productId", String.valueOf(id));
        response.put("result", result);
        return response;
    }

    @GetMapping("/api/v1/products/{id}")
    public Product getProduct(@PathVariable Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Khong tim thay san pham id=" + id));
    }
}
