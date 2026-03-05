package com.jdriven.shoprr.domain.application;

import com.jdriven.shoprr.ProductEventPublisher;
import com.jdriven.shoprr.domain.application.command.CreateProductCommand;
import com.jdriven.shoprr.domain.application.command.UpdatePriceCommand;
import com.jdriven.shoprr.domain.model.Price;
import com.jdriven.shoprr.domain.model.Product;
import com.jdriven.shoprr.domain.model.ProductAttribute;
import com.jdriven.shoprr.domain.model.ProductId;
import com.jdriven.shoprr.domain.model.ProductName;
import com.jdriven.shoprr.domain.repository.CategoryRepository;
import com.jdriven.shoprr.domain.repository.ProductRepository;
import org.springframework.stereotype.Service;

@Service
public class ProductApplicationService {

  private final CategoryRepository categoryRepository;
  private final ProductRepository productRepository;
  private final ProductEventPublisher eventPublisher;

  public ProductApplicationService(CategoryRepository categoryRepository,
      ProductRepository productRepository, ProductEventPublisher eventPublisher) {
    this.categoryRepository = categoryRepository;
    this.productRepository = productRepository;
    this.eventPublisher = eventPublisher;
  }

  public Product createProduct(CreateProductCommand command) {
    var category = categoryRepository.findByName(command.category())
        .orElseThrow( () -> new IllegalArgumentException("Category not found: " + command.category()));

    var product = Product.create(
        ProductId.create(),
        new ProductName(command.name()),
        category,
        new Price(command.price()),
        command.attributes().stream().map(attr -> new ProductAttribute(attr.name(),
            attr.description())).toList()
    );

    productRepository.save(product);

    product.getEvents().forEach(eventPublisher::publish);

    return product;
  }

  public void updatePrice(UpdatePriceCommand command) {
    var product = productRepository.findById(command.productId())
        .orElseThrow(() -> new IllegalArgumentException("Product not found: " + command.productId()));

    product.updatePrice(new Price(command.price()));

    productRepository.save(product);

    product.getEvents().forEach(eventPublisher::publish);
  }
}
