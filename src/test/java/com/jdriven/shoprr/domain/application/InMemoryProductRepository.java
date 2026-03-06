package com.jdriven.shoprr.domain.application;

import com.jdriven.shoprr.domain.model.Product;
import com.jdriven.shoprr.domain.model.ProductId;
import com.jdriven.shoprr.domain.port.out.ProductRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

class InMemoryProductRepository implements ProductRepository {

  protected final Map<String, Product> store = new HashMap<>();

  @Override
  public void save(Product product) {
    store.put(product.getId().id().toString(), product);
  }

  @Override
  public Optional<Product> findById(String id) {
    return Optional.ofNullable(store.get(id));
  }

  @Override
  public List<Product> findAllById(List<ProductId> ids) {
    List<Product> result = new ArrayList<>();
    for (ProductId id : ids) {
      Optional.ofNullable(store.get(id.id().toString())).ifPresent(result::add);
    }
    return result;
  }

  @Override
  public List<Product> findAll(Integer limit) {
    return findAll().stream().limit(limit).toList();
  }

  @Override
  public List<Product> findAll() {
    return new ArrayList<>(store.values());
  }

}
