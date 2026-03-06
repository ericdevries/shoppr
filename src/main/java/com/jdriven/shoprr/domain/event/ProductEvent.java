package com.jdriven.shoprr.domain.event;

import com.jdriven.shoprr.domain.model.ProductId;
import java.time.Instant;

public sealed interface ProductEvent permits ProductCreatedEvent, PriceUpdatedEvent {

  ProductId productId();

  Instant eventTime();

}
