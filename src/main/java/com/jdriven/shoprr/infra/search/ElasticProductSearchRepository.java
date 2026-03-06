package com.jdriven.shoprr.infra.search;

import java.util.List;
import java.util.UUID;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface ElasticProductSearchRepository
    extends ElasticsearchRepository<ProductDocument, UUID> {

  List<ProductDocument> findBySearchableText(String searchableText);
}