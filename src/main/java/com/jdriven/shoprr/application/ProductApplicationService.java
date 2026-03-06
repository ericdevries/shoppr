package com.jdriven.shoprr.application;

import com.jdriven.shoprr.ProductEventPublisher;
import com.jdriven.shoprr.domain.model.Price;
import com.jdriven.shoprr.domain.model.Product;
import com.jdriven.shoprr.domain.model.ProductAttribute;
import com.jdriven.shoprr.domain.model.ProductId;
import com.jdriven.shoprr.domain.model.ProductName;
import com.jdriven.shoprr.domain.port.in.CreateProductUsecase;
import com.jdriven.shoprr.domain.port.in.UpdatePriceUsecase;
import com.jdriven.shoprr.domain.port.out.CategoryRepository;
import com.jdriven.shoprr.domain.port.out.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ProductApplicationService implements CreateProductUsecase, UpdatePriceUsecase {

  private final Logger logger = LoggerFactory.getLogger(ProductApplicationService.class);

  private final ProductRepository productRepository;
  private final CategoryRepository categoryRepository;
  private final ProductEventPublisher eventPublisher;

  public ProductApplicationService(CategoryRepository categoryRepository,
      ProductRepository productRepository, ProductEventPublisher eventPublisher) {
    this.categoryRepository = categoryRepository;
    this.productRepository = productRepository;
    this.eventPublisher = eventPublisher;
  }

  @Override
  public Product createProduct(CreateProductUsecase.Command command) {
    var category = categoryRepository.findByName(command.category())
        .orElseThrow(
            () -> new IllegalArgumentException("Category not found: " + command.category()));

    logger.info("Creating product with name {} and category {}", command.name(), category.name());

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

  @Override
  public void updatePrice(UpdatePriceUsecase.Command command) {
    logger.info("Updating price for product with id {} to {}", command.productId(),
        command.price());

    var product = productRepository.findById(command.productId().toString())
        .orElseThrow(
            () -> new IllegalArgumentException("Product not found: " + command.productId()));

    product.updatePrice(new Price(command.price()));

    productRepository.save(product);

    product.getEvents().forEach(eventPublisher::publish);
  }
}
