package com.jdriven.shoprr.domain.model;

import java.util.Objects;
import java.util.UUID;

public record Category(UUID id, String name) {

  public Category {
    Objects.requireNonNull(id);
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Category name cannot be null or blank");
    }
  }
}
