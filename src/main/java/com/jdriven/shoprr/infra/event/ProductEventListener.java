package com.jdriven.shoprr.infra.event;

import com.jdriven.shoprr.domain.event.PriceUpdatedEvent;
import com.jdriven.shoprr.domain.event.ProductCreatedEvent;
import com.jdriven.shoprr.domain.port.out.ProductSearchPort;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

@Service
public class ProductEventListener {

  private final ProductSearchPort productSearchPort;

  public ProductEventListener(ProductSearchPort productSearchPort) {
    this.productSearchPort = productSearchPort;
  }

  @EventListener
  public void onProductCreated(ProductCreatedEvent event) {
    productSearchPort.index(event.productId()); // triggers ElasticsearchProductAdapter.index()
  }

  @EventListener
  public void onPriceUpdated(PriceUpdatedEvent event) {
    productSearchPort.index(event.productId()); // re-indexes with new price
  }
}
