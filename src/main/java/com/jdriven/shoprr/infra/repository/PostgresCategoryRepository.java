package com.jdriven.shoprr.infra.repository;

import com.jdriven.shoprr.domain.model.Category;
import com.jdriven.shoprr.domain.repository.CategoryRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

@Repository
public class PostgresCategoryRepository implements CategoryRepository {

  @Override
  public Optional<Category> findById(String id) {
    return Optional.empty();
  }

  @Override
  public Optional<Category> findByName(String name) {
    return Optional.empty();
  }

  @Override
  public List<Category> findAll() {
    return List.of();
  }

  @Override
  public void save(Category category) {

  }
}
