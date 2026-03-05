package com.jdriven.shoprr.domain.application;

import com.jdriven.shoprr.domain.model.Product;
import com.jdriven.shoprr.domain.repository.ProductRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProductQueryService {

  private final ProductRepository productRepository;

  public ProductQueryService(ProductRepository productRepository) {
    this.productRepository = productRepository;
  }

  public List<Product> findAll() {
    return productRepository.findAll();
  }
}
