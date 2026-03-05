package com.jdriven.shoprr.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

public record Price(BigDecimal price) {

  public Price {
    Objects.requireNonNull(price);
    if (price.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException("Price cannot be negative");
    }
  }
}
