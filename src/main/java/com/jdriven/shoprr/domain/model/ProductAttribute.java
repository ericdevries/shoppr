package com.jdriven.shoprr.domain.model;


public record ProductAttribute(String name, String value) {

  public ProductAttribute {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Attribute name cannot be null or blank");
    }
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("Attribute value cannot be null or blank");
    }
  }
}
