package com.jdriven.shoprr.infra.repository;

import com.jdriven.shoprr.domain.model.Category;
import com.jdriven.shoprr.domain.repository.CategoryRepository;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PostgresCategoryRepository implements CategoryRepository {

  private final NamedParameterJdbcTemplate jdbc;

  public PostgresCategoryRepository(NamedParameterJdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  private static final RowMapper<Category> ROW_MAPPER = (rs, rowNum) ->
      new Category(UUID.fromString(rs.getString("id")), rs.getString("name"));

  @Override
  public Optional<Category> findById(String id) {
    var sql = "SELECT id, name FROM category WHERE id = :id";
    return jdbc.query(sql, Map.of("id", UUID.fromString(id)), ROW_MAPPER).stream().findFirst();
  }

  @Override
  public Optional<Category> findByName(String name) {
    var sql = "SELECT id, name FROM category WHERE name = :name";
    return jdbc.query(sql, Map.of("name", name), ROW_MAPPER).stream().findFirst();
  }

  @Override
  public List<Category> findAll() {
    return jdbc.query("SELECT id, name FROM category", ROW_MAPPER);
  }

  @Override
  public void save(Category category) {
    var sql = """
        INSERT INTO category (id, name)
        VALUES (:id, :name)
        ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name
        """;
    jdbc.update(sql, new MapSqlParameterSource()
        .addValue("id", category.id())
        .addValue("name", category.name()));
  }
}
