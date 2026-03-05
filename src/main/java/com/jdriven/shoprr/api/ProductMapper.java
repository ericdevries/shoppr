package com.jdriven.shoprr.api;

import com.jdriven.shoprr.api.model.Category;
import com.jdriven.shoprr.api.model.CreateProductRequest;
import com.jdriven.shoprr.api.model.Product;
import com.jdriven.shoprr.api.model.ProductAttribute;
import com.jdriven.shoprr.domain.application.command.CreateProductCommand;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(source = "id.id", target = "id")
    @Mapping(source = "name.name", target = "name")
    @Mapping(source = "price.price", target = "price")
    Product toApiModel(com.jdriven.shoprr.domain.model.Product product);

    Category toApiModel(com.jdriven.shoprr.domain.model.Category category);

    ProductAttribute toApiModel(com.jdriven.shoprr.domain.model.ProductAttribute attribute);

    CreateProductCommand toCommand(CreateProductRequest request);

    @Mapping(source = "value", target = "description")
    CreateProductCommand.Attribute toAttribute(ProductAttribute attribute);
}
