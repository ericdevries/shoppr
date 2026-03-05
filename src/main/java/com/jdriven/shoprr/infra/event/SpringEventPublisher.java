package com.jdriven.shoprr.infra.event;

import com.jdriven.shoprr.ProductEventPublisher;
import com.jdriven.shoprr.domain.event.ProductEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
public class SpringEventPublisher implements ProductEventPublisher {

  private final ApplicationEventPublisher publisher;

  public SpringEventPublisher(ApplicationEventPublisher publisher) {
    this.publisher = publisher;
  }

  @Override
  public void publish(ProductEvent event) {
    publisher.publishEvent(event);
  }
}
