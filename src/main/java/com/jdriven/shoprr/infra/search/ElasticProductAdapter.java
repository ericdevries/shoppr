package com.jdriven.shoprr.infra.search;

import com.jdriven.shoprr.domain.model.Product;
import com.jdriven.shoprr.domain.model.ProductId;
import com.jdriven.shoprr.domain.port.out.ProductRepository;
import com.jdriven.shoprr.domain.port.out.ProductSearchPort;
import com.jdriven.shoprr.infra.search.ProductDocument.AttributeDocument;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

@Repository
public class ElasticProductAdapter implements ProductSearchPort {

  private final ElasticProductSearchRepository elasticProductSearchRepository;
  private final ProductRepository productRepository;

  public ElasticProductAdapter(ElasticProductSearchRepository elasticProductSearchRepository,
      ProductRepository productRepository) {
    this.elasticProductSearchRepository = elasticProductSearchRepository;
    this.productRepository = productRepository;
  }

  @Override
  public void index(ProductId productId) {
    var product = productRepository.findById(productId.id().toString())
        .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId.id()));

    var searchableText = String.join(" ",
        product.getName().name(),
        product.getCategory().name(),
        product.getAttributes().stream()
            .map(attr -> attr.name() + " " + attr.value())
            .collect(Collectors.joining(" "))
    );

    var productDocument = new ProductDocument(
        product.getId().id(),
        product.getName().name(),
        product.getCategory().name(),
        product.getCategory().id(),
        product.getPrice().price(),
        product.getAttributes().stream()
            .map(attr -> new AttributeDocument(attr.name(), attr.value()))
            .toList(),
        searchableText
    );

    elasticProductSearchRepository.save(productDocument);
  }

  @Override
  public List<Product> search(String query) {
    var results = elasticProductSearchRepository.findBySearchableText(query);

    if (results.isEmpty()) {
      return List.of();
    }

    return productRepository.findAllById(
        results.stream().map(item -> new ProductId(item.id())).toList());
  }
}
