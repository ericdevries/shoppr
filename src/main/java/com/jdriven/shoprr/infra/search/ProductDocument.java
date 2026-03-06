package com.jdriven.shoprr.infra.search;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@Document(indexName = "products")
public record ProductDocument(
    @Id
    UUID id,
    @Field(type = FieldType.Text)
    String name,
    @Field(type = FieldType.Text)
    String category,
    @Field(type = FieldType.Keyword)
    UUID categoryId,
    @Field(type = FieldType.Float)
    BigDecimal price,
    @Field(type = FieldType.Nested)
    List<AttributeDocument> attributes,
    @Field(type = FieldType.Text)
    String searchableText
) {

  record AttributeDocument(
      @Field(type = FieldType.Keyword)
      String name,
      @Field(type = FieldType.Text)
      String value
  ) {

  }
}
