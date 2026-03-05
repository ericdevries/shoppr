package com.jdriven.shoprr.domain.model;

import com.jdriven.shoprr.domain.event.PriceUpdatedEvent;
import com.jdriven.shoprr.domain.event.ProductCreatedEvent;
import com.jdriven.shoprr.domain.event.ProductEvent;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class Product {

  private final ProductId id;
  private final ProductName name;
  private final Category category;
  private Price price;
  private final List<ProductAttribute> attributes;

  private final List<ProductEvent> events;

  private Product(ProductId id, ProductName name, Category category, Price price,
      List<ProductAttribute> attributes) {
    this.id = id;
    this.name = name;
    this.category = category;
    this.price = price;
    this.attributes = attributes;
    this.events = new ArrayList<>();
  }

  public static Product create(ProductId id, ProductName name, Category category, Price price,
      List<ProductAttribute> attributes) {
    var product = new Product(id, name, category, price, attributes);
    product.events.add(new ProductCreatedEvent(product.getId(), Instant.now()));

    return product;
  }

  public static Product reconstitute(ProductId id, ProductName name, Category category, Price price,
      List<ProductAttribute> attributes) {
    return new Product(id, name, category, price, attributes);
  }


  public void updatePrice(Price newPrice) {
    var oldPrice = this.price;
    this.price = newPrice;

    events.add(new PriceUpdatedEvent(this.id, oldPrice, newPrice, Instant.now()));
  }

  public ProductId getId() {
    return id;
  }

  public ProductName getName() {
    return name;
  }

  public Category getCategory() {
    return category;
  }

  public Price getPrice() {
    return price;
  }

  public List<ProductAttribute> getAttributes() {
    return attributes;
  }

  public List<ProductEvent> getEvents() {
    return events;
  }
}

