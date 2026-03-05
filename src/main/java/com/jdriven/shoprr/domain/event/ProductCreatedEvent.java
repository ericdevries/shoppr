package com.jdriven.shoprr.domain.event;

import com.jdriven.shoprr.domain.model.ProductId;
import java.time.Instant;

public record ProductCreatedEvent(
    ProductId productId,
    Instant eventTime
) implements ProductEvent {

}
