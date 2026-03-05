package com.jdriven.shoprr.api;

import com.jdriven.shoprr.api.model.CreateProductRequest;
import com.jdriven.shoprr.api.model.Product;
import com.jdriven.shoprr.api.model.UpdatePriceRequest;
import com.jdriven.shoprr.domain.application.ProductQueryService;
import java.util.List;
import java.util.UUID;
import org.springframework.core.convert.ConversionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProductController implements ProductsApi {

    private final ProductQueryService queryService;
    private final ConversionService conversionService;

    public ProductController(ProductQueryService queryService, ConversionService conversionService) {
        this.queryService = queryService;
        this.conversionService = conversionService;
    }

    @Override
    public ResponseEntity<Product> createProduct(CreateProductRequest createProductRequest) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @Override
    public ResponseEntity<Product> getProductById(UUID productId) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @Override
    public ResponseEntity<List<Product>> getProducts() {
        var products = queryService.findAll().stream()
            .map(p -> conversionService.convert(p, Product.class))
            .toList();

        return ResponseEntity.ok(products);
    }

    @Override
    public ResponseEntity<List<Product>> searchProducts(String query) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @Override
    public ResponseEntity<Product> updatePrice(UUID productId, UpdatePriceRequest updatePriceRequest) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
