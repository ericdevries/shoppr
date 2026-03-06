package com.jdriven.shoprr.infra.repository;

import com.jdriven.shoprr.domain.model.Category;
import com.jdriven.shoprr.domain.model.Price;
import com.jdriven.shoprr.domain.model.Product;
import com.jdriven.shoprr.domain.model.ProductAttribute;
import com.jdriven.shoprr.domain.model.ProductId;
import com.jdriven.shoprr.domain.model.ProductName;
import com.jdriven.shoprr.domain.port.out.ProductRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class PostgresProductRepository implements ProductRepository {

  private final NamedParameterJdbcTemplate jdbc;

  public PostgresProductRepository(NamedParameterJdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  private static final String SELECT_PRODUCTS = """
      SELECT p.id, p.name, p.price,
             c.id   AS category_id,
             c.name AS category_name
      FROM product p
      JOIN category c ON p.category_id = c.id
      """;

  private static final RowMapper<Product> ROW_MAPPER = (rs, rowNum) ->
      Product.reconstitute(
          new ProductId(UUID.fromString(rs.getString("id"))),
          new ProductName(rs.getString("name")),
          new Category(UUID.fromString(rs.getString("category_id")), rs.getString("category_name")),
          new Price(rs.getBigDecimal("price")),
          List.of()
      );

  @Override
  @Transactional
  public void save(Product product) {
    jdbc.update("""
            INSERT INTO product (id, name, category_id, price)
            VALUES (:id, :name, :categoryId, :price)
            ON CONFLICT (id) DO UPDATE SET
                name        = EXCLUDED.name,
                category_id = EXCLUDED.category_id,
                price       = EXCLUDED.price
            """,
        new MapSqlParameterSource()
            .addValue("id", product.getId().id())
            .addValue("name", product.getName().name())
            .addValue("categoryId", product.getCategory().id())
            .addValue("price", product.getPrice().price()));

    jdbc.update("DELETE FROM product_attribute WHERE product_id = :id",
        Map.of("id", product.getId().id()));

    if (!product.getAttributes().isEmpty()) {
      var attrParams = product.getAttributes().stream()
          .map(attr -> new MapSqlParameterSource()
              .addValue("productId", product.getId().id())
              .addValue("name", attr.name())
              .addValue("value", attr.value()))
          .toArray(SqlParameterSource[]::new);

      jdbc.batchUpdate("""
          INSERT INTO product_attribute (product_id, name, value)
          VALUES (:productId, :name, :value)
          """, attrParams);
    }
  }

  @Override
  public Optional<Product> findById(String id) {
    var uuid = UUID.fromString(id);
    var rows = jdbc.query(SELECT_PRODUCTS + "WHERE p.id = :id", Map.of("id", uuid),
        ROW_MAPPER);

    if (rows.isEmpty()) {
      return Optional.empty();
    }

    var product = rows.getFirst();
    var attributes = fetchAttributes(List.of(uuid));
    return Optional.of(reconstitute(product, attributes.getOrDefault(uuid, List.of())));
  }

  @Override
  public List<Product> findAllById(List<ProductId> ids) {
    if (ids.isEmpty()) {
      return List.of();
    }
    var uuids = ids.stream().map(ProductId::id).toList();
    var rows = jdbc.query(SELECT_PRODUCTS + "WHERE p.id IN (:ids)", Map.of("ids", uuids),
        ROW_MAPPER);

    var attributes = fetchAttributes(uuids);
    return rows.stream()
        .map(p -> reconstitute(p, attributes.getOrDefault(p.getId().id(), List.of())))
        .toList();
  }

  @Override
  public List<Product> findAll(Integer limit) {
    var query = SELECT_PRODUCTS;
    var params = new HashMap<String, Object>();

    if (limit != null) {
      query += "LIMIT :limit";
      params.put("limit", limit);
    }

    var rows = jdbc.query(query, params, ROW_MAPPER);
    if (rows.isEmpty()) {
      return List.of();
    }
    var uuids = rows.stream().map(p -> p.getId().id()).toList();
    var attributes = fetchAttributes(uuids);
    return rows.stream()
        .map(p -> reconstitute(p, attributes.getOrDefault(p.getId().id(), List.of())))
        .toList();
  }

  @Override
  public List<Product> findAll() {
    return findAll(null);
  }

  private Map<UUID, List<ProductAttribute>> fetchAttributes(List<UUID> productIds) {
    var result = new LinkedHashMap<UUID, List<ProductAttribute>>();
    jdbc.query("""
            SELECT product_id, name, value
            FROM product_attribute
            WHERE product_id IN (:ids)
            """,
        Map.of("ids", productIds),
        rs -> {
          var productId = UUID.fromString(rs.getString("product_id"));
          result.computeIfAbsent(productId, k -> new ArrayList<>())
              .add(new ProductAttribute(rs.getString("name"), rs.getString("value")));
        });
    return result;
  }


  private Product reconstitute(Product partial, List<ProductAttribute> attributes) {
    return Product.reconstitute(
        partial.getId(),
        partial.getName(),
        partial.getCategory(),
        partial.getPrice(),
        attributes
    );
  }
}
