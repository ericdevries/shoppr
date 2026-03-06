package com.jdriven.shoprr.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.jdriven.shoprr.domain.model.Price;
import com.jdriven.shoprr.domain.model.Product;
import com.jdriven.shoprr.domain.model.ProductId;
import com.jdriven.shoprr.domain.model.ProductName;
import com.jdriven.shoprr.domain.port.out.ProductRepository;
import com.jdriven.shoprr.domain.port.out.ProductSearchPort;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductQueryServiceTest {

    @Mock ProductRepository productRepository;
    @Mock ProductSearchPort productSearchPort;

    ProductQueryService service;

    @BeforeEach
    void setUp() {
        service = new ProductQueryService(productRepository, productSearchPort);
    }

    @Test
    void findAll_withLimit() {
        service.findAll(10);
        verify(productRepository).findAll(10);
    }

    @Test
    void findAll_withoutLimit() {
        service.findAll();
        verify(productRepository).findAll();
    }

    @Test
    void findById_returnsProduct() {
        var id = UUID.randomUUID().toString();
        var product = Product.reconstitute(
            new ProductId(UUID.fromString(id)),
            new ProductName("Test"),
            new com.jdriven.shoprr.domain.model.Category(UUID.randomUUID(), "Cat"),
            new Price(BigDecimal.TEN),
            List.of()
        );
        when(productRepository.findById(id)).thenReturn(Optional.of(product));

        var result = service.findById(id);

        assertThat(result).contains(product);
    }

    @Test
    void findById_returnsEmptyWhenNotFound() {
        when(productRepository.findById("missing")).thenReturn(Optional.empty());

        var result = service.findById("missing");

        assertThat(result).isEmpty();
    }

    @Test
    void search_delegatesToSearchPort() {
        var product = Product.reconstitute(
            new ProductId(UUID.randomUUID()),
            new ProductName("Walkman"),
            new com.jdriven.shoprr.domain.model.Category(UUID.randomUUID(), "Vintage"),
            new Price(BigDecimal.TEN),
            List.of()
        );
        when(productSearchPort.search("walkman")).thenReturn(List.of(product));

        var result = service.search("walkman");

        assertThat(result).containsExactly(product);
        verify(productSearchPort).search("walkman");
    }
}
