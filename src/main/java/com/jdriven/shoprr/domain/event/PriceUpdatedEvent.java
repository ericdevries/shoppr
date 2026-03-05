package com.jdriven.shoprr.domain.event;

import com.jdriven.shoprr.domain.model.Price;
import com.jdriven.shoprr.domain.model.ProductId;
import java.time.Instant;

public record PriceUpdatedEvent(ProductId productId, Price oldPrice, Price newPrice,
                                Instant eventTime) implements ProductEvent {

}
