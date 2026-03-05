package com.jdriven.shoprr.domain.application.command;

import java.math.BigDecimal;

public record UpdatePriceCommand(
  String productId,
  BigDecimal price
) {

}
