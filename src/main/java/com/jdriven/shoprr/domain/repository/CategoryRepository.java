package com.jdriven.shoprr.domain.repository;

import com.jdriven.shoprr.domain.model.Category;
import java.util.List;
import java.util.Optional;

public interface CategoryRepository {

  Optional<Category> findById(String id);

  Optional<Category> findByName(String name);

  List<Category> findAll();

  void save(Category category);

}
