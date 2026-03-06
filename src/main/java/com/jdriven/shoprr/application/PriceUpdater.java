package com.jdriven.shoprr.application;

import com.jdriven.shoprr.domain.port.in.UpdatePriceUsecase.Command;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * This is a class that will update prices every 10 seconds. In a real system, this would not exist,
 * but for the sake of testing this we can pretend this is some kind of service that retrieves
 * messages, and forwards these as commands to the application.
 */
@Component
public class PriceUpdater {

  private final ProductQueryService productQueryService;
  private final ProductApplicationService productApplicationService;

  public PriceUpdater(ProductQueryService productQueryService,
      ProductApplicationService productApplicationService) {
    this.productQueryService = productQueryService;
    this.productApplicationService = productApplicationService;
  }

  @Scheduled(fixedRate = 10_000)
  public void updatePrices() {
    var products = productQueryService.findAll();
    var commands = products.stream().filter(item -> Math.random() < 0.1).map(item -> {

      // set the price to random value between 90% and 110% of the original
      var newPrice = item.getPrice().price()
          .multiply(BigDecimal.valueOf(0.9 + Math.random() * 0.2))
          .setScale(2, RoundingMode.HALF_UP);

      return new Command(item.getId().id(), newPrice);
    }).toList();

    commands.forEach(productApplicationService::updatePrice);
  }
}
