package com.jdriven.shoprr.infra.event;

import static org.mockito.Mockito.verify;

import com.jdriven.shoprr.domain.event.PriceUpdatedEvent;
import com.jdriven.shoprr.domain.event.ProductCreatedEvent;
import com.jdriven.shoprr.domain.model.Price;
import com.jdriven.shoprr.domain.model.ProductId;
import com.jdriven.shoprr.domain.port.out.ProductSearchPort;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductEventListenerTest {

    @Mock ProductSearchPort productSearchPort;

    ProductEventListener listener;

    @BeforeEach
    void setUp() {
        listener = new ProductEventListener(productSearchPort);
    }

    @Test
    void onProductCreated_indexesProduct() {
        var productId = new ProductId(UUID.randomUUID());
        var event = new ProductCreatedEvent(productId, Instant.now());

        listener.onProductCreated(event);

        verify(productSearchPort).index(productId);
    }

    @Test
    void onPriceUpdated_reIndexesProduct() {
        var productId = new ProductId(UUID.randomUUID());
        var oldPrice = new Price(BigDecimal.TEN);
        var newPrice = new Price(new BigDecimal("5.00"));
        var event = new PriceUpdatedEvent(productId, oldPrice, newPrice, Instant.now());

        listener.onPriceUpdated(event);

        verify(productSearchPort).index(productId);
    }
}
