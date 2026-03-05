package com.jdriven.shoprr;

import com.jdriven.shoprr.domain.event.ProductEvent;

public interface ProductEventPublisher {

  void publish(ProductEvent event);

}
