package com.jdriven.shoprr.domain.application.command;

import java.math.BigDecimal;
import java.util.List;

public record CreateProductCommand(
    String name,
    BigDecimal price,
    String category,
    List<Attribute> attributes
) {

  public CreateProductCommand {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Product name cannot be null or blank");
    }
    if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException("Price cannot be null or negative");
    }
  }

  public record Attribute(String name, String description) {
  }
}
