package com.jdriven.shoprr.domain.application;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;

import com.jdriven.shoprr.ProductEventPublisher;
import com.jdriven.shoprr.application.ProductApplicationService;
import com.jdriven.shoprr.domain.event.PriceUpdatedEvent;
import com.jdriven.shoprr.domain.model.Category;
import com.jdriven.shoprr.domain.model.Price;
import com.jdriven.shoprr.domain.model.Product;
import com.jdriven.shoprr.domain.model.ProductId;
import com.jdriven.shoprr.domain.model.ProductName;
import com.jdriven.shoprr.domain.port.in.CreateProductUsecase;
import com.jdriven.shoprr.domain.port.in.CreateProductUsecase.Attribute;
import com.jdriven.shoprr.domain.port.in.CreateProductUsecase.Command;
import com.jdriven.shoprr.domain.port.in.UpdatePriceUsecase;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class ProductApplicationServiceTest {

  @Test
  void createProduct() {
    var categoryRepository = new InMemoryCategoryRepository();
    categoryRepository.save(new Category(UUID.randomUUID(), "Vintage Hardware"));
    var productRepository = new InMemoryProductRepository();
    var service = new ProductApplicationService(
        categoryRepository, productRepository, Mockito.mock(ProductEventPublisher.class)
    );

    service.createProduct(
        new Command("Sony Walkman", new BigDecimal("95.90"), "Vintage Hardware",
            List.of(
                new Attribute("Media", "Cassette"),
                new Attribute("Weight", "100g")
            )
        )
    );

    var products = new ArrayList<>(productRepository.store.values());
    assert products.size() == 1;
    var product = products.getFirst();
    assert "Sony Walkman".equals(product.getName().name());
    assert "Vintage Hardware".equals(product.getCategory().name());
    assert new BigDecimal("95.90").equals(product.getPrice().price());
    assert product.getAttributes().size() == 2;

    assert "Media".equals(product.getAttributes().getFirst().name());
    assert "Cassette".equals(product.getAttributes().getFirst().value());
  }

  @Test
  void createProduct_throwsExceptionWhenCategoryCannotBeFound() {
    var categoryRepository = new InMemoryCategoryRepository();
    var productRepository = new InMemoryProductRepository();
    var service = new ProductApplicationService(
        categoryRepository, productRepository, Mockito.mock(ProductEventPublisher.class)
    );

    assertThrows(IllegalArgumentException.class, () ->
        service.createProduct(
            new CreateProductUsecase.Command("Sony Walkman", new BigDecimal("95.90"),
                "Vintage Hardware",
                List.of())
        )
    );
  }

  @Test
  void updatePrice_updatesStoredProductAndPublishesEvent() {
    var productId = UUID.randomUUID();
    var categoryRepository = new InMemoryCategoryRepository();
    categoryRepository.save(new Category(UUID.randomUUID(), "Vintage Hardware"));
    var productRepository = new InMemoryProductRepository();
    var eventPublisher = Mockito.mock(ProductEventPublisher.class);
    var service = new ProductApplicationService(categoryRepository, productRepository,
        eventPublisher);

    var product = Product.reconstitute(
        new ProductId(productId),
        new ProductName("Sony Walkman"),
        new Category(UUID.randomUUID(), "Vintage Hardware"),
        new Price(new BigDecimal("95.90")),
        List.of()
    );
    productRepository.save(product);

    service.updatePrice(new UpdatePriceUsecase.Command(productId, new BigDecimal("79.99")));

    var stored = productRepository.store.get(productId.toString());
    assert new BigDecimal("79.99").equals(stored.getPrice().price());
    verify(eventPublisher).publish(Mockito.any(PriceUpdatedEvent.class));
  }

  @Test
  void updatePrice_throwsExceptionWhenProductNotFound() {
    var categoryRepository = new InMemoryCategoryRepository();
    var productRepository = new InMemoryProductRepository();
    var service = new ProductApplicationService(
        categoryRepository, productRepository, Mockito.mock(ProductEventPublisher.class)
    );

    assertThrows(IllegalArgumentException.class, () ->
        service.updatePrice(
            new UpdatePriceUsecase.Command(UUID.randomUUID(), new BigDecimal("79.99")))
    );
  }
}