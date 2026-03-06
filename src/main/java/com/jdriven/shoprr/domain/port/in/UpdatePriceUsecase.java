package com.jdriven.shoprr.domain.port.in;

import java.math.BigDecimal;
import java.util.UUID;

public interface UpdatePriceUsecase {

  void updatePrice(Command command);

  record Command(
      UUID productId,
      BigDecimal price
  ) {

  }
}
