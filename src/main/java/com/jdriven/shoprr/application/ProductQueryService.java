package com.jdriven.shoprr.application;

import com.jdriven.shoprr.domain.model.Product;
import com.jdriven.shoprr.domain.port.out.ProductRepository;
import com.jdriven.shoprr.domain.port.out.ProductSearchPort;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class ProductQueryService {

  private final ProductRepository productRepository;
  private final ProductSearchPort productSearchPort;

  public ProductQueryService(ProductRepository productRepository,
      ProductSearchPort productSearchPort) {
    this.productRepository = productRepository;
    this.productSearchPort = productSearchPort;
  }

  public List<Product> findAll(Integer limit) {
    return productRepository.findAll(limit);
  }

  public List<Product> findAll() {
    return productRepository.findAll();
  }

  public Optional<Product> findById(String id) {
    return productRepository.findById(id);
  }

  public List<Product> search(String query) {
    return productSearchPort.search(query);
  }
}
