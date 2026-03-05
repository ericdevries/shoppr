package com.jdriven.shoprr.domain.model;

import java.util.Objects;
import java.util.UUID;

public record ProductId(UUID id) {

  public ProductId {
    Objects.requireNonNull(id);
  }

  public static ProductId create() {
    return new ProductId(UUID.randomUUID());
  }
}
