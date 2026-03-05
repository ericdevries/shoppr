package com.jdriven.shoprr.infra.repository;

import com.jdriven.shoprr.domain.model.Product;
import com.jdriven.shoprr.domain.model.ProductId;
import com.jdriven.shoprr.domain.repository.ProductRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class PostgresProductRepository implements ProductRepository {

  @Override
  public void save(Product product) {

  }

  @Override
  public Optional<Product> findById(String id) {
    return Optional.empty();
  }

  @Override
  public List<Product> findAllById(List<ProductId> ids) {
    return List.of();
  }

  @Override
  public List<Product> findAll() {
    return List.of();
  }
}
