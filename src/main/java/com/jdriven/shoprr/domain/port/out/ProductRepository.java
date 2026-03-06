package com.jdriven.shoprr.domain.port.out;

import com.jdriven.shoprr.domain.model.Product;
import com.jdriven.shoprr.domain.model.ProductId;
import java.util.List;
import java.util.Optional;

public interface ProductRepository {

  void save(Product product);

  Optional<Product> findById(String id);

  List<Product> findAllById(List<ProductId> ids);

  List<Product> findAll(Integer limit);

  List<Product> findAll();

}
