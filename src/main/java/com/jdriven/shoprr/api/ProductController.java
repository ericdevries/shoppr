package com.jdriven.shoprr.api;

import com.jdriven.shoprr.api.model.CreateProductRequest;
import com.jdriven.shoprr.api.model.Product;
import com.jdriven.shoprr.api.model.UpdatePriceRequest;
import com.jdriven.shoprr.domain.application.ProductApplicationService;
import com.jdriven.shoprr.domain.application.ProductQueryService;
import com.jdriven.shoprr.domain.application.command.UpdatePriceCommand;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProductController implements ProductsApi {

    private final ProductApplicationService applicationService;
    private final ProductQueryService queryService;
    private final ProductMapper mapper;

    public ProductController(ProductApplicationService applicationService,
                             ProductQueryService queryService,
                             ProductMapper mapper) {
        this.applicationService = applicationService;
        this.queryService = queryService;
        this.mapper = mapper;
    }

    @Override
    public ResponseEntity<Product> createProduct(CreateProductRequest createProductRequest) {
        var product = applicationService.createProduct(mapper.toCommand(createProductRequest));
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toApiModel(product));
    }

    @Override
    public ResponseEntity<Product> getProductById(UUID productId) {
        return queryService.findById(productId.toString())
            .map(mapper::toApiModel)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<List<Product>> getProducts() {
        var products = queryService.findAll().stream()
            .map(mapper::toApiModel)
            .toList();
        return ResponseEntity.ok(products);
    }

    @Override
    public ResponseEntity<List<Product>> searchProducts(String query) {
        var products = queryService.search(query).stream()
            .map(mapper::toApiModel)
            .toList();
        return ResponseEntity.ok(products);
    }

    @Override
    public ResponseEntity<Product> updatePrice(UUID productId, UpdatePriceRequest updatePriceRequest) {
        applicationService.updatePrice(new UpdatePriceCommand(productId.toString(), updatePriceRequest.getPrice()));
        return queryService.findById(productId.toString())
            .map(mapper::toApiModel)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
}
