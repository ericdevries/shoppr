package com.jdriven.shoprr.domain.application;

import com.jdriven.shoprr.domain.model.Category;
import com.jdriven.shoprr.domain.repository.CategoryRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

class InMemoryCategoryRepository implements CategoryRepository {

    private final Map<String, Category> store = new HashMap<>();

    @Override
    public void save(Category category) {
        store.put(category.id().toString(), category);
    }

    @Override
    public Optional<Category> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<Category> findByName(String name) {
        return store.values().stream()
            .filter(c -> c.name().equals(name))
            .findFirst();
    }

    @Override
    public List<Category> findAll() {
        return new ArrayList<>(store.values());
    }
}
