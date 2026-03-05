package com.jdriven.shoprr.domain.model;

import java.util.Objects;

public record ProductName(String name) {

  public ProductName {
    Objects.requireNonNull(name, "Name cannot be null");

    if (name.isBlank()) {
      throw new IllegalArgumentException("Product name cannot be null or blank");
    }
  }

}
