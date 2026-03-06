package com.jdriven.shoprr.domain.port.in;

import com.jdriven.shoprr.domain.model.Product;
import java.math.BigDecimal;
import java.util.List;

public interface CreateProductUsecase {

  Product createProduct(Command command);

  record Command(
      String name,
      BigDecimal price,
      String category,
      List<Attribute> attributes
  ) {

    public Command {
      if (name == null || name.isBlank()) {
        throw new IllegalArgumentException("Product name cannot be null or blank");
      }
      if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
        throw new IllegalArgumentException("Price cannot be null or negative");
      }
    }

  }

  record Attribute(String name, String description) {

  }
}
